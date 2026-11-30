/* ============================================================
   GABAY DATABASE (SQL Server Express, T-SQL)
   Run in SSMS: connect, open this file, press F5.
   Not run against a live server by the author. Test it and fix
   any error before you build on it.
   Design rules from the study:
   - No elderly user accounts (Chapter 4 has no requirement for them)
   - Never store message text (NFR-05, FR-18)
   - Official numbers and guide steps need a SourceUrl (FR-14)
   ============================================================ */

IF DB_ID(N'GabayDB') IS NULL CREATE DATABASE GabayDB;
GO
USE GabayDB;
GO

/* ---------- Drop in safe order so the script can be re-run ---------- */
DROP TABLE IF EXISTS dbo.CheckLog;
DROP TABLE IF EXISTS dbo.GuideStep;
DROP TABLE IF EXISTS dbo.Guide;
DROP TABLE IF EXISTS dbo.OfficialContact;
DROP TABLE IF EXISTS dbo.ScamPattern;
DROP TABLE IF EXISTS dbo.ScamNumber;
DROP TABLE IF EXISTS dbo.ScamType;
DROP TABLE IF EXISTS dbo.AdminUser;
GO

/* ---------- 1. Admin (the only login in the system) ---------- */
CREATE TABLE dbo.AdminUser (
    AdminId       INT IDENTITY(1,1) PRIMARY KEY,
    Username      NVARCHAR(50)  NOT NULL UNIQUE,
    PasswordHash  NVARCHAR(200) NOT NULL,   -- hash made by the backend (bcrypt), never plain text
    IsActive      BIT           NOT NULL DEFAULT 1,
    CreatedAt     DATETIME2     NOT NULL DEFAULT SYSUTCDATETIME()
);

/* ---------- 2. Scam types S1 to S9 from Form A ---------- */
CREATE TABLE dbo.ScamType (
    ScamTypeId  INT IDENTITY(1,1) PRIMARY KEY,
    Code        NVARCHAR(5)   NOT NULL UNIQUE,   -- S1 ... S9
    Description NVARCHAR(200) NOT NULL
);

/* ---------- 3. Known scam numbers (FR-07) ---------- */
CREATE TABLE dbo.ScamNumber (
    ScamNumberId INT IDENTITY(1,1) PRIMARY KEY,
    PhoneNumber  NVARCHAR(20)  NOT NULL UNIQUE,  -- store normalized: 09XXXXXXXXX
    Note         NVARCHAR(200) NULL,             -- where the report came from
    AddedByAdmin INT           NULL REFERENCES dbo.AdminUser(AdminId),
    AddedAt      DATETIME2     NOT NULL DEFAULT SYSUTCDATETIME(),
    IsActive     BIT           NOT NULL DEFAULT 1,
    CONSTRAINT CK_ScamNumber_Format CHECK (PhoneNumber NOT LIKE '%[^0-9+]%')
);

/* ---------- 4. Scam patterns for the rules layer (FR-03) ---------- */
CREATE TABLE dbo.ScamPattern (
    PatternId   INT IDENTITY(1,1) PRIMARY KEY,
    ScamTypeId  INT           NULL REFERENCES dbo.ScamType(ScamTypeId),
    PatternType NVARCHAR(10)  NOT NULL CHECK (PatternType IN (N'keyword', N'domain', N'regex')),
    PatternText NVARCHAR(200) NOT NULL,
    Severity    TINYINT       NOT NULL DEFAULT 1 CHECK (Severity BETWEEN 1 AND 3), -- 1 low, 3 high
    ReasonFil   NVARCHAR(200) NULL,              -- short Filipino reason shown on the Result screen
    IsActive    BIT           NOT NULL DEFAULT 1,
    CONSTRAINT UQ_ScamPattern UNIQUE (PatternType, PatternText)
);

/* ---------- 5. Official numbers (FR-09, FR-10, FR-14) ---------- */
CREATE TABLE dbo.OfficialContact (
    ContactId    INT IDENTITY(1,1) PRIMARY KEY,
    Name         NVARCHAR(100) NOT NULL,
    Category     NVARCHAR(15)  NOT NULL CHECK (Category IN (N'Bank', N'EWallet', N'Agency')),
    PhoneNumber  NVARCHAR(30)  NOT NULL,
    SourceUrl    NVARCHAR(300) NOT NULL,         -- official page where you checked the number
    VerifiedOn   DATE          NOT NULL,
    IsActive     BIT           NOT NULL DEFAULT 1
);

/* ---------- 6. Report and block guides (FR-13, FR-15) ---------- */
CREATE TABLE dbo.Guide (
    GuideId   INT IDENTITY(1,1) PRIMARY KEY,
    GuideType NVARCHAR(10) NOT NULL UNIQUE CHECK (GuideType IN (N'Report', N'Block')),
    Title     NVARCHAR(100) NOT NULL
);

CREATE TABLE dbo.GuideStep (
    StepId      INT IDENTITY(1,1) PRIMARY KEY,
    GuideId     INT           NOT NULL REFERENCES dbo.Guide(GuideId),
    StepNo      TINYINT       NOT NULL,
    Instruction NVARCHAR(300) NOT NULL,          -- one action per step
    ImagePath   NVARCHAR(200) NULL,
    SourceUrl   NVARCHAR(300) NULL,
    CONSTRAINT UQ_GuideStep UNIQUE (GuideId, StepNo)
);

/* ---------- 7. Check log: counts only, NO message text (FR-18) ---------- */
CREATE TABLE dbo.CheckLog (
    CheckId   BIGINT IDENTITY(1,1) PRIMARY KEY,
    CheckType NVARCHAR(10) NOT NULL CHECK (CheckType IN (N'Message', N'Number')),
    Result    NVARCHAR(15) NOT NULL CHECK (Result IN (N'MukhangAyos', N'MagIngat', N'Scam', N'WalangRecord')),
    Layer     NVARCHAR(10) NOT NULL CHECK (Layer IN (N'Rules', N'AI', N'NumberList')),
    CheckedAt DATETIME2    NOT NULL DEFAULT SYSUTCDATETIME()
);
CREATE INDEX IX_CheckLog_CheckedAt ON dbo.CheckLog(CheckedAt);
GO

/* ============================================================
   SAMPLE DATA (placeholders, replace with verified data)
   ============================================================ */
INSERT dbo.ScamType (Code, Description) VALUES
 (N'S1', N'Text message with a link to click (prize, delivery)'),
 (N'S2', N'Message from bank, GCash, or Maya about an account problem'),
 (N'S3', N'Message asking for OTP or password'),
 (N'S5', N'Message or call from a fake relative or friend asking for money'),
 (N'S9', N'Fake romantic or friendly contact');
-- Add S4, S6, S7, S8 using the exact wording of your Form A.

-- Placeholder hash only. The backend must create the real bcrypt hash.
INSERT dbo.AdminUser (Username, PasswordHash) VALUES (N'admin', N'REPLACE_WITH_BCRYPT_HASH');

INSERT dbo.ScamNumber (PhoneNumber, Note, AddedByAdmin) VALUES
 (N'09000000001', N'SAMPLE ONLY', 1);

INSERT dbo.ScamPattern (ScamTypeId, PatternType, PatternText, Severity, ReasonFil) VALUES
 ((SELECT ScamTypeId FROM dbo.ScamType WHERE Code=N'S3'), N'keyword', N'OTP', 3, N'Humihingi ng OTP. Hindi ito hihingin ng totoong bangko.'),
 ((SELECT ScamTypeId FROM dbo.ScamType WHERE Code=N'S1'), N'keyword', N'claim your prize', 2, N'Nagsasabing may premyo ka.'),
 ((SELECT ScamTypeId FROM dbo.ScamType WHERE Code=N'S1'), N'domain', N'bit.ly', 1, N'Pinaikling link. Hindi makita kung saan papunta.');

INSERT dbo.OfficialContact (Name, Category, PhoneNumber, SourceUrl, VerifiedOn) VALUES
 (N'SAMPLE BANK', N'Bank', N'[OFFICIAL NUMBER]', N'https://example.com', '2026-11-29');

INSERT dbo.Guide (GuideType, Title) VALUES (N'Report', N'Paano Mag-report ng Scam'), (N'Block', N'Paano Mag-block ng Numero');
INSERT dbo.GuideStep (GuideId, StepNo, Instruction) VALUES
 (1, 1, N'[Hakbang 1 mula sa opisyal na pinagmulan]'),
 (2, 1, N'[Hakbang 1 mula sa opisyal na pinagmulan]');
GO

/* ============================================================
   QUERIES THE BACKEND WILL USE
   ============================================================ */

-- Q1. Number checker (FR-07). @num must be normalized first.
-- Returns 1 row if the number is on the scam list, nothing if no record.
DECLARE @num NVARCHAR(20) = N'09000000001';
SELECT ScamNumberId, Note FROM dbo.ScamNumber WHERE PhoneNumber = @num AND IsActive = 1;

-- Q2. Patterns for the rules layer (FR-03). Backend matches them against the message.
SELECT p.PatternType, p.PatternText, p.Severity, p.ReasonFil, t.Code AS ScamCode
FROM dbo.ScamPattern p LEFT JOIN dbo.ScamType t ON t.ScamTypeId = p.ScamTypeId
WHERE p.IsActive = 1;

-- Q3. Official numbers list (FR-09)
SELECT Name, Category, PhoneNumber FROM dbo.OfficialContact WHERE IsActive = 1 ORDER BY Category, Name;

-- Q4. A guide with its steps (FR-13, FR-15). Change 'Report' to 'Block'.
SELECT g.Title, s.StepNo, s.Instruction, s.ImagePath
FROM dbo.Guide g JOIN dbo.GuideStep s ON s.GuideId = g.GuideId
WHERE g.GuideType = N'Report' ORDER BY s.StepNo;

-- Q5. Save a check (counts only, no message text)
INSERT dbo.CheckLog (CheckType, Result, Layer) VALUES (N'Message', N'Scam', N'Rules');

-- Q6. Dashboard cards (FR-18). Counts are by UTC day. Adjust for Philippine time if needed.
SELECT
  SUM(CASE WHEN CheckedAt >= CAST(SYSUTCDATETIME() AS DATE) THEN 1 ELSE 0 END)                       AS ChecksToday,
  SUM(CASE WHEN Result = N'Scam'     AND CheckedAt >= CAST(SYSUTCDATETIME() AS DATE) THEN 1 ELSE 0 END) AS ScamToday,
  SUM(CASE WHEN Result = N'MagIngat' AND CheckedAt >= CAST(SYSUTCDATETIME() AS DATE) THEN 1 ELSE 0 END) AS MagIngatToday,
  SUM(CASE WHEN CheckType = N'Number' AND CheckedAt >= CAST(SYSUTCDATETIME() AS DATE) THEN 1 ELSE 0 END) AS NumbersToday
FROM dbo.CheckLog;

-- Q7. Recent checks table on the dashboard
SELECT TOP (20) CheckedAt, CheckType, Result FROM dbo.CheckLog ORDER BY CheckedAt DESC;

-- Q8. Admin adds a scam number (Dashboard form). Needs the logged-in AdminId.
INSERT dbo.ScamNumber (PhoneNumber, Note, AddedByAdmin) VALUES (N'09111111111', N'Reported by barangay', 1);

-- Q9. Admin login lookup. The backend compares the hash, SQL never sees the password.
SELECT AdminId, PasswordHash FROM dbo.AdminUser WHERE Username = N'admin' AND IsActive = 1;
GO
