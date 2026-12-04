@echo off
setlocal
cd /d "%~dp0"

if not exist "target\SimuladorTanques.jar" (
    echo Falta target\SimuladorTanques.jar. Ejecuta Compilar.bat primero.
    exit /b 1
)

java -jar proguard/proguard.jar @proteger.pro
if errorlevel 1 exit /b 1

echo JAR ofuscado: target\SimuladorTanques-ofuscado.jar
echo Mapa de nombres: target\obfuscation.map
