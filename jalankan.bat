@echo off
rem Kompilasi dan jalankan demo AplikasiAntrean (JDK 21+).
chcp 65001 >nul
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out src\main\java\*.java || exit /b 1
java -cp "out;src\main\resources" AplikasiAntrean %*
