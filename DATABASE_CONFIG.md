# Database Configuration Guide

## Environment Variables

You can configure the database connection using these environment variables:

### Default Configuration (XAMPP/Local Development)
- `DB_HOST=localhost` (default)
- `DB_PORT=3306` (default) 
- `DB_NAME=hostel_management` (default)
- `DB_USER=root` (default)
- `DB_PASS=` (empty, default for XAMPP)

### Setting Environment Variables

#### Windows PowerShell:
```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "3306" 
$env:DB_NAME = "hostel_management"
$env:DB_USER = "root"
$env:DB_PASS = ""
```

#### Windows Command Prompt:
```cmd
set DB_HOST=localhost
set DB_PORT=3306
set DB_NAME=hostel_management
set DB_USER=root
set DB_PASS=
```

#### System Environment Variables (Permanent):
1. Open System Properties > Advanced > Environment Variables
2. Add new User/System variables with the names above

### Production Configuration Example:
```powershell
$env:DB_HOST = "your-production-server.com"
$env:DB_PORT = "3306"
$env:DB_NAME = "hostel_management_prod"
$env:DB_USER = "hostel_app_user"
$env:DB_PASS = "your-secure-password"
```

## Connection Properties

The new DBConnection class automatically configures:
- `useSSL=false` (for local development)
- `allowPublicKeyRetrieval=true`
- `serverTimezone=UTC`
- `characterEncoding=UTF-8`
- `useUnicode=true`

## Benefits of New Connection System

1. **Environment-based Configuration**: No hardcoded credentials
2. **Better Error Handling**: Detailed error messages and stack traces
3. **Dual Driver Support**: Tries both new and legacy MySQL drivers
4. **Production Ready**: Easy to switch between dev/test/prod environments
5. **XAMPP Compatible**: Works out-of-the-box with XAMPP defaults