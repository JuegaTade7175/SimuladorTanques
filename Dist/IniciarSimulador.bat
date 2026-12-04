@echo off
setlocal
cd /d "%~dp0"

set "JAVA=%~dp0jre8u512-b09\bin\java.exe"
if not exist "%JAVA%" (
    echo No se encuentra el runtime Java incluido.
    pause
    exit /b 1
)
if not exist "%~dp0SimuladorTanques.jar" (
    echo No se encuentra SimuladorTanques.jar. Prepara la distribucion primero.
    pause
    exit /b 1
)

"%JAVA%" -Xms512m -Xmx2g -XX:+UseG1GC -Dfile.encoding=UTF-8 -cp "%~dp0SimuladorTanques.jar;%~dp0lib/*" com.ejercito.simulador.SimuladorPrincipal %*
if errorlevel 1 pause
