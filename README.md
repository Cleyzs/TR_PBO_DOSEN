# SIAKAD

Aplikasi desktop Sistem Informasi Akademik (SIAKAD) untuk Tugas Rancang Pemrograman
Berorientasi Objek 2026, FTI UKSW.

- Java Swing + JDBC, proyek Maven
- Pola MVVM + DAO
- Database: MySQL/MariaDB, `siasat_db` (21 tabel)

## Prasyarat

| Kebutuhan | Versi yang dipakai |
|---|---|
| JDK | 26 (Temurin) |
| Maven | bawaan NetBeans 31 |
| MySQL / MariaDB | MySQL 8.4 (Laragon) atau MariaDB XAMPP |

**Penting:** JDK yang dipakai harus sama di ketiga laptop, yaitu **JDK 26**.
Kalau `java -version` di PATH menunjukkan versi lain, arahkan Maven ke JDK 26 secara eksplisit
(lihat bagian Menjalankan).

## 1. Impor database

1. Nyalakan MySQL/MariaDB (XAMPP: Apache + MySQL; Laragon: Start All).
2. Buka `localhost/phpmyadmin`.
3. Tab **Import** (jangan masuk ke database tertentu dulu) → pilih `sql/siasat_db_v2.sql` → **Import**.
4. Pastikan database `siasat_db` berisi **21 tabel** dan tabel `users` berisi 3 akun.

> Impor ulang akan menjalankan `DROP TABLE IF EXISTS`, jadi data yang pernah dimasukkan lewat
> aplikasi ikut terhapus. Ini memang cara reset data.

## 2. Konfigurasi koneksi

Alamat database ada di satu tempat: `src/main/java/siakad/db/DatabaseConnection.java`.

```java
public static final String URL = "jdbc:mariadb://localhost:3306/siasat_db";
public static final String USER = "root";
public static final String PASSWORD = "";
```

Kalau MySQL di laptopmu memakai port atau password lain, ubah **di mesin masing-masing**.
Jangan meng-commit kredensial pribadi.

## 3. Build dan jalankan

### Lewat NetBeans
1. **File → Open Project** → pilih folder proyek ini (yang berisi `pom.xml`).
2. Tunggu Maven selesai mengunduh dependency.
3. Klik **Run** (F6). Main class: `siakad.app.Main`.

### Lewat terminal (PowerShell)

```powershell
$env:JAVA_HOME = 'C:\Program Files\Apache NetBeans\jdk'   # sesuaikan kalau JDK 26 di lokasi lain
$mvn = 'C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd'

& $mvn clean package      # build
& $mvn exec:java          # jalankan
```

## Akun contoh

| Username | Password | Role | Terhubung ke |
|---|---|---|---|
| `admin` | `admin123` | admin | – |
| `dosen1` | `dosen123` | dosen | D001 (Dosen Satu) |
| `mhs672099001` | `mhs123` | mahasiswa | 672099001 (Siti Dummy) |

Password disimpan sebagai hash `pbkdf2$65536$<salt>$<hash>`, bukan teks biasa.

> **Status A1:** halaman login masih kerangka. Pilih role lalu tekan Login untuk masuk.
> Pemeriksaan password sebenarnya dikerjakan pada langkah A2.

## Struktur proyek

```
pom.xml
sql/siasat_db_v2.sql
docs/            PROMPT_A.md, PENJELASAN_KODE_A.md, TANYA_JAWAB_RESPONSI_A.md, PDF
src/main/java/siakad/
  app/        Main
  db/         DatabaseConnection
  util/       Session, ComboItem, Validator, DialogUtil, BaseViewModel, PasswordUtil
  model/      <Entitas>
  dao/        <Entitas>DAO
  viewmodel/  <Entitas>ViewModel
  view/       MainFrame, LoginFrame, <Entitas>Panel
  dev/        launcher untuk uji tanpa GUI
```

## Pembagian kerja

| Anggota | Modul |
|---|---|
| A | Kerangka, login, akun, Fakultas, Prodi, Periode, Ruang, Portal Mahasiswa, dokumentasi |
| B | Mahasiswa, Dosen, Mata Kuliah, Jadwal Kuliah, Penilaian, Rekap Studi, Portal Dosen |
| C | KST, Tugas, Pengumpulan |

Aturan: **satu file satu pemilik**. Jangan mengedit file milik anggota lain; minta lewat grup.
