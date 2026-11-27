@echo off
setlocal EnableDelayedExpansion

cd /d "%~dp0"

echo ========================================================
echo   Mengompilasi Kozzy Desktop GUI (PBO)
echo ========================================================

if exist "bin" rmdir /s /q "bin"
mkdir "bin"

if exist sources.txt del sources.txt

for /r "src" %%F in (*.java) do (
    set "file=%%~fF"
    set "file=!file:\=/!"
    echo "!file!" >> sources.txt
)

javac -encoding UTF-8 -Xlint:unchecked -cp "lib/*" -d bin @sources.txt

if errorlevel 1 (
    echo [GALAT] Kompilasi gagal.
) else (
    echo [SUKSES] Kompilasi berhasil tanpa galat!
)

if exist sources.txt del sources.txt

pause
