@echo off
setlocal

:: Buscar java en el PATH primero
where java >nul 2>&1
if %errorlevel% == 0 (
    set JAVA_EXE=javaw
    goto :run
)

:: Usar el JDK bundled de IntelliJ IDEA
set IDEA_JAVA="C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.2\jbr\bin\javaw.exe"
if exist %IDEA_JAVA% (
    set JAVA_EXE=%IDEA_JAVA%
    goto :run
)

echo ERROR: No se encontro Java instalado.
echo Instala JDK 17 o superior desde: https://adoptium.net
pause
exit /b 1

:run
%JAVA_EXE% -jar "%~dp0target\clinica-dental.jar"
