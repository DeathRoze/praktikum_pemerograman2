@echo off
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
dir /s /b test\*.java > sources-test.txt
javac -encoding UTF-8 -d out @sources.txt || exit /b 1
javac -encoding UTF-8 -cp out -d out @sources-test.txt || exit /b 1
del sources.txt sources-test.txt
echo Build selesai. Jalankan aplikasi: java -cp out inventaris.Main
