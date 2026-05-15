@echo off
echo Compilando proyecto Java...
echo.

if not exist "build" mkdir "build"

javac -d build src\structures\*.java src\utils\*.java src\server\*.java src\Main.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Compilacion exitosa!
    echo Archivos generados en: build\
) else (
    echo.
    echo ERROR: La compilacion fallo.
)

pause
