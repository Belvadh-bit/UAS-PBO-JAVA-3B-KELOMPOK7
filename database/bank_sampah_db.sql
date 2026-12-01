-- =============================================================
--  Database  : bank_sampah_db
--  Aplikasi  : BankSampahKu - Sistem Bank Sampah Digital & Daur Ulang
--  Jalankan  : phpMyAdmin (XAMPP) -> tab Import / SQL -> Go
-- =============================================================

CREATE DATABASE IF NOT EXISTS bank_sampah_db;
USE bank_sampah_db;

DROP TABLE IF EXISTS penarikan;
DROP TABLE IF EXISTS setoran;
DROP TABLE IF EXISTS nasabah;
DROP TABLE IF EXISTS admin;

-- Akun admin / petugas yang boleh masuk ke aplikasi
-- password_hash = SHA-256(salt + password), password asli tidak pernah disimpan
CREATE TABLE admin (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(30)  NOT NULL UNIQUE,
    nama_lengkap  VARCHAR(100) NOT NULL,
    salt          VARCHAR(32)  NOT NULL,
    password_hash CHAR(64)     NOT NULL,
    dibuat        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Warga yang terdaftar sebagai nasabah bank sampah
CREATE TABLE nasabah (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    kode           VARCHAR(20)  NOT NULL UNIQUE,
    nama           VARCHAR(100) NOT NULL,
    no_hp          VARCHAR(20)  NOT NULL UNIQUE,
    alamat         VARCHAR(150) NOT NULL,
    tanggal_daftar DATETIME     NOT NULL
);

-- Pencatatan penimbangan sampah (menambah saldo poin)
CREATE TABLE setoran (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    kode       VARCHAR(20)   NOT NULL UNIQUE,
    nasabah_id INT           NOT NULL,
    kategori   VARCHAR(10)   NOT NULL,          -- PLASTIK / KERTAS / LOGAM
    jenis      VARCHAR(30)   NOT NULL,          -- mis. Botol PET, Kardus, Aluminium
    berat_kg   DECIMAL(7,2)  NOT NULL,          -- hasil timbangan
    bersih     BOOLEAN       NOT NULL DEFAULT TRUE, -- sudah bersih & terpilah?
    poin       INT           NOT NULL,          -- hasil konversi (dihitung oleh aplikasi)
    tanggal    DATETIME      NOT NULL,
    catatan    VARCHAR(255)  NULL,
    CONSTRAINT chk_kategori CHECK (kategori IN ('PLASTIK','KERTAS','LOGAM')),
    CONSTRAINT fk_setoran_nasabah FOREIGN KEY (nasabah_id)
        REFERENCES nasabah(id) ON DELETE CASCADE
);

-- Penarikan / penukaran poin (mengurangi saldo poin)
CREATE TABLE penarikan (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    kode         VARCHAR(20)   NOT NULL UNIQUE,
    nasabah_id   INT           NOT NULL,
    jenis        VARCHAR(10)   NOT NULL,        -- TUNAI / SEMBAKO / PULSA
    jumlah_poin  INT           NOT NULL,
    nilai_rupiah DECIMAL(12,2) NOT NULL,
    tanggal      DATETIME      NOT NULL,
    catatan      VARCHAR(255)  NULL,
    CONSTRAINT chk_jenis CHECK (jenis IN ('TUNAI','SEMBAKO','PULSA')),
    CONSTRAINT fk_penarikan_nasabah FOREIGN KEY (nasabah_id)
        REFERENCES nasabah(id) ON DELETE CASCADE
);

-- ---------------- Data contoh ----------------
-- Login bawaan  ->  username: admin   |   password: admin123   (segera ganti!)
INSERT INTO admin (username, nama_lengkap, salt, password_hash) VALUES
 ('admin','Administrator','bsk-salt-01','7e2456f33e3547796d6e17d11036c6064b8f2d2fe8f537d4df08dae6c884502c');

INSERT INTO nasabah (kode, nama, no_hp, alamat, tanggal_daftar) VALUES
 ('NSB-0001','Budi Santoso',  '081234567890','RT 01 / RW 03, Telukjambe', DATE_SUB(NOW(), INTERVAL 30 DAY)),
 ('NSB-0002','Siti Aminah',   '082111222333','RT 02 / RW 03, Telukjambe', DATE_SUB(NOW(), INTERVAL 28 DAY)),
 ('NSB-0003','Rizky Pratama', '085777888999','RT 04 / RW 01, Puseurjaya', DATE_SUB(NOW(), INTERVAL 21 DAY)),
 ('NSB-0004','Dewi Lestari',  '089912345678','RT 03 / RW 02, Sukaharja',  DATE_SUB(NOW(), INTERVAL 14 DAY)),
 ('NSB-0005','Andi Wijaya',   '081398765432','RT 01 / RW 05, Karawang Barat', DATE_SUB(NOW(), INTERVAL 10 DAY)),
 ('NSB-0006','Nur Halimah',   '087855501234','RT 06 / RW 02, Sukaharja',  DATE_SUB(NOW(), INTERVAL 5 DAY));

-- poin = hasil aturan konversi tiap kategori (lihat README)
INSERT INTO setoran (kode, nasabah_id, kategori, jenis, berat_kg, bersih, poin, tanggal, catatan) VALUES
 ('STR-0001',1,'PLASTIK','Botol PET',     3.50, TRUE,  16800, DATE_SUB(NOW(), INTERVAL 20 DAY), NULL),
 ('STR-0002',1,'KERTAS', 'Kardus',        6.30, TRUE,  15000, DATE_SUB(NOW(), INTERVAL 18 DAY), 'Kardus bekas pindahan'),
 ('STR-0003',2,'LOGAM',  'Aluminium',     2.00, TRUE,  24000, DATE_SUB(NOW(), INTERVAL 17 DAY), 'Kaleng minuman'),
 ('STR-0004',2,'PLASTIK','Gelas Plastik', 2.00, FALSE,  6000, DATE_SUB(NOW(), INTERVAL 15 DAY), NULL),
 ('STR-0005',3,'KERTAS', 'Koran/Majalah', 4.00, FALSE,  5600, DATE_SUB(NOW(), INTERVAL 12 DAY), 'Sedikit basah'),
 ('STR-0006',3,'LOGAM',  'Besi',          7.50, TRUE,  30500, DATE_SUB(NOW(), INTERVAL 10 DAY), NULL),
 ('STR-0007',4,'PLASTIK','Kresek/Campur', 1.50, FALSE,  1500, DATE_SUB(NOW(), INTERVAL 8 DAY),  NULL),
 ('STR-0008',4,'LOGAM',  'Tembaga',       0.40, TRUE,  22000, DATE_SUB(NOW(), INTERVAL 7 DAY),  'Kabel bekas'),
 ('STR-0009',5,'KERTAS', 'HVS/Arsip',     5.00, TRUE,  15000, DATE_SUB(NOW(), INTERVAL 5 DAY),  NULL),
 ('STR-0010',5,'PLASTIK','Botol PET',     2.50, FALSE, 10000, DATE_SUB(NOW(), INTERVAL 3 DAY),  NULL),
 ('STR-0011',6,'LOGAM',  'Aluminium',     1.20, FALSE, 12960, DATE_SUB(NOW(), INTERVAL 2 DAY),  NULL),
 ('STR-0012',1,'PLASTIK','Gelas Plastik', 1.00, TRUE,   3600, DATE_SUB(NOW(), INTERVAL 1 DAY),  NULL);

INSERT INTO penarikan (kode, nasabah_id, jenis, jumlah_poin, nilai_rupiah, tanggal, catatan) VALUES
 ('TKR-0001',1,'TUNAI',   20000, 20000, DATE_SUB(NOW(), INTERVAL 6 DAY), NULL),
 ('TKR-0002',2,'SEMBAKO', 25000, 26250, DATE_SUB(NOW(), INTERVAL 4 DAY), 'Paket beras 5 kg + minyak'),
 ('TKR-0003',3,'PULSA',   10000, 10000, DATE_SUB(NOW(), INTERVAL 2 DAY), NULL);
