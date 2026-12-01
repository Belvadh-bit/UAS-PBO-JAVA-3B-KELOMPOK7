@echo off
REM ==========================================================
REM  Build BankSampahKu.jar (runnable, driver MySQL ikut di dalam jar)
REM  Syarat: JDK 17+ terpasang, dan mysql-connector-j-x.x.x.jar ada di folder lib\
REM  Hasil : release\BankSampahKu.jar  ->  java -jar release\BankSampahKu.jar
REM ==========================================================
setlocal
cd /d "%~dp0"

if not exist lib\mysql-connector-j*.jar (
    echo [GAGAL] Taruh file mysql-connector-j-x.x.x.jar di folder lib\ dulu.
    pause
    exit /b 1
)

if exist build rmdir /s /q build
mkdir build\classes

echo [1/4] Kompilasi source code...
dir /s /b src\*.java > build\sources.txt
javac --release 17 -encoding UTF-8 -d build\classes @build\sources.txt
if errorlevel 1 ( echo [GAGAL] Kompilasi error. & pause & exit /b 1 )

echo [2/4] Menggabungkan driver MySQL ke dalam jar...
pushd build\classes
for %%f in (..\..\lib\mysql-connector-j*.jar) do jar xf "%%f"
if exist META-INF\MANIFEST.MF del META-INF\MANIFEST.MF
del /q META-INF\*.SF META-INF\*.RSA META-INF\*.DSA 2>nul
popd

echo [3/4] Membuat release\BankSampahKu.jar...
if not exist release mkdir release
> build\manifest.txt echo Main-Class: banksampah.Main
jar --create --file release\BankSampahKu.jar --manifest build\manifest.txt -C build\classes .
if errorlevel 1 ( echo [GAGAL] Gagal membuat jar. & pause & exit /b 1 )

echo [4/4] Menyalin driver ke release\lib (cadangan)...
if not exist release\lib mkdir release\lib
copy /y lib\mysql-connector-j*.jar release\lib\ >nul

echo.
echo SELESAI. Jalankan dengan:  java -jar release\BankSampahKu.jar
pause
