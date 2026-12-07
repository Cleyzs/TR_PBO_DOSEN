-- =====================================================
-- DATABASE SIAsat / SIAKAD (versi 2) - 3NF
-- v2 = 18 tabel SIAsat + 3 tabel baru untuk Tugas Rancang PBO:
--      users, tugas, pengumpulan_tugas (+ kolom periode.aktif)
-- Cara pakai: phpMyAdmin > tab Import > pilih file ini > Go
-- Semua data di bagian akhir adalah DATA DUMMY.
-- =====================================================

CREATE DATABASE IF NOT EXISTS siasat_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE siasat_db;

-- Hapus tabel lama (aman dijalankan ulang kalau sebelumnya gagal di tengah)
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS pengumpulan_tugas, tugas, users, poin_kkm, rumpun_kkm, pembayaran, tagihan_item, tagihan,
  registrasi_ulang, presensi, krs, kelas, skala_nilai, ruang, periode,
  prasyarat, matakuliah, mahasiswa, dosen, prodi, fakultas;
SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================
-- 1. TABEL MASTER
-- =====================================================

CREATE TABLE fakultas (
  fakultas_id INT AUTO_INCREMENT PRIMARY KEY,
  nama        VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE prodi (
  prodi_id    INT AUTO_INCREMENT PRIMARY KEY,
  fakultas_id INT NOT NULL,
  nama_prodi  VARCHAR(100) NOT NULL,
  CONSTRAINT fk_prodi_fakultas
    FOREIGN KEY (fakultas_id) REFERENCES fakultas(fakultas_id)
) ENGINE=InnoDB;

-- tipe: dosen biasa atau asisten (di SIAsat asisten dicatat seperti dosen, SKS 0)
CREATE TABLE dosen (
  kode_dosen VARCHAR(10) PRIMARY KEY,
  nama       VARCHAR(100) NOT NULL,
  tipe       ENUM('dosen','asisten') NOT NULL DEFAULT 'dosen'
) ENGINE=InnoDB;

CREATE TABLE mahasiswa (
  nim             VARCHAR(10) PRIMARY KEY,
  nama            VARCHAR(100) NOT NULL,
  tempat_lahir    VARCHAR(50),
  tgl_lahir       DATE,
  nik             CHAR(16) UNIQUE,
  no_kk           CHAR(16),
  no_hp           VARCHAR(15),
  email           VARCHAR(100),
  no_rekening     VARCHAR(30),
  bank            VARCHAR(30),
  prodi_id        INT NOT NULL,
  kode_dosen_wali VARCHAR(10),
  CONSTRAINT fk_mhs_prodi
    FOREIGN KEY (prodi_id) REFERENCES prodi(prodi_id),
  CONSTRAINT fk_mhs_wali
    FOREIGN KEY (kode_dosen_wali) REFERENCES dosen(kode_dosen)
) ENGINE=InnoDB;

CREATE TABLE matakuliah (
  kode_mk VARCHAR(10) PRIMARY KEY,
  nama_mk VARCHAR(100) NOT NULL,
  sks     TINYINT NOT NULL
) ENGINE=InnoDB;

-- Prasyarat: satu MK bisa punya banyak prasyarat (many-to-many ke dirinya sendiri)
CREATE TABLE prasyarat (
  kode_mk           VARCHAR(10),
  kode_mk_prasyarat VARCHAR(10),
  PRIMARY KEY (kode_mk, kode_mk_prasyarat),
  CONSTRAINT fk_pras_mk
    FOREIGN KEY (kode_mk) REFERENCES matakuliah(kode_mk),
  CONSTRAINT fk_pras_mk_pras
    FOREIGN KEY (kode_mk_prasyarat) REFERENCES matakuliah(kode_mk)
) ENGINE=InnoDB;

-- semester: 1 = ganjil, 2 = genap, 3 = pendek (dari transkrip: 2025-2026/1, /2, /3)
CREATE TABLE periode (
  periode_id   INT AUTO_INCREMENT PRIMARY KEY,
  tahun_ajaran VARCHAR(9) NOT NULL,
  semester     TINYINT NOT NULL,
  reg_mulai    DATETIME,
  reg_selesai  DATETIME,
  aktif        TINYINT(1) NOT NULL DEFAULT 0,  -- 1 = periode kuliah yang sedang aktif
  UNIQUE (tahun_ajaran, semester)
) ENGINE=InnoDB;

CREATE TABLE ruang (
  kode_ruang VARCHAR(10) PRIMARY KEY,
  kapasitas  INT
) ENGINE=InnoDB;

CREATE TABLE skala_nilai (
  nilai_huruf VARCHAR(2) PRIMARY KEY,
  bobot       DECIMAL(3,2) NOT NULL
) ENGINE=InnoDB;

-- =====================================================
-- 2. TABEL AKADEMIK
-- =====================================================

-- Kode di SIAsat seperti "TC613B" = kode_mk "TC613" + huruf_kelas "B" (asumsi)
CREATE TABLE kelas (
  kelas_id      INT AUTO_INCREMENT PRIMARY KEY,
  kode_mk       VARCHAR(10) NOT NULL,
  huruf_kelas   CHAR(1) NOT NULL,
  periode_id    INT NOT NULL,
  kode_dosen    VARCHAR(10) NOT NULL,
  kode_ruang    VARCHAR(10),
  hari          VARCHAR(10),
  jam_mulai     TIME,
  jam_selesai   TIME,
  kapasitas     INT,
  jml_pertemuan TINYINT,
  UNIQUE (kode_mk, huruf_kelas, periode_id),
  CONSTRAINT fk_kelas_mk
    FOREIGN KEY (kode_mk) REFERENCES matakuliah(kode_mk),
  CONSTRAINT fk_kelas_periode
    FOREIGN KEY (periode_id) REFERENCES periode(periode_id),
  CONSTRAINT fk_kelas_dosen
    FOREIGN KEY (kode_dosen) REFERENCES dosen(kode_dosen),
  CONSTRAINT fk_kelas_ruang
    FOREIGN KEY (kode_ruang) REFERENCES ruang(kode_ruang)
) ENGINE=InnoDB;

-- KRS = mahasiswa mengambil kelas. status_ambil: B = baru, U = ulang
CREATE TABLE krs (
  krs_id       INT AUTO_INCREMENT PRIMARY KEY,
  nim          VARCHAR(10) NOT NULL,
  kelas_id     INT NOT NULL,
  status_ambil ENUM('B','U') NOT NULL DEFAULT 'B',
  nilai_huruf  VARCHAR(2),
  UNIQUE (nim, kelas_id),
  CONSTRAINT fk_krs_mhs
    FOREIGN KEY (nim) REFERENCES mahasiswa(nim),
  CONSTRAINT fk_krs_kelas
    FOREIGN KEY (kelas_id) REFERENCES kelas(kelas_id),
  CONSTRAINT fk_krs_nilai
    FOREIGN KEY (nilai_huruf) REFERENCES skala_nilai(nilai_huruf)
) ENGINE=InnoDB;

CREATE TABLE presensi (
  presensi_id  INT AUTO_INCREMENT PRIMARY KEY,
  krs_id       INT NOT NULL,
  pertemuan_ke TINYINT NOT NULL,
  status_hadir ENUM('hadir','izin','sakit','alpa') NOT NULL,
  UNIQUE (krs_id, pertemuan_ke),
  CONSTRAINT fk_presensi_krs
    FOREIGN KEY (krs_id) REFERENCES krs(krs_id)
) ENGINE=InnoDB;

CREATE TABLE registrasi_ulang (
  reg_id     INT AUTO_INCREMENT PRIMARY KEY,
  nim        VARCHAR(10) NOT NULL,
  periode_id INT NOT NULL,
  tgl_reg    DATE,
  status     ENUM('belum','sudah') NOT NULL DEFAULT 'belum',
  UNIQUE (nim, periode_id),
  CONSTRAINT fk_reg_mhs
    FOREIGN KEY (nim) REFERENCES mahasiswa(nim),
  CONSTRAINT fk_reg_periode
    FOREIGN KEY (periode_id) REFERENCES periode(periode_id)
) ENGINE=InnoDB;

-- =====================================================
-- 3. TABEL KEUANGAN
-- (total utang, terbayar, dan sisa TIDAK disimpan karena bisa dihitung)
-- =====================================================

CREATE TABLE tagihan (
  tagihan_id            INT AUTO_INCREMENT PRIMARY KEY,
  nim                   VARCHAR(10) NOT NULL,
  periode_id            INT NOT NULL,
  jatuh_tempo           DATE,
  jatuh_tempo_pelunasan DATE,
  UNIQUE (nim, periode_id),
  CONSTRAINT fk_tagihan_mhs
    FOREIGN KEY (nim) REFERENCES mahasiswa(nim),
  CONSTRAINT fk_tagihan_periode
    FOREIGN KEY (periode_id) REFERENCES periode(periode_id)
) ENGINE=InnoDB;

CREATE TABLE tagihan_item (
  tagihan_id INT,
  jenis_item VARCHAR(50),
  jumlah     INT NOT NULL,
  PRIMARY KEY (tagihan_id, jenis_item),
  CONSTRAINT fk_item_tagihan
    FOREIGN KEY (tagihan_id) REFERENCES tagihan(tagihan_id)
) ENGINE=InnoDB;

CREATE TABLE pembayaran (
  bayar_id   INT AUTO_INCREMENT PRIMARY KEY,
  tagihan_id INT NOT NULL,
  tgl_bayar  DATE NOT NULL,
  jumlah     INT NOT NULL,
  CONSTRAINT fk_bayar_tagihan
    FOREIGN KEY (tagihan_id) REFERENCES tagihan(tagihan_id)
) ENGINE=InnoDB;

-- =====================================================
-- 4. TABEL KKM (Kredit Keaktifan Mahasiswa)
-- =====================================================

CREATE TABLE rumpun_kkm (
  rumpun_id    CHAR(2) PRIMARY KEY,
  nama_rumpun  VARCHAR(100) NOT NULL,
  poin_minimal INT NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE poin_kkm (
  poin_id   INT AUTO_INCREMENT PRIMARY KEY,
  nim       VARCHAR(10) NOT NULL,
  rumpun_id CHAR(2) NOT NULL,
  kegiatan  VARCHAR(150) NOT NULL,
  poin      INT NOT NULL,
  CONSTRAINT fk_poin_mhs
    FOREIGN KEY (nim) REFERENCES mahasiswa(nim),
  CONSTRAINT fk_poin_rumpun
    FOREIGN KEY (rumpun_id) REFERENCES rumpun_kkm(rumpun_id)
) ENGINE=InnoDB;

-- =====================================================
-- 4b. TABEL BARU UNTUK SIAKAD (Tugas Rancang PBO)
-- =====================================================

-- Akun login. Password TIDAK disimpan sebagai teks biasa.
-- Format password_hash: pbkdf2$<iterasi>$<salt base64>$<hash base64>
-- role admin   : nim dan kode_dosen kosong
-- role dosen   : kode_dosen terisi
-- role mahasiswa: nim terisi
CREATE TABLE users (
  user_id       INT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role          ENUM('admin','dosen','mahasiswa') NOT NULL,
  nim           VARCHAR(10) NULL UNIQUE,
  kode_dosen    VARCHAR(10) NULL UNIQUE,
  CONSTRAINT fk_users_mhs
    FOREIGN KEY (nim) REFERENCES mahasiswa(nim),
  CONSTRAINT fk_users_dosen
    FOREIGN KEY (kode_dosen) REFERENCES dosen(kode_dosen)
) ENGINE=InnoDB;

-- Tugas dibuat per kelas. Pesertanya adalah mahasiswa di tabel krs untuk kelas itu.
CREATE TABLE tugas (
  tugas_id    INT AUTO_INCREMENT PRIMARY KEY,
  kelas_id    INT NOT NULL,
  judul       VARCHAR(150) NOT NULL,
  deskripsi   TEXT,
  tgl_dibuat  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  batas_kumpul DATETIME NOT NULL,
  CONSTRAINT fk_tugas_kelas
    FOREIGN KEY (kelas_id) REFERENCES kelas(kelas_id)
) ENGINE=InnoDB;

-- Pengumpulan tugas oleh peserta kelas (peserta = baris krs)
CREATE TABLE pengumpulan_tugas (
  pengumpulan_id INT AUTO_INCREMENT PRIMARY KEY,
  tugas_id       INT NOT NULL,
  krs_id         INT NOT NULL,
  tgl_kumpul     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  jawaban        TEXT,
  nilai_tugas    DECIMAL(5,2) NULL,
  UNIQUE (tugas_id, krs_id),
  CONSTRAINT fk_kumpul_tugas
    FOREIGN KEY (tugas_id) REFERENCES tugas(tugas_id),
  CONSTRAINT fk_kumpul_krs
    FOREIGN KEY (krs_id) REFERENCES krs(krs_id)
) ENGINE=InnoDB;

-- =====================================================
-- 5. DATA REFERENSI (dari screenshot SIAsat)
-- Bobot B, D, E adalah ASUMSI. Cek buku panduan akademik.
-- =====================================================

INSERT INTO skala_nilai VALUES
('A',4.00),('AB',3.50),('B',3.00),('BC',2.50),('C',2.00),('D',1.00),('E',0.00);

INSERT INTO rumpun_kkm VALUES
('01','Orientasi Mahasiswa Baru',150),
('02','Keterampilan Profesional',300),
('03','Keterampilan Bersifat Kemanusiaan',250),
('04','Keterampilan Penunjang',0),
('05','Pengembangan Karir',0);

-- =====================================================
-- 6. DATA DUMMY (semua fiktif)
-- =====================================================

INSERT INTO fakultas (nama) VALUES ('Fakultas Teknologi Informasi');
INSERT INTO prodi (fakultas_id, nama_prodi) VALUES (1, 'Teknik Informatika');

INSERT INTO dosen VALUES
('D001','Dosen Satu','dosen'),
('D002','Dosen Dua','dosen'),
('D003','Dosen Tiga','dosen'),
('A001','Asisten Satu','asisten');

INSERT INTO mahasiswa
  (nim, nama, tempat_lahir, tgl_lahir, nik, no_kk, no_hp, email,
   no_rekening, bank, prodi_id, kode_dosen_wali) VALUES
('672099001','Siti Dummy','Semarang','2006-01-15','3300000000000001','3300000000000011',
 '081200000001','672099001@student.contoh.ac.id',NULL,NULL,1,'D003'),
('672099002','Budi Dummy','Salatiga','2006-03-20','3300000000000002','3300000000000012',
 '081200000002','672099002@student.contoh.ac.id',NULL,NULL,1,'D003');

INSERT INTO matakuliah VALUES
('TC511','Matematika Diskrit',3),
('TC513','Dasar-Dasar Pemrograman',3),
('TC612','Pemrograman Web',3),
('TC613','Pemrograman Berorientasi Objek',3),
('TC631','Sistem Operasi',3);

INSERT INTO prasyarat VALUES
('TC613','TC513'),
('TC612','TC513');

INSERT INTO periode (tahun_ajaran, semester, reg_mulai, reg_selesai, aktif) VALUES
('2025-2026',1,'2025-08-20 13:00:00','2025-08-22 23:59:00',0),
('2025-2026',2,'2026-01-20 13:00:00','2026-01-22 23:59:00',0),
('2026-2027',1,'2026-08-21 13:00:00','2026-08-22 23:59:00',1);

INSERT INTO ruang VALUES
('FTI455',40),('FTI465',40),('FTI467',40),('FTI306',60);

-- Kelas semester lalu (punya nilai) dan semester berjalan
INSERT INTO kelas
  (kode_mk, huruf_kelas, periode_id, kode_dosen, kode_ruang, hari,
   jam_mulai, jam_selesai, kapasitas, jml_pertemuan) VALUES
('TC513','A',1,'D001','FTI455','Rabu','08:00:00','11:00:00',40,16),   -- kelas_id 1
('TC511','B',1,'D002','FTI465','Kamis','09:00:00','12:00:00',40,16),  -- kelas_id 2
('TC613','B',3,'D001','FTI455','Senin','10:00:00','12:00:00',40,16),  -- kelas_id 3
('TC612','G',3,'D002','FTI467','Selasa','09:00:00','12:00:00',40,16), -- kelas_id 4
('TC631','C',3,'D002','FTI306','Kamis','13:00:00','15:00:00',60,16);  -- kelas_id 5

INSERT INTO krs (nim, kelas_id, status_ambil, nilai_huruf) VALUES
('672099001',1,'B','A'),
('672099001',2,'B','AB'),
('672099001',3,'B',NULL),
('672099001',4,'B',NULL),
('672099001',5,'B',NULL),
('672099002',1,'B','B'),
('672099002',3,'B',NULL);

INSERT INTO presensi (krs_id, pertemuan_ke, status_hadir) VALUES
(3,1,'hadir'),(3,2,'hadir'),(3,3,'izin'),
(4,1,'hadir'),(4,2,'sakit'),(4,3,'hadir');

INSERT INTO registrasi_ulang (nim, periode_id, tgl_reg, status) VALUES
('672099001',3,'2026-08-10','sudah'),
('672099002',3,NULL,'belum');

INSERT INTO tagihan (nim, periode_id, jatuh_tempo, jatuh_tempo_pelunasan) VALUES
('672099001',3,'2026-08-07','2026-10-23');

INSERT INTO tagihan_item VALUES
(1,'Uang Kuliah',5700000),
(1,'Denda',0),
(1,'SPP / BPP',1750000),
(1,'Layanan Kemahasiswaan',417000);

INSERT INTO pembayaran (tagihan_id, tgl_bayar, jumlah) VALUES
(1,'2026-08-05',7867000);

INSERT INTO poin_kkm (nim, rumpun_id, kegiatan, poin) VALUES
('672099001','01','Orientasi Mahasiswa Baru',150),
('672099001','02','Seminar Teknologi',20);

-- Akun contoh (password dummy):
--   admin / admin123   |   dosen1 / dosen123 (D001)   |   mhs672099001 / mhs123 (Siti Dummy)
INSERT INTO users (username, password_hash, role, nim, kode_dosen) VALUES
('admin','pbkdf2$65536$obLD1OX2BxgpOktcbX6PkA==$p0QPOXyFGrqx5fU5wP3WTRLBO2dc5xRc3pSuuLL4tXQ=','admin',NULL,NULL),
('dosen1','pbkdf2$65536$Dx4tPEtaaXiHlqW0w9Lh8A==$o9J6IZo7jLk+P7v6BZRbOy9YiNA8jfVaXLf4EVaFOrE=','dosen',NULL,'D001'),
('mhs672099001','pbkdf2$65536$ESIzRFVmd4iZqrvM3e7/AA==$azYnuP0Vf6Nsh0NbXz6FF2U7FrFCh/Jl6lZcDOK1GNc=','mahasiswa','672099001',NULL);

-- Tugas contoh untuk kelas 3 (TC613 B) dan kelas 4 (TC612 G)
INSERT INTO tugas (kelas_id, judul, deskripsi, batas_kumpul) VALUES
(3,'Tugas 1: JDBC dan CRUD','Buat CRUD sederhana dengan JDBC dan DAO.','2026-12-10 23:59:00'),
(3,'Tugas 2: Encapsulation','Latihan class, constructor, getter dan setter.','2026-12-12 23:59:00'),
(4,'Tugas 1: Form Login','Buat halaman login sederhana.','2026-12-11 23:59:00');

INSERT INTO pengumpulan_tugas (tugas_id, krs_id, tgl_kumpul, jawaban, nilai_tugas) VALUES
(1,3,'2026-12-08 20:15:00','Sudah dikumpulkan lewat link repositori (dummy).',85.00);

-- =====================================================
-- 7. QUERY UNTUK MENGETES (jalankan satu per satu di tab SQL)
-- =====================================================

-- Kartu Studi semester berjalan (ada JOIN ke 5 tabel)
-- SELECT m.nim, mk.kode_mk, mk.nama_mk, mk.sks, k.huruf_kelas, d.nama AS dosen,
--        k.kode_ruang, k.hari, k.jam_mulai, k.jam_selesai
-- FROM krs
-- JOIN mahasiswa m   ON krs.nim = m.nim
-- JOIN kelas k       ON krs.kelas_id = k.kelas_id
-- JOIN matakuliah mk ON k.kode_mk = mk.kode_mk
-- JOIN dosen d       ON k.kode_dosen = d.kode_dosen
-- WHERE m.nim = '672099001' AND k.periode_id = 3;

-- IPK dihitung (bukan disimpan): sum(sks x bobot) / sum(sks)
-- SELECT krs.nim, ROUND(SUM(mk.sks * sn.bobot) / SUM(mk.sks), 2) AS ipk
-- FROM krs
-- JOIN kelas k        ON krs.kelas_id = k.kelas_id
-- JOIN matakuliah mk  ON k.kode_mk = mk.kode_mk
-- JOIN skala_nilai sn ON krs.nilai_huruf = sn.nilai_huruf
-- GROUP BY krs.nim;

-- Sisa tagihan dihitung: total item - total pembayaran
-- SELECT t.tagihan_id,
--        (SELECT SUM(jumlah) FROM tagihan_item WHERE tagihan_id = t.tagihan_id)
--      - IFNULL((SELECT SUM(jumlah) FROM pembayaran WHERE tagihan_id = t.tagihan_id),0)
--        AS sisa
-- FROM tagihan t;

-- Peserta dan sisa kuota sebuah kelas (dasar untuk commit/rollback saat KST)
-- SELECT k.kelas_id, k.kapasitas, COUNT(krs.krs_id) AS terisi,
--        k.kapasitas - COUNT(krs.krs_id) AS sisa
-- FROM kelas k LEFT JOIN krs ON krs.kelas_id = k.kelas_id
-- GROUP BY k.kelas_id, k.kapasitas;

-- Login: ambil akun berdasarkan username, lalu cocokkan hash di Java
-- SELECT user_id, username, password_hash, role, nim, kode_dosen
-- FROM users WHERE username = 'admin';
