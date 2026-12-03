@echo off
setlocal

set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"

if not exist "%ADB%" (
    echo [ERROR] No se encontro adb en:
    echo %ADB%
    echo.
    echo Revisa que Android SDK Platform-Tools este instalado.
    pause
    exit /b 1
)

echo Iniciando servidor ADB...
"%ADB%" start-server

echo.
echo Dispositivos conectados:
"%ADB%" devices

echo.
echo Configurando redireccion del puerto 8080...
"%ADB%" -d reverse tcp:8080 tcp:8080

if errorlevel 1 (
    echo.
    echo [ERROR] No se pudo configurar adb reverse.
    echo Verifica que el telefono este conectado por USB
    echo y que la depuracion USB este activa.
    pause
    exit /b 1
)

echo.
echo Redireccion activa:
"%ADB%" -d reverse --list

echo.
echo Listo. Ya puedes usar la app.
pause
