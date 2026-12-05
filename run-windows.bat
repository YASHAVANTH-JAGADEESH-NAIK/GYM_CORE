@echo off
setlocal
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven was not found. Install Maven 3.6.3 or later and add it to PATH.
  echo Then reopen this window and run run-windows.bat again.
  pause
  exit /b 1
)
if "%DB_USERNAME%"=="" set DB_USERNAME=root
if "%APP_ADMIN_USERNAME%"=="" set APP_ADMIN_USERNAME=admin
if "%APP_ADMIN_PASSWORD%"=="" set APP_ADMIN_PASSWORD=ChangeMe@123
if "%APP_PUBLIC_URL%"=="" set APP_PUBLIC_URL=http://localhost:8080
mvn spring-boot:run
endlocal
