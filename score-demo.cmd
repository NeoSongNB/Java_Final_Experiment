@echo off
cd /d "%~dp0"
set "protocol=%~1"
if not defined protocol set /p "protocol=Protocol (tcp/udp): "
if /i "%protocol%"=="TCP" set "protocol=tcp"
if /i "%protocol%"=="UDP" set "protocol=udp"
if not "%protocol%"=="tcp" if not "%protocol%"=="udp" exit /b 1
call mvn -q compile
if errorlevel 1 (
    pause
    exit /b 1
)
start "ScoreServer - %protocol%" cmd /k "chcp 65001 >nul && java -cp target/classes %protocol%.ScoreServer"
timeout /t 2 /nobreak >nul
for %%c in (ClientA ClientB ClientC) do (
    start "%%c - %protocol%" cmd /k "chcp 65001 >nul && java -cp target/classes %protocol%.ScoreClient %%c"
)
