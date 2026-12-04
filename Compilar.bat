@echo off
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo No encuentro javac. Configura un JDK 8 de 64 bits en PATH.
    exit /b 1
)

if not exist "target" mkdir "target"
if exist "target\classes" rmdir /s /q "target\classes"
mkdir "target\classes"

(for /r src %%F in (*.java) do echo %%F) > "target\sources.txt"
javac -encoding UTF-8 -source 1.8 -target 1.8 -cp "lib/*" -d "target/classes" @"target/sources.txt"
if errorlevel 1 exit /b 1

jar cfe "target/SimuladorTanques.jar" com.ejercito.simulador.SimuladorPrincipal -C "target/classes" .
if errorlevel 1 exit /b 1

echo Compilado: target\SimuladorTanques.jar
