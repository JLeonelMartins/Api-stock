@echo off
cd /d "%~dp0"

echo Iniciando sistema de stock...
docker compose up -d --build

echo.
echo Sistema iniciado correctamente.
echo Abriendo navegador...
start http://localhost:5173

pause