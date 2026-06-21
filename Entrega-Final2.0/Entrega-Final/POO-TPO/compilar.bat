@echo off
echo Compilando proyecto...
mvn clean package -q
if %errorlevel% neq 0 (
    echo.
    echo ERROR: Fallo la compilacion con Maven.
    echo Asegurate de tener Maven instalado (mvn -version) o compila desde IntelliJ IDEA.
    pause
    exit /b 1
)
echo.
echo Compilacion exitosa. JAR generado en: target\clinica-dental.jar
echo Para ejecutar: java -jar target\clinica-dental.jar
echo             o doble clic en ejecutar.bat
