@echo off
cd /d "%~dp0"

echo Deteniendo sistema de stock...
docker compose down

echo.
echo Sistema detenido.
pause