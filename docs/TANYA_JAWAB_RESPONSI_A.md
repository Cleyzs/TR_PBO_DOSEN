# Tanya Jawab Responsi — Anggota A

Kumpulan pertanyaan yang mungkin muncul saat responsi, beserta jawaban singkat yang bisa
dipakai langsung. Dikelompokkan per langkah.

---

## A1 — Kerangka proyek

### 1. Apa beda DAO, ViewModel, dan View di proyek ini?

**Jawab:** Ketiganya lapisan berbeda dengan tugas yang tidak boleh tercampur.

- **View (Panel/Frame)** hanya mengurus tampilan: membuat `JTextField`, tabel, tombol; membaca
  teks dari field; memanggil ViewModel; menampilkan pesan. View tidak berisi SQL dan tidak
  menghitung aturan bisnis.
- **ViewModel** memegang state layar (daftar data, pesan error), memvalidasi input, memanggil DAO,
  lalu memberi tahu View lewat `PropertyChangeListener`. ViewModel tidak mengimpor komponen Swing.
- **DAO** hanya bicara dengan database memakai `PreparedStatement` dan `try-with-resources`,
  lalu mengembalikan model atau `int` jumlah baris.

**Alasan:** kalau tampilan diubah, logika dan SQL tidak tersentuh. Kalau query diubah, View tidak
ikut diubah. Ini juga yang dinilai dosen di komponen struktur kode.

---

### 2. Kenapa ViewModel tidak boleh mengimpor `JTextField` atau `JButton`?

**Jawab:** Karena ViewModel adalah lapisan logika, bukan tampilan. Kalau ViewModel memegang
komponen Swing, ia jadi tidak bisa diuji tanpa membuka GUI, dan tidak bisa dipakai ulang kalau
nanti ada tampilan lain (misalnya versi web).

Cara berkomunikasinya lewat `PropertyChangeSupport`: ViewModel menembak event bernama `items`
atau `message`, View yang mendengarkan lalu memperbarui komponennya sendiri.

---

### 3. Apa fungsi `Session` dan kenapa field-nya static?

**Jawab:** `Session` menyimpan siapa yang sedang login: `userId`, `username`, `role`, `nim`, dan
`kodeDosen`. Dipakai untuk menentukan menu yang tampil di `MainFrame` dan membatasi hak akses di
Panel, misalnya dosen hanya melihat kelasnya sendiri dan mahasiswa dikunci ke NIM-nya.

Field-nya `static` karena dalam satu aplikasi hanya ada satu pengguna aktif. Semua Panel bisa
membaca `Session.getRole()` tanpa harus saling mengirim objek.

Parameternya sengaja tipe dasar (`int`, `String`), bukan objek `User`, supaya anggota B dan C
tidak bergantung pada `siakad.model.User` milik A.

---

### 4. Kenapa `Main` mengetes koneksi database sebelum menampilkan login?

**Jawab:** Supaya kalau database mati, pengguna langsung diberi tahu "Koneksi database gagal"
dan aplikasi berhenti. Kalau tidak dites di awal, aplikasi tetap terbuka, lalu error muncul jauh
di dalam modul lain saat menu diklik, dan penyebabnya sulit dilacak.

---

### 5. Kenapa menu di `MainFrame` memakai `LinkedHashMap<String, Supplier<JPanel>>`?

**Jawab:** Ada dua alasan.

- `LinkedHashMap` menjaga urutan menu sesuai spesifikasi (Fakultas, Prodi, Periode, Ruang, Akun,
  ...). `HashMap` tidak menjamin urutan.
- `Supplier<JPanel>` menunda pembuatan Panel sampai menunya benar-benar diklik. Kalau semua Panel
  dibuat di awal, 13 Panel admin langsung menunggu di memori padahal belum tentu dibuka.

Panel yang sudah dibuat dicatat di `Set<String> opened`, jadi tidak dibuat dua kali.

---

### 6. Kenapa stub Panel harus dibuat di A1, dan kenapa constructor-nya tanpa parameter?

**Jawab:** Stub membuat `MainFrame` bisa dikompilasi dan dijalankan walaupun modul B dan C belum
ada. Pemilik modul hanya mengganti isi file stub miliknya, tidak membuat file baru dan tidak
mengubah nama class, sehingga `MainFrame` tidak perlu diedit lagi.

Constructor tanpa parameter dibutuhkan karena `MainFrame` memanggilnya lewat method reference
`FakultasPanel::new`. Kalau butuh parameter, `MainFrame` harus tahu nilainya, dan itu melanggar
pemisahan tanggung jawab. Data yang dibutuhkan Panel diambil sendiri dari DAO/ViewModel atau dari
`Session`.

---

### 7. Kenapa `Validation` melempar `IllegalArgumentException`, bukan mengembalikan boolean?

**Jawab:** Supaya pesan kesalahan hanya ditulis di satu tempat dan langsung siap tampil. ViewModel
cukup menulis:

```java
try {
    Validator.requireNotBlank("Nama fakultas", nama);
    ...
} catch (IllegalArgumentException e) {
    setMessage(e.getMessage(), true);
    return false;
}
```

Kalau `Validator` mengembalikan boolean, setiap ViewModel harus menyusun sendiri teks pesannya, dan
gaya pesan antar modul bisa berbeda-beda.

---

### 8. Kenapa password belum diperiksa di A1?

**Jawab:** Karena A1 adalah gerbang kerangka: yang penting B dan C bisa menekan Run dan melihat
semua menu tanpa error. Autentikasi sebenarnya butuh `UserDAO.findByUsername` dan
`PasswordUtil.verify`, dan itu dikerjakan di A2.

Untuk sementara `LoginFrame` memakai pemilih role dengan catatan tertulis di layar bahwa username
dan password belum diperiksa. Ini bukan fitur, tetapi alat bantu pengujian, dan akan diganti di A2.

---

### 9. Apa itu `try-with-resources` dan kenapa dipakai?

**Jawab:** Bentuk `try (Connection c = ...; PreparedStatement ps = ...) { ... }`. Objek yang
dibuka di dalam tanda kurung otomatis ditutup saat blok selesai, termasuk kalau terjadi exception.
Jadi tidak ada koneksi, statement, atau `ResultSet` yang menggantung dan menghabiskan kuota
koneksi MySQL.

---

### 10. Kenapa `DatabaseConnection` constructor-nya private?

**Jawab:** Karena isinya hanya konstanta dan method static. Membuat objek `new DatabaseConnection()`
tidak berguna, jadi sengaja dilarang supaya tidak ada yang salah pakai.
