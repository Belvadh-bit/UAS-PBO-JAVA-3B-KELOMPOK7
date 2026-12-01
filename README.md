# BankSampahKu – Sistem Bank Sampah Digital & Daur Ulang

> **UAS Pemrograman Berorientasi Objek (SYS61516)** · S1 Sistem Informasi · Semester Gasal 2026/2027
> Dosen: Taufik Ridwan · Tema no. 7: **Sistem Bank Sampah Digital & Daur Ulang**

## Identitas Kelompok
| | |
|---|---|
| **Kelas** | `3B` |
| **Kelompok** | `7` |

| No | Nama | NIM |
|---|---|---|
| 1 | `Belva Dhia Haqqina ` | `2510631250029` |
| 2 | `Ramzi Arashyi Andana Kanz` | `2510631250002` |


## Deskripsi Singkat
**BankSampahKu** adalah aplikasi desktop **Java Swing** yang terhubung ke **MySQL** lewat JDBC untuk mengelola bank sampah warga.
Petugas login lalu mencatat **setoran sampah** (plastik, kertas, logam). Berat setoran otomatis dikonversi menjadi **poin** sesuai aturan tiap kategori.
Petugas juga mengelola data **nasabah** dan melayani **penukaran poin** menjadi tunai, sembako, atau pulsa, lengkap dengan **struk** yang bisa dicetak.
Dashboard menampilkan statistik, rekap per kategori, dan aktivitas terbaru.

## Tampilan Fitur
<sub>Klik gambar untuk melihat ukuran penuh.</sub>

<table>
  <tr>
    <td colspan="2" align="center">
      <a href="docs/1-dashboard.png"><img src="docs/thumbs/1-dashboard.png" alt="Dashboard" width="100%"></a><br>
      <b>📊 Dashboard</b><br>
      <sub>Kartu statistik, rekap per kategori, tabel tarif, dan aktivitas terbaru</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <a href="docs/0-login.png"><img src="docs/thumbs/0-login.png" alt="Login Admin" width="100%"></a><br>
      <b>🔐 Login Admin</b><br>
      <sub>Password hash SHA-256 + salt, terkunci 30 detik setelah 5× salah</sub>
    </td>
    <td width="50%" align="center">
      <a href="docs/2-setor-sampah.png"><img src="docs/thumbs/2-setor-sampah.png" alt="Setor Sampah" width="100%"></a><br>
      <b>♻️ Setor Sampah</b><br>
      <sub>Konversi poin otomatis per kategori, pencarian &amp; filter, ubah/hapus</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <a href="docs/3-nasabah.png"><img src="docs/thumbs/3-nasabah.png" alt="Nasabah" width="100%"></a><br>
      <b>👥 Nasabah</b><br>
      <sub>Pendaftaran warga, saldo poin &amp; total berat setoran, CRUD + pencarian</sub>
    </td>
    <td width="50%" align="center">
      <a href="docs/4-tukar-poin.png"><img src="docs/thumbs/4-tukar-poin.png" alt="Tukar Poin" width="100%"></a><br>
      <b>💱 Tukar Poin</b><br>
      <sub>Tukar ke Tunai, Sembako (bonus 5%), atau Pulsa dengan cek saldo &amp; minimal poin</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <a href="docs/5-mutasi-poin.png"><img src="docs/thumbs/5-mutasi-poin.png" alt="Mutasi Poin" width="100%"></a><br>
      <b>📜 Mutasi Poin</b><br>
      <sub>Riwayat setoran &amp; penukaran per nasabah dengan saldo berjalan</sub>
    </td>
    <td width="50%" align="center">
      <a href="docs/6-struk.png"><img src="docs/thumbs/6-struk.png" alt="Struk Penukaran" width="100%"></a><br>
      <b>🧾 Struk Penukaran</b><br>
      <sub>Pratinjau, cetak ke printer thermal 58/80 mm atau A4, dan simpan PNG</sub>
    </td>
  </tr>
</table>

## Kebutuhan Sistem
| Komponen | Versi |
|---|---|
| **JDK** | Java **17** atau lebih baru (diuji dengan JDK 21) |
| **DBMS** | **MySQL 8.x** atau **MariaDB 10.4+** (mis. bawaan **XAMPP 8.x**) |
| **Driver JDBC** | MySQL Connector/J **8.0.33 – 9.x** |
| **OS** | Windows / Linux / macOS (resolusi layar minimal 1280 × 720) |
| **IDE (opsional)** | VS Code (Extension Pack for Java) atau NetBeans |

## Fitur
| Menu | Fitur |
|---|---|
| **Login Admin** | Halaman login sebelum masuk dashboard. Password disimpan sebagai hash SHA-256 + salt, tombol dikunci 30 detik setelah 5 kali salah, ada opsi tampilkan password, dan tombol **Keluar** di topbar untuk logout |
| **Dashboard** | Kartu statistik (nasabah, total sampah kg, saldo poin, poin ditukar), rekap per kategori dengan bar persentase, tabel tarif, aktivitas terbaru |
| **Setor Sampah** | Pencatatan penimbangan sampah warga, konversi poin otomatis per kategori, tabel riwayat + pencarian + filter kategori, ubah & hapus |
| **Nasabah** | Pendaftaran warga, akumulasi saldo poin & total berat setoran, pencarian, ubah, hapus, dialog **mutasi poin** (riwayat transaksi + saldo berjalan) |
| **Tukar Poin** | Penarikan / penukaran poin menjadi Tunai, Sembako (bonus 5%), atau Pulsa; cek saldo & minimal poin; riwayat + filter, ubah & hapus (poin dikembalikan). **Struk otomatis muncul setelah penukaran berhasil**, bisa dicetak ulang dari riwayat (pilih baris → **Cetak Struk**, atau klik dua kali baris) |

### CRUD
| Operasi | Di mana |
|---|---|
| **Create** | Simpan setoran, daftarkan nasabah, proses penukaran |
| **Read** | Tabel di setiap menu + **pencarian langsung** + **filter** (kategori sampah / jenis penukaran) |
| **Update** | Klik baris tabel → ubah form → **Simpan** |
| **Delete** | Klik baris tabel → **Hapus** → konfirmasi |

### Login Admin
| | |
|---|---|
| Username bawaan | `admin` |
| Password bawaan | `admin123` |

Akun disimpan di tabel `admin` (ikut ter-import dari `bank_sampah_db.sql`). **Ganti password bawaan** sebelum dipakai sungguhan. Untuk membuat admin baru, hitung hash dengan rumus `SHA-256(salt + password)`, contoh di MySQL:
```sql
INSERT INTO admin (username, nama_lengkap, salt, password_hash)
VALUES ('petugas1', 'Nama Petugas', 'garam-acak-1', SHA2(CONCAT('garam-acak-1', 'passwordBaru'), 256));
```

### Cetak Struk Penukaran
Struk berisi: no. struk, tanggal, petugas (admin yang login), data nasabah, jenis penukaran, poin ditukar, kurs & bonus, **nilai diterima**, saldo sebelum/sesudah, catatan, dan kolom tanda tangan.
- **Pratinjau** tampil dulu; hasil cetak sama persis dengan pratinjau.
- **Ukuran kertas**: Thermal 80 mm, Thermal 58 mm, atau A4.
- **Cetak Struk** memakai dialog printer bawaan sistem (bisa juga pilih printer virtual *Microsoft Print to PDF* untuk menyimpan PDF).
- **Simpan Gambar** menyimpan struk sebagai PNG (cadangan kalau tidak ada printer).

### Aturan konversi poin (1 poin = Rp 1)
| Kategori | Jenis & tarif (poin/kg) | Aturan khusus |
|---|---|---|
| Plastik | Botol PET 4.000 • Gelas Plastik 3.000 • Kresek/Campur 1.000 | Bersih & terpilah: **bonus +20%** |
| Kertas | Kardus 2.500 • HVS/Arsip 3.000 • Koran/Majalah 2.000 | Berat dihitung **per 0,5 kg** (dibulatkan ke bawah); basah/tercampur **−30%** |
| Logam | Aluminium 12.000 • Besi 4.000 • Tembaga 55.000 | Kotor/berkarat **−10%**; setoran **≥ 5 kg bonus +500 poin** |

| Penukaran | Minimal | Nilai |
|---|---|---|
| Tunai | 10.000 poin | 1 poin = Rp 1 |
| Sembako | 25.000 poin | bonus 5% (1 poin = Rp 1,05) |
| Pulsa | 5.000 poin | 1 poin = Rp 1 |

Aturan validasi: penukaran tidak boleh melebihi saldo; setoran yang poinnya sudah ditukar tidak bisa dihapus/dikurangi; No. HP nasabah tidak boleh ganda.

## Penerapan 4 Pilar PBO

| Konsep | Di mana | Penjelasan |
|---|---|---|
| **Abstraction** | `KategoriSampah` & `Transaksi` (abstract class), `Konversi` (interface) | `KategoriSampah` tidak bisa di-`new`; method `getKode()`, `getNama()`, `getDaftarJenis()`, `getTabelTarif()` abstrak. Interface `Konversi` mewajibkan `konversiPoin()` dan `getAturanKonversi()`. `Transaksi` mewajibkan `getPerubahanPoin()`, `getJenisTransaksi()`, `getKeterangan()`. |
| **Encapsulation** | Semua atribut model `private` | Setter memvalidasi: berat 0–500 kg, jenis harus sesuai kategori, No. HP 10–14 digit, nama min. 3 huruf, minimal poin penukaran. Saldo `Nasabah` hanya bisa berubah lewat `tambahPoin()` / `kurangiPoin()` yang menolak saldo minus. |
| **Inheritance** | `SampahPlastik`, `SampahKertas`, `SampahLogam` → `KategoriSampah`; `Setoran`, `Penarikan` → `Transaksi` | Atribut umum (jenis, berat, bersih / kode, nasabah, tanggal) diwarisi dari induk. |
| **Polymorphism** | `konversiPoin()`, `getPerubahanPoin()`, `getKeterangan()` | Tiap kategori meng-*override* `konversiPoin()` dengan aturan berbeda. `Setoran.getPerubahanPoin()` positif, `Penarikan.getPerubahanPoin()` negatif. Riwayat memakai `LinkedList<Transaksi>` yang berisi Setoran **dan** Penarikan sekaligus. |

## Penerapan Java Collections Framework

| Materi | Di mana | Fungsinya |
|---|---|---|
| **ArrayList** | Semua DAO (`cari()`, `semua()`), data tabel di `MainFrame` | Menampung hasil `SELECT` nasabah / setoran / penarikan |
| **LinkedList** | `BankSampahService.riwayatTransaksi()`, `aktivitasTerbaru()`, `MutasiDialog` | Riwayat transaksi gabungan (`addLast`), dipotong dengan `removeLast()`, ditelusuri mundur dengan `descendingIterator()` |
| **HashMap** | `hitungSaldo()` (id → Nasabah), `rekapKategori()` (kategori → berat & poin), tabel tarif tiap kategori (jenis → poin/kg), `MutasiDialog` (kode → saldo berjalan) | Pencarian cepat berdasarkan kunci |
| **HashSet** | `simpanNasabah()` (No. HP terdaftar), `nasabahAktif()` (id nasabah unik), `Tema.pilihFont()` | Kumpulan nilai unik + `contains()` |
| **For-each** | Mengisi tabel, rekap kategori, hitung saldo penarikan, dll. | `for (Setoran s : dataSetoran)` |
| **Iterator** | `hitungSaldo()`, merge riwayat di `riwayatTransaksi()`, statistik dashboard, `MutasiDialog` | `while (it.hasNext()) { ... it.next(); }` |
| **Generic dasar** | `Pasangan<K, V>` (kelas generic buatan sendiri), `totalPerubahanPoin(ArrayList<T>)` & `berikutnya(Iterator<T>)` (method generic), semua `ArrayList<...>`, `HashMap<...>` | Tipe aman tanpa casting |


## Class Diagram
![Class Diagram](docs/class-diagram.png)

Versi resolusi tinggi: [`docs/class-diagram.png`](docs/class-diagram.png) · versi vektor: [`docs/class-diagram.svg`](docs/class-diagram.svg)

## Struktur Repositori
```
UAS-PBO-Java-[Kelas]-Kelompok[Nomor]/
├── README.md                     <- halaman ini
├── src/banksampah/               <- seluruh source code Java (lihat package di bawah)
├── database/bank_sampah_db.sql   <- struktur tabel + data awal (dummy) untuk pengujian
├── docs/
│   ├── Laporan-Akhir-UAS-PBO.pdf <- laporan akhir (UML, implementasi kode, black-box testing)
│   ├── class-diagram.png         <- Class Diagram resolusi tinggi
│   ├── class-diagram.svg         <- Class Diagram (vektor)
│   ├── 0-login.png ... 6-struk.png  <- screenshot aplikasi
│   └── thumbs/                   <- thumbnail fitur untuk README
├── release/
│   ├── BankSampahKu.jar          <- aplikasi siap jalan (java -jar)
│   └── lib/                      <- library pendukung (mysql-connector-j)
├── lib/                          <- taruh mysql-connector-j di sini untuk build / IDE
├── build-release.bat             <- build ulang jar (Windows)
├── build-release.sh              <- build ulang jar (Linux / macOS)
└── .vscode/                      <- pengaturan VS Code (siap Run)
```

### Package source code
```
src/banksampah/
├── Main.java                     <- titik masuk aplikasi
├── model/
│   ├── Admin.java                    (akun admin untuk login)
│   ├── Konversi.java                 (interface)
│   ├── KategoriSampah.java           (abstract class)
│   ├── SampahPlastik.java            (subclass)
│   ├── SampahKertas.java             (subclass)
│   ├── SampahLogam.java              (subclass)
│   ├── Transaksi.java                (abstract class)
│   ├── Setoran.java                  (subclass)
│   ├── Penarikan.java                (subclass + enum JenisPenukaran)
│   └── Nasabah.java
├── db/Koneksi.java               <- konfigurasi koneksi JDBC
├── dao/                          <- query CRUD per tabel
│   ├── AdminDAO.java                 (verifikasi login)
│   ├── NasabahDAO.java
│   ├── SetoranDAO.java
│   ├── PenarikanDAO.java
│   └── KodeOtomatis.java
├── service/BankSampahService.java  <- saldo, validasi, rekap, riwayat (collection)
├── util/
│   ├── Format.java               <- format angka, rupiah, kg, tanggal
│   ├── Keamanan.java             <- hash password SHA-256 + salt
│   ├── Struk.java                <- isi struk penukaran (daftar baris)
│   └── Pasangan.java             <- kelas generic Pasangan<K, V>
└── view/
    ├── LoginFrame.java           <- halaman login admin
    ├── StrukDialog.java          <- pratinjau + cetak struk (thermal / A4 / PNG)
    └── MainFrame.java            <- seluruh tampilan GUI (sidebar, 4 halaman, dialog mutasi,
                                     komponen modern sebagai nested class)
```

## Cara Menjalankan

### 1. Siapkan database
1. Jalankan **XAMPP**, lalu Start **Apache** dan **MySQL**.
2. Buka `http://localhost/phpmyadmin`, buka tab **Import**, pilih `database/bank_sampah_db.sql`, lalu klik **Import**.
   (Atau lewat terminal: `mysql -u root < database/bank_sampah_db.sql`)
3. Database `bank_sampah_db` terbentuk dengan tabel `admin`, `nasabah`, `setoran`, `penarikan` beserta data contoh.

### 2. Jalankan aplikasi (file .jar)
Unduh `BankSampahKu.jar` dari folder [`release/`](release/) atau dari menu **Releases** repositori ini, lalu jalankan:
```bash
java -jar BankSampahKu.jar
```
Login dengan **username `admin`** dan **password `admin123`**.

> Jika muncul *"No suitable driver found"*, salin `mysql-connector-j-x.x.x.jar` ke folder `release/lib/`, lalu jalankan perintah di atas dari dalam folder `release/`.

### 3. Pengaturan koneksi (opsional)
Bawaan: `localhost:3306`, user `root`, password kosong (bawaan XAMPP). Kalau berbeda, berikan saat menjalankan:
```bash
java -Ddb.user=root -Ddb.pass=rahasia -Ddb.url="jdbc:mysql://localhost:3306/bank_sampah_db?serverTimezone=Asia/Jakarta" -jar BankSampahKu.jar
```
atau ubah nilai bawaan di `src/banksampah/db/Koneksi.java`.

### 4. Menjalankan dari source code
1. Unduh **MySQL Connector/J** (Platform Independent) dari https://dev.mysql.com/downloads/connector/j/, lalu salin `mysql-connector-j-x.x.x.jar` ke folder **`lib/`**.
2. **VS Code**: instal *Extension Pack for Java*, **Open Folder** repositori ini, buka `src/banksampah/Main.java`, lalu klik **Run** (F5 → *Jalankan BankSampahKu*).
3. **NetBeans**: **New Project → Java with Ant → Java Project with Existing Sources**, tambahkan folder `src`, klik kanan **Libraries → Add JAR/Folder**, pilih jar connector, set Main Class `banksampah.Main`, lalu tekan **F6**.

### 5. Build ulang file .jar
Dengan connector di folder `lib/`, jalankan `build-release.bat` (Windows) atau `bash build-release.sh` (Linux/macOS).
Hasilnya `release/BankSampahKu.jar` sudah **berisi driver MySQL di dalamnya**, jadi cukup dijalankan dengan `java -jar`.

## Desain Database
- **nasabah**: id (PK), kode (unik), nama, no_hp (unik), alamat, tanggal_daftar
- **setoran**: id (PK), kode, nasabah_id (FK), kategori, jenis, berat_kg, bersih, poin, tanggal, catatan
- **penarikan**: id (PK), kode, nasabah_id (FK), jenis, jumlah_poin, nilai_rupiah, tanggal, catatan
- **admin**: id (PK), username (unik), nama_lengkap, salt, password_hash, dibuat

Relasi: satu nasabah memiliki banyak setoran dan banyak penarikan (1 : N, *ON DELETE CASCADE*).
Saldo poin = total poin setoran − total poin penarikan (dihitung oleh aplikasi).

