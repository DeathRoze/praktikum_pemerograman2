#!/bin/sh
# Kompilasi aplikasi dan pengujian ke folder out/
set -e
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
javac -encoding UTF-8 -cp out -d out $(find test -name '*.java')
echo "Build selesai. Jalankan aplikasi: java -cp out inventaris.Main"
