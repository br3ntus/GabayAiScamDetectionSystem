<!-- Documentation for Gabay backend and SQL Server Express setup. -->
# Gabay Backend (ASP.NET Core & SQL Server Express)

## Setup & Running
1. Install SQL Server Express (`localhost\SQLEXPRESS`).
2. Run `docs/reference/Gabay_Database.sql` in SQL Server Management Studio (SSMS) to create `GabayDB`.
3. In `/backend`, restore packages and run:
   ```bash
   dotnet run --create-admin
   ```
   (Uses environment variables `GABAY_ADMIN_USER` and `GABAY_ADMIN_PASS`, defaults to `admin` / `Admin123!`).
4. Run the API:
   ```bash
   dotnet run
   ```
5. Access the Admin Dashboard at `http://localhost:5000/admin/`.
6. For local emulator testing, enable TCP/IP in SQL Server Configuration Manager and ensure Windows Firewall allows port 1433 / HTTP ports if connecting externally.
