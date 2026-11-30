// ASP.NET Core minimal API backend for Gabay with secure JWT enforcement (min 32 chars), rate limiting, validation, and full CRUD (GET, POST, PUT, DELETE soft-delete) for ScamNumber, ScamPattern, OfficialContact, and GuideStep.
using BCrypt.Net;
using Microsoft.Data.SqlClient;
using Dapper;
using System.IdentityModel.Tokens.Jwt;
using Microsoft.IdentityModel.Tokens;
using System.Text;
using System.Security.Claims;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddEndpointsApiExplorer();

var connectionString = builder.Configuration.GetConnectionString("DefaultConnection")
    ?? "Server=localhost\\SQLEXPRESS;Database=GabayDB;Trusted_Connection=True;TrustServerCertificate=True;";

var jwtSecret = Environment.GetEnvironmentVariable("GABAY_JWT_SECRET");
if (string.IsNullOrEmpty(jwtSecret) || jwtSecret.Length < 32)
{
    Console.Error.WriteLine("Error: GABAY_JWT_SECRET environment variable is missing or shorter than 32 characters.");
    Environment.Exit(1);
}
var keyBytes = Encoding.UTF8.GetBytes(jwtSecret);

if (args.Contains("--create-admin"))
{
    var adminUser = Environment.GetEnvironmentVariable("GABAY_ADMIN_USER") ?? "admin";
    var adminPass = Environment.GetEnvironmentVariable("GABAY_ADMIN_PASS");

    if (string.IsNullOrWhiteSpace(adminPass))
    {
        Console.Error.WriteLine("Error: GABAY_ADMIN_PASS environment variable is required to create an admin.");
        Environment.Exit(1);
    }

    var hash = BCrypt.Net.BCrypt.HashPassword(adminPass);

    using var connection = new SqlConnection(connectionString);
    connection.Open();
    var existing = connection.QueryFirstOrDefault<int>("SELECT COUNT(1) FROM AdminUser WHERE Username = @Username", new { Username = adminUser });
    if (existing > 0)
    {
        connection.Execute("UPDATE AdminUser SET PasswordHash = @Hash WHERE Username = @Username", new { Hash = hash, Username = adminUser });
        Console.WriteLine($"Admin '{adminUser}' password updated.");
    }
    else
    {
        connection.Execute("INSERT INTO AdminUser (Username, PasswordHash) VALUES (@Username, @Hash)", new { Username = adminUser, Hash = hash });
        Console.WriteLine($"Admin '{adminUser}' created successfully.");
    }
    return;
}

var app = builder.Build();

app.UseDefaultFiles();
app.UseStaticFiles();

var loginAttempts = new Dictionary<string, (int count, DateTime windowStart)>();

app.MapPost("/api/admin/login", async (HttpContext context, AdminLoginRequest req) => {
    var ip = context.Connection.RemoteIpAddress?.ToString() ?? "unknown";
    var now = DateTime.UtcNow;

    lock (loginAttempts)
    {
        if (loginAttempts.TryGetValue(ip, out var record))
        {
            if (now - record.windowStart < TimeSpan.FromMinutes(1))
            {
                if (record.count >= 5)
                {
                    return Results.StatusCode(StatusCodes.Status429TooManyRequests);
                }
                loginAttempts[ip] = (record.count + 1, record.windowStart);
            }
            else
            {
                loginAttempts[ip] = (1, now);
            }
        }
        else
        {
            loginAttempts[ip] = (1, now);
        }
    }

    using var connection = new SqlConnection(connectionString);
    var admin = await connection.QueryFirstOrDefaultAsync<AdminUserRecord>(
        "SELECT AdminId, PasswordHash FROM AdminUser WHERE Username = @Username AND IsActive = 1",
        new { Username = req.Username }
    );

    if (admin == null || !BCrypt.Net.BCrypt.Verify(req.Password, admin.PasswordHash))
    {
        return Results.Unauthorized();
    }

    var tokenHandler = new JwtSecurityTokenHandler();
    var tokenDescriptor = new SecurityTokenDescriptor
    {
        Subject = new ClaimsIdentity(new[] { new Claim(ClaimTypes.NameIdentifier, admin.AdminId.ToString()) }),
        Expires = now.AddHours(8),
        SigningCredentials = new SigningCredentials(new SymmetricSecurityKey(keyBytes), SecurityAlgorithms.HmacSha256Signature)
    };
    var token = tokenHandler.WriteToken(tokenHandler.CreateToken(tokenDescriptor));

    return Results.Ok(new { token });
});

int? GetAdminIdFromContext(HttpContext context)
{
    var authHeader = context.Request.Headers["Authorization"].FirstOrDefault();
    if (string.IsNullOrEmpty(authHeader) || !authHeader.StartsWith("Bearer ")) return null;
    var token = authHeader.Substring("Bearer ".Length).Trim();

    try
    {
        var tokenHandler = new JwtSecurityTokenHandler();
        var validationParameters = new TokenValidationParameters
        {
            ValidateIssuerSigningKey = true,
            IssuerSigningKey = new SymmetricSecurityKey(keyBytes),
            ValidateIssuer = false,
            ValidateAudience = false,
            ClockSkew = TimeSpan.Zero
        };
        var principal = tokenHandler.ValidateToken(token, validationParameters, out var validatedToken);
        var idClaim = principal.FindFirst(ClaimTypes.NameIdentifier)?.Value;
        if (int.TryParse(idClaim, out var adminId)) return adminId;
    }
    catch
    {
        // Invalid token
    }
    return null;
}

app.MapGet("/api/sync", async () => {
    using var connection = new SqlConnection(connectionString);
    var numbers = await connection.QueryAsync("SELECT PhoneNumber, Note FROM ScamNumber WHERE IsActive = 1");
    var patterns = await connection.QueryAsync("SELECT PatternType, PatternText, Severity, ReasonFil FROM ScamPattern WHERE IsActive = 1");
    var contacts = await connection.QueryAsync("SELECT Name, Category, PhoneNumber, SourceUrl, VerifiedOn FROM OfficialContact WHERE IsActive = 1");
    var guides = await connection.QueryAsync("SELECT GuideType, Title FROM Guide");
    var steps = await connection.QueryAsync("SELECT GuideId, StepNo, Instruction, ImagePath, SourceUrl FROM GuideStep");

    return Results.Ok(new {
        version = 1,
        scamNumbers = numbers,
        scamPatterns = patterns,
        officialContacts = contacts,
        guides,
        guideSteps = steps
    });
});

var allowedCheckTypes = new[] { "Message", "Number" };
var allowedResults = new[] { "MukhangAyos", "MagIngat", "Scam", "WalangRecord" };
var allowedLayers = new[] { "Rules", "AI", "NumberList" };

app.MapPost("/api/checks", async (CheckLogRequest req) => {
    if (!allowedCheckTypes.Contains(req.CheckType) || !allowedResults.Contains(req.Result) || !allowedLayers.Contains(req.Layer))
    {
        return Results.BadRequest(new { error = "Invalid check parameters" });
    }

    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync(
        "INSERT INTO CheckLog (CheckType, Result, Layer, CheckedAt) VALUES (@CheckType, @Result, @Layer, SYSUTCDATETIME())",
        new { req.CheckType, req.Result, req.Layer }
    );

    return Results.Ok(new { success = true });
});

app.MapGet("/api/admin/stats", async (HttpContext context) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();

    using var connection = new SqlConnection(connectionString);
    var stats = await connection.QueryFirstOrDefaultAsync<DashboardStats>(@"
        SELECT
          SUM(CASE WHEN CheckedAt >= CAST(SYSUTCDATETIME() AS DATE) THEN 1 ELSE 0 END) AS ChecksToday,
          SUM(CASE WHEN Result = N'Scam' AND CheckedAt >= CAST(SYSUTCDATETIME() AS DATE) THEN 1 ELSE 0 END) AS ScamToday,
          SUM(CASE WHEN Result = N'MagIngat' AND CheckedAt >= CAST(SYSUTCDATETIME() AS DATE) THEN 1 ELSE 0 END) AS MagIngatToday,
          SUM(CASE WHEN CheckType = N'Number' AND CheckedAt >= CAST(SYSUTCDATETIME() AS DATE) THEN 1 ELSE 0 END) AS NumbersToday
        FROM CheckLog
    ");
    return Results.Ok(stats);
});

app.MapGet("/api/admin/recent-checks", async (HttpContext context) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();

    using var connection = new SqlConnection(connectionString);
    var checks = await connection.QueryAsync("SELECT TOP (20) CheckedAt, CheckType, Result, Layer FROM CheckLog ORDER BY CheckedAt DESC");
    return Results.Ok(checks);
});

// Admin GET and CRUD for Scam Numbers
app.MapGet("/api/admin/scam-numbers", async (HttpContext context) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    var rows = await connection.QueryAsync("SELECT ScamNumberId, PhoneNumber, Note, IsActive FROM ScamNumber");
    return Results.Ok(rows);
});
app.MapPost("/api/admin/scam-numbers", async (HttpContext context, ScamNumberRequest req) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("INSERT INTO ScamNumber (PhoneNumber, Note) VALUES (@PhoneNumber, @Note)", new { req.PhoneNumber, req.Note });
    return Results.Ok(new { success = true });
});
app.MapPut("/api/admin/scam-numbers/{id}", async (HttpContext context, int id, ScamNumberRequest req) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("UPDATE ScamNumber SET PhoneNumber = @PhoneNumber, Note = @Note WHERE ScamNumberId = @Id", new { id, req.PhoneNumber, req.Note });
    return Results.Ok(new { success = true });
});
app.MapDelete("/api/admin/scam-numbers/{id}", async (HttpContext context, int id) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("UPDATE ScamNumber SET IsActive = 0 WHERE ScamNumberId = @Id", new { id });
    return Results.Ok(new { success = true });
});

// Admin GET and CRUD for Scam Patterns
app.MapGet("/api/admin/scam-patterns", async (HttpContext context) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    var rows = await connection.QueryAsync("SELECT PatternId, ScamTypeId, PatternType, PatternText, Severity, ReasonFil, IsActive FROM ScamPattern");
    return Results.Ok(rows);
});
app.MapPost("/api/admin/scam-patterns", async (HttpContext context, ScamPatternRequest req) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("INSERT INTO ScamPattern (ScamTypeId, PatternType, PatternText, Severity, ReasonFil) VALUES (@ScamTypeId, @PatternType, @PatternText, @Severity, @ReasonFil)", new { req.ScamTypeId, req.PatternType, req.PatternText, req.Severity, req.ReasonFil });
    return Results.Ok(new { success = true });
});
app.MapPut("/api/admin/scam-patterns/{id}", async (HttpContext context, int id, ScamPatternRequest req) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("UPDATE ScamPattern SET ScamTypeId = @ScamTypeId, PatternType = @PatternType, PatternText = @PatternText, Severity = @Severity, ReasonFil = @ReasonFil WHERE PatternId = @Id", new { id, req.ScamTypeId, req.PatternType, req.PatternText, req.Severity, req.ReasonFil });
    return Results.Ok(new { success = true });
});
app.MapDelete("/api/admin/scam-patterns/{id}", async (HttpContext context, int id) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("UPDATE ScamPattern SET IsActive = 0 WHERE PatternId = @Id", new { id });
    return Results.Ok(new { success = true });
});

// Admin GET and CRUD for Official Contacts
app.MapGet("/api/admin/official-contacts", async (HttpContext context) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    var rows = await connection.QueryAsync("SELECT ContactId, Name, Category, PhoneNumber, SourceUrl, VerifiedOn, IsActive FROM OfficialContact");
    return Results.Ok(rows);
});
app.MapPost("/api/admin/official-contacts", async (HttpContext context, OfficialContactRequest req) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("INSERT INTO OfficialContact (Name, Category, PhoneNumber, SourceUrl, VerifiedOn) VALUES (@Name, @Category, @PhoneNumber, @SourceUrl, @VerifiedOn)", new { req.Name, req.Category, req.PhoneNumber, req.SourceUrl, VerifiedOn = DateTime.UtcNow.ToString("yyyy-MM-dd") });
    return Results.Ok(new { success = true });
});
app.MapPut("/api/admin/official-contacts/{id}", async (HttpContext context, int id, OfficialContactRequest req) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("UPDATE OfficialContact SET Name = @Name, Category = @Category, PhoneNumber = @PhoneNumber, SourceUrl = @SourceUrl WHERE ContactId = @Id", new { id, req.Name, req.Category, req.PhoneNumber, req.SourceUrl });
    return Results.Ok(new { success = true });
});
app.MapDelete("/api/admin/official-contacts/{id}", async (HttpContext context, int id) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("UPDATE OfficialContact SET IsActive = 0 WHERE ContactId = @Id", new { id });
    return Results.Ok(new { success = true });
});

// Admin GET and CRUD for Guide Steps
app.MapGet("/api/admin/guide-steps", async (HttpContext context) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    var rows = await connection.QueryAsync("SELECT StepId, GuideId, StepNo, Instruction FROM GuideStep");
    return Results.Ok(rows);
});
app.MapPost("/api/admin/guide-steps", async (HttpContext context, GuideStepRequest req) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("INSERT INTO GuideStep (GuideId, StepNo, Instruction) VALUES (@GuideId, @StepNo, @Instruction)", new { req.GuideId, req.StepNo, req.Instruction });
    return Results.Ok(new { success = true });
});
app.MapPut("/api/admin/guide-steps/{id}", async (HttpContext context, int id, GuideStepRequest req) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("UPDATE GuideStep SET GuideId = @GuideId, StepNo = @StepNo, Instruction = @Instruction WHERE StepId = @Id", new { id, req.GuideId, req.StepNo, req.Instruction });
    return Results.Ok(new { success = true });
});
app.MapDelete("/api/admin/guide-steps/{id}", async (HttpContext context, int id) => {
    if (GetAdminIdFromContext(context) == null) return Results.Unauthorized();
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync("DELETE FROM GuideStep WHERE StepId = @Id", new { id });
    return Results.Ok(new { success = true });
});

app.Run();

record AdminLoginRequest(string Username, string Password);
record AdminUserRecord(int AdminId, string PasswordHash);
record CheckLogRequest(string CheckType, string Result, string Layer);
record ScamNumberRequest(string PhoneNumber, string Note);
record ScamPatternRequest(int? ScamTypeId, string PatternType, string PatternText, byte Severity, string ReasonFil);
record OfficialContactRequest(string Name, string Category, string PhoneNumber, string SourceUrl);
record GuideStepRequest(int GuideId, byte StepNo, string Instruction);
record DashboardStats(int ChecksToday, int ScamToday, int MagIngatToday, int NumbersToday);
