// ASP.NET Core minimal API backend for Gabay scam detection system with SQL Server (Dapper) and admin auth.
using BCrypt.Net;
using Microsoft.Data.SqlClient;
using Dapper;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddEndpointsApiExplorer();

var connectionString = builder.Configuration.GetConnectionString("DefaultConnection")
    ?? "Server=localhost\\SQLEXPRESS;Database=GabayDB;Trusted_Connection=True;TrustServerCertificate=True;";

if (args.Contains("--create-admin"))
{
    var adminUser = Environment.GetEnvironmentVariable("GABAY_ADMIN_USER") ?? "admin";
    var adminPass = Environment.GetEnvironmentVariable("GABAY_ADMIN_PASS") ?? "Admin123!";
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

app.MapPost("/api/admin/login", async (AdminLoginRequest req) => {
    using var connection = new SqlConnection(connectionString);
    var admin = await connection.QueryFirstOrDefaultAsync<AdminUserRecord>(
        "SELECT AdminId, PasswordHash FROM AdminUser WHERE Username = @Username AND IsActive = 1",
        new { Username = req.Username }
    );

    if (admin == null || !BCrypt.Net.BCrypt.Verify(req.Password, admin.PasswordHash))
    {
        return Results.Unauthorized();
    }

    var token = Convert.ToBase64String(Guid.NewGuid().ToByteArray());
    return Results.Ok(new { token, adminId = admin.AdminId });
});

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

app.MapPost("/api/checks", async (CheckLogRequest req) => {
    if (string.IsNullOrWhiteSpace(req.CheckType) || string.IsNullOrWhiteSpace(req.Result) || string.IsNullOrWhiteSpace(req.Layer))
    {
        return Results.BadRequest(new { error = "Invalid fields" });
    }

    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync(
        "INSERT INTO CheckLog (CheckType, Result, Layer, CheckedAt) VALUES (@CheckType, @Result, @Layer, SYSUTCDATETIME())",
        new { req.CheckType, req.Result, req.Layer }
    );

    return Results.Ok(new { success = true });
});

app.MapGet("/api/admin/stats", async () => {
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

app.MapGet("/api/admin/recent-checks", async () => {
    using var connection = new SqlConnection(connectionString);
    var checks = await connection.QueryAsync("SELECT TOP (20) CheckedAt, CheckType, Result, Layer FROM CheckLog ORDER BY CheckedAt DESC");
    return Results.Ok(checks);
});

app.MapPost("/api/admin/scam-numbers", async (ScamNumberRequest req) => {
    using var connection = new SqlConnection(connectionString);
    await connection.ExecuteAsync(
        "INSERT INTO ScamNumber (PhoneNumber, Note, AddedByAdmin) VALUES (@PhoneNumber, @Note, @AdminId)",
        new { req.PhoneNumber, req.Note, req.AdminId }
    );
    return Results.Ok(new { success = true });
});

app.Run();

record AdminLoginRequest(string Username, string Password);
record AdminUserRecord(int AdminId, string PasswordHash);
record CheckLogRequest(string CheckType, string Result, string Layer);
record ScamNumberRequest(string PhoneNumber, string Note, int AdminId);
record DashboardStats(int ChecksToday, int ScamToday, int MagIngatToday, int NumbersToday);
