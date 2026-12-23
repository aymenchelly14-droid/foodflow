@echo off
REM Wrapper Maven pour FoodFlow : telecharge Apache Maven une seule fois, puis l'execute.
setlocal

set "MAVEN_VERSION=3.9.9"
set "DIST_DIR=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%"
set "MAVEN_HOME=%DIST_DIR%\apache-maven-%MAVEN_VERSION%"
set "MAVEN_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip"

if exist "%MAVEN_HOME%\bin\mvn.cmd" goto lancer

echo Telechargement de Maven %MAVEN_VERSION% (une seule fois)...
if not exist "%DIST_DIR%" mkdir "%DIST_DIR%"
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri '%MAVEN_URL%' -OutFile '%DIST_DIR%\maven.zip'; Expand-Archive -Path '%DIST_DIR%\maven.zip' -DestinationPath '%DIST_DIR%' -Force; Remove-Item '%DIST_DIR%\maven.zip'"
if errorlevel 1 (
    echo Echec du telechargement de Maven. Verifiez votre connexion Internet.
    exit /b 1
)

:lancer
call "%MAVEN_HOME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
