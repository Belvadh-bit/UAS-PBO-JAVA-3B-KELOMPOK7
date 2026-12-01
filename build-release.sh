#!/usr/bin/env bash
# ==========================================================
#  Build BankSampahKu.jar (runnable, driver MySQL ikut di dalam jar)
#  Syarat: JDK 17+ terpasang, dan mysql-connector-j-x.x.x.jar ada di folder lib/
#  Hasil : release/BankSampahKu.jar  ->  java -jar release/BankSampahKu.jar
# ==========================================================
set -e
cd "$(dirname "$0")"

shopt -s nullglob
DRIVER=(lib/mysql-connector-j*.jar)
if [ ${#DRIVER[@]} -eq 0 ]; then
    echo "[GAGAL] Taruh file mysql-connector-j-x.x.x.jar di folder lib/ dulu."
    exit 1
fi

rm -rf build && mkdir -p build/classes release/lib

echo "[1/4] Kompilasi source code..."
javac --release 17 -encoding UTF-8 -d build/classes $(find src -name '*.java')

echo "[2/4] Menggabungkan driver MySQL ke dalam jar..."
(cd build/classes && for f in "${DRIVER[@]}"; do jar xf "../../$f"; done \
    && rm -f META-INF/MANIFEST.MF META-INF/*.SF META-INF/*.RSA META-INF/*.DSA)

echo "[3/4] Membuat release/BankSampahKu.jar..."
echo "Main-Class: banksampah.Main" > build/manifest.txt
jar --create --file release/BankSampahKu.jar --manifest build/manifest.txt -C build/classes .

echo "[4/4] Menyalin driver ke release/lib (cadangan)..."
cp "${DRIVER[@]}" release/lib/

echo
echo "SELESAI. Jalankan dengan:  java -jar release/BankSampahKu.jar"
