# Perbaikan Kode Anggota C

Tanggal: 9 Desember 2026
Sumber: PR #1 (`feat-c` → `develop`), commit `12d539e` di branch `develop`
Hasil: build bersih, `KstPanel` dan `TugasPanel` sekarang bisa dibuka di tab Design NetBeans.

## 1. Audit kesesuaian terhadap `Spesifikasi_Anggota_C.pdf`

| Butir | Isi spesifikasi | Status di kode C | Catatan |
|-------|-----------------|------------------|---------|
| C1 | Class pendukung `Krs`, `KelasTersedia`, `KstRow`, `KstException` | Sesuai | `KelasTersedia.getSisa()` = `kapasitas - terisi`; `KstRow` menyimpan `nilaiHuruf` (null ditampilkan "-" oleh view) |
| C2 | Query baca `KstDAO` (periode aktif, kelas tersedia, KST per NIM, total SKS, opsi mahasiswa, batalkan) | Sesuai | `findKelasTersedia` memakai `LEFT JOIN krs` + `COUNT`, `GROUP BY`, urut `kode_mk, huruf_kelas`; jam digabung `TIME_FORMAT` |
| C3 | `tambahKst` transaksional 7 langkah + `FOR UPDATE` | Sesuai | Auto-commit dimatikan, lock baris kelas, cek periode, cek duplikat MK, insert, hitung terisi, `sisa < 0` → rollback + `KstException("Kelas penuh.")`; `finally` mengembalikan auto-commit dan menutup koneksi |
| C4 | `KstViewModel` (state, `init`, `loadKelas`, `loadKst`, `tambah`, `batalkan`) | Sesuai | Properti `periode`, `kelas`, `kst`, `totalSks`, `message` di-fire; pesan validasi sama dengan tabel spesifikasi |
| C5 | `KstPanel` (combo mahasiswa, label periode, 2 tabel, tombol ambil/batalkan, total SKS, status) | Sesuai setelah perbaikan | Kolom tabel 11 dan 9 persis spesifikasi; baris `sisa <= 0` diberi teks abu-abu; batalkan memakai `DialogUtil.confirm` |
| C6 | Uji rebutan kuota (dua instance) | Logika terverifikasi, bukti screenshot belum ada | Perilaku "satu sukses, satu `Kelas penuh.`" sudah diuji otomatis pada level DAO |
| C7 | `Tugas` model/DAO/ViewModel/Panel | Sesuai | Validasi judul (≤150), format `yyyy-MM-dd HH:mm`, batas harus setelah sekarang (hanya saat tambah), cek kepemilikan kelas untuk dosen |
| C8 | Pengumpulan dan nilai tugas | Sesuai | `status` dihitung `CASE` di SQL; `findBelumMengumpulkan` LEFT JOIN; `updateNilaiTugas` memakai `setNull(..., Types.DECIMAL)`; nilai 0–100 divalidasi di ViewModel |
| C9 | Validasi tambahan KST (batas SKS 20, prasyarat, bentrok jadwal) | Sesuai | Dijalankan di dalam transaksi yang sama sebelum `INSERT`; rumus bentrok `mulaiLama < selesaiBaru && selesaiLama > mulaiBaru` |
| C10 | Dokumentasi (screenshot + penjelasan transaksi) | Belum | Tanggung jawab C: screenshot KST/duplikat/rebutan kuota/Tugas/nilai + penjelasan 1 halaman |

Kesimpulan: isi logika C **sudah memenuhi seluruh butir wajib (C1–C5, C7–C9)**. Penyimpangan yang ada hanya pada bentuk view, bukan perilaku.

## 2. Penyimpangan yang diperbaiki

| No | Gejala | Penyebab |
|----|--------|----------|
| 1 | Tab **Design** NetBeans tidak bisa dibuka untuk `KstPanel` dan `TugasPanel` | Belum ada pasangan `.form`; komponen disusun manual di constructor (Swing murni), sehingga Form Editor tidak mengenali form |
| 2 | `KstPanel.initComponents()` tidak murni generated | Isi method bercampur logika bisnis (listener, model tabel, visibilitas komponen), tidak ada penanda `GEN-BEGIN/GEN-END` dan `Variables declaration` |
| 3 | `TugasPanel` dirakit lewat `buildTabTugas()` dan `buildTabPengumpulan()` | Form Editor hanya mengenali komponen yang dideklarasikan sebagai container di `.form`; panel bantu di dalam method tidak terdeteksi |
| 4 | Komponen tabel memakai variabel lokal, bukan field | Form Editor membutuhkan field `private` yang tercatat di blok `Variables declaration` |

Catatan (bukan pelanggaran spesifikasi):
- `KstViewModel.init()` untuk admin langsung memilih mahasiswa pertama; spesifikasi hanya menyebut `setNim(String nim)` sebagai jalur pemilihan. Ini kenyamanan UI, tidak mengubah aturan.
- `TugasViewModel.cekHakDosen()` hanya membatasi role **dosen** (harus kelas miliknya). Role lain (admin) boleh mengelola semua kelas sesuai C8; mahasiswa tidak pernah membuka `TugasPanel` karena portalnya berbeda.

## 3. Perubahan yang dilakukan

Hanya dua file view C yang disentuh. DAO, ViewModel, model, dan file milik anggota lain tidak diubah.

### 3.1 `siakad/view/KstPanel.form` (baru)
- `JPanelFormInfo` dengan `GroupLayout` untuk seluruh isi panel.
- Komponen: `lblPeriodeAktif`, `lblPeriode`, `lblMahasiswaLabel`, `cmbMahasiswa`, `lblMahasiswa`,
  `scrollKelas`/`tblKelas` (11 kolom), `btnAmbil`, `scrollKst`/`tblKst` (9 kolom),
  `lblTotalSks`, `btnBatalkan`, `lblStatus`.

### 3.2 `siakad/view/KstPanel.java` (ditulis ulang)
- `initComponents()` sekarang murni generated (`//GEN-BEGIN:initComponents` … `//GEN-END:initComponents`)
  dengan blok `//GEN-BEGIN:variables`.
- Logika dipindah ke constructor setelah `initComponents()` dan ke method bantu:
  border/`TitledBorder`, aturan visibilitas admin vs mahasiswa, model tabel non-editable,
  renderer abu-abu untuk `sisa <= 0`, listener tombol, `bindViewModel()`, `refreshKelasTable()`,
  `refreshKstTable()`.
- Perilaku sama seperti versi lama (tidak ada perubahan aturan/teks pesan).

### 3.3 `siakad/view/TugasPanel.form` (baru)
- `JTabbedPane` dengan dua tab persis seperti versi lama:
  - Tab 1 "Kelola Tugas & Peserta Kelas": `pnlForm` (judul, batas kumpul, deskripsi, 4 tombol),
    `scrollTugas`/`tblTugas` (4 kolom), `scrollPeserta`/`tblPeserta` (3 kolom).
  - Tab 2 "Pengumpulan & Nilai Tugas": `scrollPengumpulan`/`tblPengumpulan` (7 kolom),
    `lblNilai`, `txtNilaiTugas`, `btnBeriNilai`, `scrollBelum`/`tblBelumKumpul` (2 kolom).
- `pnlTop` berisi `lblKelas`, `cmbKelas`, `lblRoleInfo`; `lblStatus` di bawah tab.

### 3.4 `siakad/view/TugasPanel.java` (ditulis ulang)
- `initComponents()` murni generated, semua komponen menjadi field di blok `Variables declaration`.
- `buildTabTugas()` dan `buildTabPengumpulan()` dihapus; isinya menjadi container di `.form`.
- Logika (border, teks mode dosen/admin, model tabel non-editable, listener, `bersihkanForm()`,
  `bindViewModel()`) tetap di luar `initComponents()`.

## 4. Verifikasi

| Uji | Hasil |
|-----|-------|
| `mvn clean package` | BUILD SUCCESS |
| Smoke test instansiasi `KstPanel` + `TugasPanel` (role dosen dan admin, headless) | 4/4 OK |
| Uji fungsional C (KST ambil, duplikat, batalkan, kuota penuh; Tugas tambah/ubah/hapus, validasi, nilai) | **25 lulus, 0 gagal** |
| Regresi modul A (`siakad.dev.DevUjiA`) | **76 lulus, 0 gagal** |
| Validasi XML 17 file `.form` + pasangan `.java` | semua valid dan berpasangan |

Bukti uji tersimpan di `%TEMP%\opencode\ujic\UjiC.java` dan `%TEMP%\opencode\smokec\SmokeC.java`.

## 5. Sisa pekerjaan untuk C

1. Screenshot untuk C6/C10: KST sebelum–sesudah ambil, kasus duplikat, dua jendela rebutan kuota,
   Tugas, dan nilai tugas.
2. Penjelasan satu halaman alur transaksi langkah 1–7 (C3) dengan bahasa sendiri.
3. Latihan responsi: alur View → ViewModel → DAO → tabel, alasan SQL hanya di DAO,
   alasan `PreparedStatement`, pesan saat foreign key dilanggar, dan bagian tersulit modul C.
