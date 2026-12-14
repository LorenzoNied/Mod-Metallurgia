@echo off
setlocal
cd /d "%~dp0"
set "STUDIO_PYTHON=%USERPROFILE%\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe"
if exist "%STUDIO_PYTHON%" (
  "%STUDIO_PYTHON%" "plugins\weapon_textures\install.py"
  if errorlevel 1 goto failure
  "%STUDIO_PYTHON%" "plugins\weapon_textures\studio.py"
) else (
  py -3 "plugins\weapon_textures\install.py"
  if errorlevel 1 goto failure
  py -3 "plugins\weapon_textures\studio.py"
)
if errorlevel 1 goto failure
exit /b 0
:failure
echo.
echo Consulte plugins\weapon_textures\README.md para instalar as dependencias.
pause
exit /b 1
