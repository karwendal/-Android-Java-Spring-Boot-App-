@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup batch script
@REM ----------------------------------------------------------------------------

@if "%DEBUG%"=="" @echo off
@REM set %HOME% to equivalent of $HOME
if "%HOME%" == "" (set "HOME=%HOMEDRIVE%%HOMEPATH%")

set "MAVEN_PROJECTBASEDIR=%~dp0"
cd "%MAVEN_PROJECTBASEDIR%"

set "MVNW_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.9.6/maven-wrapper-3.9.6.jar"
set "MVNW_PATH=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"

if not exist "%MVNW_PATH%" (
    mkdir "%MAVEN_PROJECTBASEDIR%.mvn\wrapper" 2>nul
    echo Downloading Maven Wrapper...
    powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri '%MVNW_URL%' -OutFile '%MVNW_PATH%'}"
)

if not exist "%MVNW_PATH%" (
    echo ERROR: Maven wrapper not found. Please install Maven manually.
    pause
    exit /b 1
)

"%JAVA_HOME%\bin\java" -jar "%MVNW_PATH%" %*
exit /b %ERRORLEVEL%
