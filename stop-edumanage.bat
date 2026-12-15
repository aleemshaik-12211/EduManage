@echo off
setlocal EnableExtensions
title EduManage - Stop Demo Servers

if exist "C:\Users\hp\tools\jdk-17.0.21.1+2\bin\java.exe" set "JAVA_HOME=C:\Users\hp\tools\jdk-17.0.21.1+2"
if exist "C:\Users\hp\tools\apache-tomcat-10.1.62\bin\shutdown.bat" set "CATALINA_HOME=C:\Users\hp\tools\apache-tomcat-10.1.62"
if exist "C:\Users\hp\tools\mysql-8.0.40-winx64\bin\mysqladmin.exe" set "MYSQL_HOME=C:\Users\hp\tools\mysql-8.0.40-winx64"

if defined CATALINA_HOME (
    echo Stopping Apache Tomcat...
    call "%CATALINA_HOME%\bin\shutdown.bat" >nul 2>&1
)

if defined MYSQL_HOME (
    echo Stopping MySQL 8...
    "%MYSQL_HOME%\bin\mysqladmin.exe" -h 127.0.0.1 -P 3306 -u root shutdown >nul 2>&1
)

echo EduManage servers stopped cleanly.
timeout /t 2 >nul
endlocal

