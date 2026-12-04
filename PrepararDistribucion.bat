@echo off
setlocal
cd /d "%~dp0"

call Compilar.bat
if errorlevel 1 exit /b 1
call OfuscarProyecto.bat
if errorlevel 1 exit /b 1

copy /y "target\SimuladorTanques-ofuscado.jar" "Dist\SimuladorTanques.jar" >nul
if not exist "Dist\lib" mkdir "Dist\lib"
xcopy "lib\*.jar" "Dist\lib\" /y /q >nul
if errorlevel 1 exit /b 1

echo Distribucion lista en Dist.
echo Para la prueba actual, ejecuta Dist\IniciarSimulador.bat
