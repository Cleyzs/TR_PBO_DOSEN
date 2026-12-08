# Perbaikan Kode Anggota B

Tanggal: 8 Desember 2026
Sumber: commit `7c05b54` ("Done ga banggg") di branch `develop`
Hasil: build bersih, semua panel B bisa dibuka di tab Design NetBeans.

## 1. Error yang ditemukan

| No | Gejala saat `mvn clean package` | Penyebab |
|----|----------------------------------|----------|
| 1 | `class MahasiswaPanel is public, should be declared in a file named MahasiswaPanel.java` | Isi `MataKuliahPanel.java` identik dengan `MahasiswaPanel.java` (file hasil salin-tempel), sehingga class `MataKuliahPanel` tidak ada |
| 2 | `method findAll() is already defined in class siakad.dao.DosenDAO` | `DosenDAO` punya `findAll()` asli dan satu stub `findAll()` tambahan |
| 3 | `cannot find symbol: class BaseViewModel` (7 file) | `DosenViewModel`, `KelasViewModel`, `MahasiswaViewModel`, `MataKuliahViewModel`, `NilaiViewModel`, `PortalDosenViewModel`, `RekapStudiViewModel` tidak mengimpor `siakad.util.BaseViewModel` |
| 4 | `setMessage(...) cannot override ... attempting to assign weaker access privileges` | `DosenViewModel` punya stub `private setMessage`/`firePropertyChange` yang menimpa method `protected` milik `BaseViewModel` |
| 5 | Tab Design tidak tersedia untuk 7 panel B | Belum ada pasangan `.form`; komponen disusun manual di constructor (Swing murni) |

## 2. Perbaikan yang dilakukan

### 2.1 Lapisan DAO
- `siakad/dao/DosenDAO.java`: menghapus stub `findAll()` yang melempar
  `UnsupportedOperationException`; method `findAll()` asli tetap dipakai.

### 2.2 Lapisan ViewModel
- Menambahkan `import siakad.util.BaseViewModel;` pada tujuh ViewModel B.
- `siakad/viewmodel/DosenViewModel.java`: menghapus stub `private firePropertyChange(...)`
  dan `private setMessage(...)`; sekarang memakai method `protected` dari `BaseViewModel`.
- Tidak ada perubahan logika validasi/DAO; seluruh method publik tetap sama.

### 2.3 Lapisan View (konversi ke NetBeans Form Editor)
Tujuh panel ditulis ulang mengikuti pola panel A: class turunan
`javax.swing.JPanel`, constructor memanggil `initComponents()`, lalu kode
penghubung ke ViewModel diletakkan setelahnya. Setiap panel sekarang punya
pasangan `.java` + `.form`:

| Panel | File baru |
|-------|-----------|
| Mata Kuliah | `MataKuliahPanel.form` |
| Dosen | `DosenPanel.form` |
| Mahasiswa | `MahasiswaPanel.form` |
| Jadwal | `JadwalPanel.form` |
| Penilaian | `PenilaianPanel.form` |
| Rekap Studi | `RekapStudiPanel.form` |
| Portal Dosen | `PortalDosenPanel.form` |

Ketentuan yang dijaga:
- Nama class dan constructor tanpa parameter tidak berubah.
- Nama variabel komponen sesuai spesifikasi (`txtKodeMk`, `cmbTipe`, `cmbProdi`,
  `tblData`, `btnTambah`, `lblStatus`, dan seterusnya).
- Penanda NetBeans dipertahankan: `//GEN-BEGIN:initComponents`,
  `//GEN-END:initComponents`, `//GEN-BEGIN:variables`, `//GEN-END:variables`,
  dan blok `editor-fold`.
- `tableModel` tetap `DefaultTableModel` read-only, `tblData` di dalam
  `JScrollPane`, `cmbProdi`/`cmbDosenWali` memakai `ComboItem`.
- Layout memakai `GroupLayout` hasil Form Editor, bukan `BorderLayout`/
  `GridBagLayout` manual.
- Tidak ada SQL di View; semua akses data lewat ViewModel.

### 2.4 Yang sengaja tidak diubah
- Komentar di kode B tidak dihapus (berbeda dari kode A) agar B tetap bisa
  menjelaskan isi kodenya saat responsi.
- Logika DAO/ViewModel B tidak diubah selain empat perbaikan di atas.
- Panel milik C (`KstPanel`, `TugasPanel`) tidak disentuh.

## 3. Verifikasi

1. `mvn -B clean package` -> BUILD SUCCESS.
2. `siakad.dev.DevUjiA` -> 76 lulus, 0 gagal (regresi modul A aman).
3. Smoke test instansiasi 7 panel B (headless, dengan sesi admin/dosen):
   semua panel terbentuk tanpa exception.
4. Uji fungsional B (37 kasus, semua lulus):
   - Mata Kuliah: CRUD, SKS `9`/`abc` ditolak.
   - Dosen: CRUD, tipe salah ditolak, hapus D001 ditolak dengan pesan ramah.
   - Mahasiswa: CRUD, NIM `abc` dan NIK 15 digit ditolak, kolom Prodi
     menampilkan nama, hapus 672099001 ditolak dengan pesan ramah.
   - Jadwal: tambah TC511-C periode 3, jam terbalik ditolak, duplikat
     ditolak, hapus berhasil.
   - Penilaian: isi nilai A, kosongkan, dan kembalikan nilai awal.
   - Rekap: IPS Siti periode 1 = 3,75.
   - Portal Dosen: dosen1 hanya melihat 2 kelas (D001).
5. Validasi 15 file `.form`: XML valid dan semua nama komponen ada di file
   `.java` pasangannya.

## 4. Catatan untuk Anggota B

- Buka panel lewat tab **Design** di NetBeans. Jangan mengedit blok
  `//GEN-BEGIN ... //GEN-END` secara manual; perubahan komponen dilakukan
  dari Form Editor.
- Kalau menambah komponen, tambahkan lewat Palette agar `.form` dan kode
  generated tetap sinkron.
- Simpan file dengan encoding UTF-8 tanpa BOM.
- Perubahan ini belum di-commit/di-push; menunggu izin.
