@echo off
setlocal EnableExtensions
title EduManage - Interview Demo Launcher

:: Auto-detect local portable tools if present, otherwise use system PATH/env
if exist "C:\Users\hp\tools\jdk-17.0.21.1+2\bin\java.exe" set "JAVA_HOME=C:\Users\hp\tools\jdk-17.0.21.1+2"
if exist "C:\Users\hp\tools\apache-maven-3.9.16\bin\mvn.cmd" set "MAVEN_HOME=C:\Users\hp\tools\apache-maven-3.9.16"
if exist "C:\Users\hp\tools\apache-tomcat-10.1.62\bin\catalina.bat" set "CATALINA_HOME=C:\Users\hp\tools\apache-tomcat-10.1.62"
if exist "C:\Users\hp\tools\mysql-8.0.40-winx64\bin\mysqld.exe" set "MYSQL_HOME=C:\Users\hp\tools\mysql-8.0.40-winx64"
if exist "C:\Users\hp\tools\mysql-data" set "MYSQL_DATA=C:\Users\hp\tools\mysql-data"

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if defined MAVEN_HOME set "PATH=%MAVEN_HOME%\bin;%PATH%"
if defined MYSQL_HOME set "PATH=%MYSQL_HOME%\bin;%PATH%"

echo.
echo ============================================================
echo   EduManage - Student Management System (Live Demo)
echo ============================================================
echo.

:: [1/5] Start MySQL 8 if not already listening on 3306
echo [1/5] Checking MySQL 8 database server...
netstat -ano | findstr ":3306 " | findstr "LISTENING" >nul
if errorlevel 1 (
    if defined MYSQL_HOME (
        start "EduManage MySQL 8" /min "%MYSQL_HOME%\bin\mysqld.exe" --basedir="%MYSQL_HOME%" --datadir="%MYSQL_DATA%" --port=3306
        echo       Starting MySQL 8...
        powershell -NoProfile -Command "for($i=0;$i -lt 20;$i++){try{$c=New-Object Net.Sockets.TcpClient('127.0.0.1',3306);$c.Close();exit 0}catch{Start-Sleep -Milliseconds 500}}; exit 1"
        if errorlevel 1 (
            echo [ERROR] MySQL 8 did not start on port 3306.
            pause
            exit /b 1
        )
    ) else (
        echo [ERROR] MySQL is not running on port 3306. Please start MySQL 8 first.
        pause
        exit /b 1
    )
)
echo       [OK] MySQL 8 is ready on port 3306.

:: [2/5] Verify edumanage_db exists; auto-seed if missing
echo [2/5] Checking edumanage_db schema...
for /f "delims=" %%D in ('mysql -h 127.0.0.1 -P 3306 -u root -N -s -e "SELECT SCHEMA_NAME FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME='edumanage_db';" 2^>nul') do set "DB_EXISTS=%%D"
if not "%DB_EXISTS%"=="edumanage_db" (
    echo       Initializing edumanage_db from database\database.sql...
    mysql -h 127.0.0.1 -P 3306 -u root < "%~dp0database\database.sql"
    if errorlevel 1 (
        echo [ERROR] Failed to initialize edumanage_db. Check MySQL credentials.
        pause
        exit /b 1
    )
)
echo       [OK] edumanage_db verified.

:: [3/5] Incremental Maven build (fast when up-to-date)
echo [3/5] Building EduManage WAR...
pushd "%~dp0"
call mvn package -DskipTests -o -q
if errorlevel 1 (
    call mvn package -DskipTests -q
    if errorlevel 1 (
        echo [ERROR] Maven build failed.
        popd
        pause
        exit /b 1
    )
)
echo       [OK] Build ready (target\edumanage.war).

:: [4/5] Deploy to Apache Tomcat 10.1 & start if needed
echo [4/5] Deploying to Apache Tomcat 10.1...
if not defined CATALINA_HOME (
    echo [ERROR] CATALINA_HOME is not set. Please set CATALINA_HOME to your Tomcat 10.1 folder.
    popd
    pause
    exit /b 1
)
copy /Y "target\edumanage.war" "%CATALINA_HOME%\webapps\edumanage.war" >nul
popd

netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul
if errorlevel 1 (
    start "EduManage Tomcat 10.1" /min cmd /c ""%CATALINA_HOME%\bin\catalina.bat" run"
    echo       Starting Tomcat on port 8080...
) else (
    echo       Tomcat running; waiting for hot redeploy...
)

:: [5/5] Wait until HTTP 200 on /edumanage/login before opening browser
echo [5/5] Waiting for http://localhost:8080/edumanage/login ...
powershell -NoProfile -Command "for($i=0;$i -lt 30;$i++){try{$r=Invoke-WebRequest -Uri 'http://localhost:8080/edumanage/login' -UseBasicParsing -TimeoutSec 2; if($r.StatusCode -eq 200){exit 0}}catch{}; Start-Sleep -Seconds 1}; exit 1"
if errorlevel 1 (
    echo [WARN] Tomcat is still starting up. Check the Tomcat window if the page does not load immediately.
) else (
    echo       [OK] Application is live!
)

echo.
echo ============================================================
echo   READY FOR DEMO
echo   URL      : http://localhost:8080/edumanage/login
echo   Username : admin
echo   Password : Admin@123
echo   Stop App : Run stop-edumanage.bat when finished
echo ============================================================
echo.

start "" "http://localhost:8080/edumanage/login"
endlocal
