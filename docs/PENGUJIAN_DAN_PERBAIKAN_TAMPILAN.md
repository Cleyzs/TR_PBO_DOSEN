# Pengujian Menyeluruh & Perbaikan Tampilan

Tanggal: 10 Desember 2026
Cabang: `develop` (commit `51ca9af` + perubahan belum di-commit)
Tujuan: memastikan seluruh view konsisten secara visual dan semua alur fitur
benar-benar tersambung antar-role sebelum responsi/demo.

---

## 1. Tema tampilan global (tanpa dependency baru)

Tema dibuat dengan Swing murni, tanpa menambah library dan tanpa menyentuh
`pom.xml`.

| File | Peran |
|------|-------|
| `src/main/java/siakad/util/UiTheme.java` | **Baru.** Palet warna, walker `applyTheme`, `installDefaults`, gaya tabel/tombol/combo/label/tab, `statusChip`, `sectionTitle`, `zebraTables`, `wrapLabel` |
| `siakad/app/Main.java` | `UiTheme.installDefaults()` sebelum koneksi DB |
| `siakad/view/LoginFrame.java` | Tema halaman login |
| `siakad/view/MainFrame.java` | Sidebar gelap (`HEADER_BG`), `applyTheme` saat panel dibuka |
| 16 panel view | `addNotify()` → `UiTheme.applyTheme(this)` |

Palet: `BG` (latar), `SURFACE` (kartu), `PRIMARY` (aksi utama), `DANGER`
(aksi berbahaya), `HEADER_BG` (sidebar), `ZEBRA` (baris tabel), `BORDER`,
`CHIP_OK_*` / `CHIP_ERR_*` (chip status).

Aturan pewarnaan tombol otomatis berdasarkan teks: *hapus/logout/batalkan* →
merah; *tambah/ubah/simpan/login/ambil/proses/cari/nilai/reset* → biru utama;
sisanya → netral.

---

## 2. Bug fungsional yang ditemukan saat pengujian & diperbaiki

### 2.1 Data tidak ter-update sampai aplikasi di-restart  ⚠️ **paling penting**

**Gejala:** menambah fakultas, lalu membuka menu Prodi — fakultas baru tidak
muncul di combo. Baru terlihat setelah aplikasi ditutup dan dijalankan ulang.

**Penyebab:** `MainFrame.tampilkan()` menyimpan panel yang sudah pernah dibuka
(`Set<String> opened`). Panel hanya dibuat sekali seumur aplikasi, sehingga
combo yang diisi di constructor tidak pernah di-refresh.

**Perbaikan:** cache dihapus. Setiap kali menu diklik, panel lama dibuang dan
panel baru dibuat (`MainFrame.tampilkan`), sehingga semua data selalu segar
dari database.

**Bukti:** `UjiSegar` — buka Prodi (5 item) → tambah fakultas → buka Prodi lagi
(6 item, memuat fakultas baru). **LULUS.**

### 2.2 Tabel detail Tugas kosong saat panel dibuka

**Gejala:** tab "Pengumpulan" dan "Belum Mengumpulkan" kosong sampai pengguna
mengklik baris tabel tugas secara manual.

**Penyebab:** `TugasViewModel.loadByKelas` memancarkan event `items` lebih dulu,
baru setelah itu mereset `pengumpulan`. Panel memilih tugas pertama saat event
`items` tiba dan langsung memuat pengumpulannya — lalu hasil itu **terhapus**
oleh reset yang datang belakangan.

**Perbaikan:** reset `selectedTugasId` / `pengumpulan` / `belumKumpul`
dipindah **sebelum** event `items` dipancarkan.

### 2.3 Tombol "Tambah" tanpa sengaja menyimpan duplikat tugas

**Gejala:** membuka menu Tugas lalu langsung menekan "Tambah" membuat tugas
baru berjudul sama dengan tugas pertama (duplikat).

**Penyebab:** panel memilih baris pertama otomatis untuk mengisi tabel detail,
dan listener seleksi ikut menyalin isi baris itu ke form.

**Perbaikan:** flag `pilihOtomatis` — saat pemilihan terjadi karena panel baru
dibuka, form **tidak** diisi. Form hanya terisi kalau pengguna sendiri yang
mengklik baris.

### 2.4 Layout tombol Jadwal bertumpuk

**Gejala:** tombol Tambah/Ubah/Hapus/Bersihkan di `JadwalPanel` berukuran
0×0 (tidak tampil) karena disusun vertikal di dalam grup horizontal.

**Perbaikan:** keempat tombol dibungkus `ParallelGroup(Alignment.BASELINE)`
pada `.form` dan `.java`, sehingga tampil sebaris seperti panel lain.

### 2.5 Dosen bisa menyimpan tugas ke kelas tanpa peserta

**Gejala:** tugas yang dibuat tidak muncul di portal mahasiswa mana pun, tanpa
penjelasan apa pun ke dosen.

**Penyebab (bukan bug kode):** daftar tugas mahasiswa memakai `JOIN krs`, jadi
mahasiswa hanya melihat tugas dari kelas yang benar-benar ia ambil. Tugas pada
kelas tanpa peserta memang tidak punya penonton.

**Perbaikan (UX):** header panel Tugas kini menampilkan
`Mode Dosen: D001 | Peserta: 2`. Bila kelas kosong → `(kelas kosong)` dengan
tooltip penjelasan. Menekan "Tambah" pada kelas kosong memunculkan konfirmasi
sebelum menyimpan.

### 2.6 Tabel kolom terpotong (elipsis)

**Perbaikan:** `UiTheme.autoWidth` mengukur lebar teks header dan isi; bila
total lebar melebihi area tampil, tabel memakai `AUTO_RESIZE_OFF` sehingga
muncul scroll horizontal alih-alih memotong teks. Tabel dengan renderer
khusus (KST) ditandai `siakad.ui.keepRenderer` agar renderer-nya tidak
ditimpa.

### 2.7 Keterbacaan & pemotongan label

| Masalah | Perbaikan |
|---------|-----------|
| Huruf terakhir label terpotong ("Nama" → "Nam") | `beriRuangLabel` memberi padding kanan 6 px |
| Kalimat petunjuk di menu Akun terpotong | `UiTheme.wrapLabel(lblPetunjuk, 560)` |
| Combo non-aktif tampak pudar tak terbaca | `ComboBox.disabledBackground/Foreground` di `installDefaults` + renderer kustom |
| "Reset Password" diwarnai merah (semestinya netral) | Kata kunci `reset` dipindah dari daftar bahaya ke daftar utama |
| Panel Rekap Studi kosong saat dibuka | Memilih mahasiswa pertama otomatis lalu menghitung |
| Portal Dosen: tabel peserta kosong | Baris pertama tabel kelas dipilih otomatis |
| Tabel Tugas: detail kosong | Tugas pertama dipilih otomatis (lihat 2.2) |

---

## 3. Hasil pengujian

Semua uji dijalankan terhadap database `siasat_db` yang sebenarnya.

| No | Rangkaian uji | Cakupan | Hasil |
|----|---------------|---------|-------|
| 1 | `SmokeAll` | Instansiasi 18 panel untuk 3 role | **18 lulus, 0 gagal** |
| 2 | `UjiC` | Fungsional modul C (KST + Tugas) | **25 lulus, 0 gagal** |
| 3 | `UjiSemua` | Seluruh ViewModel: fitur + error handling | **75 lulus, 0 gagal** |
| 4 | `UjiDemoFlow` | Alur lintas-role lengkap | **semua lulus** |
| 5 | `UjiNavigasi` | Klik semua menu tiap role | **semua menu lulus, 0 exception** |
| 6 | `UjiSegar` | Kesegaran data antar-menu | **semua data segar** |
| 7 | `UjiKlikGUI` | Klik tombol sungguhan (bukan ViewModel) | **semua interaksi lulus** |
| 8 | `UjiIsiTabel` | 29 tabel: ada isinya saat dibuka | **28 berisi, 1 kosong wajar** |

### Alur demo yang diuji (`UjiDemoFlow`)

```
Dosen login (D001)
  → pilih kelas TC613-B (2 peserta)
  → simpan tugas "Demo Tugas"                       OK
  → daftar tugas bertambah                          OK
Mahasiswa login (672099001)
  → tugas dari dosen terlihat di portal             OK
  → kumpulkan jawaban                               OK
  → kumpulkan ulang (revisi)                        OK
Dosen login
  → melihat pengumpulan mahasiswa (tepat waktu)     OK
  → beri nilai tugas 85                             OK
  → set nilai akhir "A" di Penilaian                OK
Admin login
  → Rekap Studi menampilkan nilai A                 OK
Error handling
  → kumpul tugas bukan miliknya → pesan ramah       OK
  → simpan tugas judul kosong → ditolak             OK
  → format batas salah → ditolak                    OK
```

### Satu tabel yang kosong (wajar)

`Tugas → Pengumpulan` untuk tugas "Tugas 1: Form Login" memang kosong karena
belum ada mahasiswa yang mengumpulkan tugas tersebut. Ini data asli, bukan bug.

---

## 4. Kondisi database setelah pengujian

Seluruh data uji dibersihkan. Isi `siasat_db` saat ini:

| Tabel | Isi |
|-------|-----|
| `fakultas` | 5 baris (FTI, Kimia, Teologi, Perikanan, Ekonomi Bisnis) |
| `periode` | 3 baris (2025-2026/1, 2025-2026/2, 2026-2027/1 — aktif) |
| `kelas` | 5 baris (TC513-A, TC511-B, TC613-B, TC612-G, TC631-C) |
| `tugas` | 3 baris (2 di TC613-B, 1 di TC612-G) |
| `krs` | 7 baris (Siti 5 kelas, Budi 2 kelas) |
| `pengumpulan_tugas` | 1 baris (data seed) |

Tidak ada sisa kelas uji (`huruf_kelas Z/Q`), tugas uji, maupun mahasiswa uji.

---

## 5. Catatan untuk responsi

Poin yang perlu bisa dijelaskan saat demo:

1. **Alur MVC** — View hanya menampilkan & meneruskan aksi; seluruh aturan ada
   di ViewModel; SQL hanya ada di DAO; `PreparedStatement` dipakai di semua
   query agar aman dari SQL injection.
2. **Kenapa panel dibuat ulang tiap menu dibuka** — supaya data selalu
   konsisten dengan database tanpa perlu restart (bug 2.1).
3. **Kenapa tugas mahasiswa difilter `JOIN krs`** — mahasiswa hanya boleh
   melihat tugas kelas yang ia ambil; inilah sebab tugas pada kelas kosong
   tidak muncul.
4. **Tema tanpa library** — semua gaya dibuat lewat `UIManager` dan
   `UiTheme`, jadi tidak menambah dependency ke `pom.xml`.
5. **Bukti pengujian** — 8 rangkaian uji, total >140 asersi, semuanya lulus.
