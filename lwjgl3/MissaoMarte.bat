@echo off
rem Abre o Missao Marte no Windows. Deixe este arquivo na mesma pasta do MissaoMarte.jar.
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
    echo Java nao encontrado. Instale o Java 17 ou superior: https://adoptium.net
    pause
    exit /b 1
)

if not exist "MissaoMarte.jar" (
    echo MissaoMarte.jar nao encontrado nesta pasta.
    pause
    exit /b 1
)

start "" javaw -jar "MissaoMarte.jar"
