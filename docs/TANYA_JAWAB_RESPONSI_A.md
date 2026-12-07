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

---

## A2 - Login dan PasswordUtil

### 11. Kenapa password tidak disimpan sebagai teks biasa?

**Jawab:** Kalau database bocor, semua password langsung terbaca dan bisa dipakai di situs lain
(banyak orang memakai password yang sama). Dengan hash, isi database tidak bisa dibalik menjadi
password. PBKDF2 juga sengaja lambat (65.536 iterasi) supaya menebak jutaan kemungkinan password
menjadi mahal.

### 12. Apa fungsi salt, dan kenapa salt boleh disimpan?

**Jawab:** Salt adalah angka acak yang dicampur ke password sebelum di-hash. Fungsinya supaya dua
orang dengan password sama tetap menghasilkan hash berbeda, sehingga tabel hash siap pakai
(rainbow table) tidak berguna. Salt bukan rahasia; yang rahasia hanya password. Salt harus
disimpan supaya saat login kita bisa menghitung ulang hash dengan salt yang sama.

### 13. Kenapa pesan error login selalu "Username atau password salah."?

**Jawab:** Supaya penyerang tidak bisa membedakan "username tidak terdaftar" dan "password salah".
Kalau pesannya berbeda, orang bisa mengumpulkan daftar username yang valid lebih dulu.

### 14. Kenapa memakai `MessageDigest.isEqual`, bukan `String.equals`?

**Jawab:** `String.equals` berhenti membandingkan pada karakter pertama yang berbeda, sehingga
waktu eksekusinya berbeda tergantung berapa banyak karakter awal yang benar. Perbedaan waktu itu
bisa dianalisis (timing attack). `MessageDigest.isEqual` membandingkan seluruh isi dengan waktu
yang praktis tetap.

---

## A3 - Fakultas

### 15. Kenapa model `Fakultas` punya dua constructor?

**Jawab:** Satu untuk data yang dibaca dari database (sudah punya `fakultasId`), satu untuk data
baru yang akan di-insert (id diisi otomatis oleh database). Dengan begitu tidak ada id palsu
seperti `0` yang membingungkan.

### 16. Kenapa `FakultasPanel` menyimpan `List<Fakultas>` di ViewModel, bukan di Panel?

**Jawab:** Supaya View hanya mengurus tampilan. Saat `vm.getItems()` berubah, ViewModel memanggil
`firePropertyChange("items", ...)`, lalu Panel mengisi ulang tabel. Panel tidak perlu tahu dari
mana datanya datang.

### 17. Kenapa hasil CRUD ditampilkan di `JLabel`, bukan `JOptionPane`?

**Jawab:** CRUD dilakukan berulang kali; dialog sukses akan mengganggu. `JOptionPane` hanya dipakai
untuk konfirmasi hapus dan error koneksi yang perlu perhatian penuh.

---

## A4 - Program Studi

### 18. Kenapa `ProdiDAO.findAll` memakai JOIN, bukan menyimpan nama fakultas di tabel prodi?

**Jawab:** Nama fakultas sudah ada di tabel `fakultas`. Kalau disimpan lagi di `prodi`, terjadi
duplikasi data dan bisa tidak sinkron saat nama fakultas diubah (melanggar 3NF). JOIN membuat
nama fakultas selalu mengikuti data terbaru.

### 19. Kenapa combo fakultas memakai `ComboItem`?

**Jawab:** Combo perlu menampilkan teks yang enak dibaca ("Fakultas Teknologi Informasi") tetapi
menyimpan id angka (`fakultas_id`). `ComboItem` menyimpan `id` dan `label` sekaligus, jadi View
tidak perlu mem-parsing teks atau melakukan query tambahan.

### 20. Apa yang terjadi kalau prodi dihapus padahal masih dipakai mahasiswa?

**Jawab:** Database menolak karena ada foreign key (SQLState 23000). `DialogUtil.translateSql`
mengubahnya menjadi pesan "Operasi ditolak database ..." dengan petunjuk yang diberikan ViewModel,
bukan menampilkan stack trace.

---

## A5 - Periode

### 21. Kenapa `setAktif` harus memakai transaksi?

**Jawab:** Prosesnya dua langkah: matikan semua periode, lalu nyalakan satu. Tanpa transaksi, ada
saat semua periode bernilai tidak aktif. Kalau aplikasi mati di tengah proses, tidak ada periode
aktif sama sekali. Transaksi membuat dua langkah itu terlihat sebagai satu perubahan utuh.

### 22. Kenapa harus `rollback` kalau id periode tidak ditemukan?

**Jawab:** Karena langkah "matikan semua" sudah dijalankan. Kalau tidak di-rollback, memilih id yang
salah justru mematikan periode yang sedang aktif dan tidak menyalakan apa pun. Setelah rollback,
kondisi database kembali seperti sebelum pemanggilan.

### 23. Kenapa insert periode selalu `aktif = 0`?

**Jawab:** Supaya hanya ada satu jalur yang boleh mengubah status aktif, yaitu `setAktif`. Kalau
insert bisa langsung aktif, dua operasi berbeda bisa membuat dua periode aktif sekaligus.

---

## A6 - Ruang

### 24. Kenapa `kode_ruang` diubah ke huruf besar?

**Jawab:** Supaya `fti455` dan `FTI455` dianggap ruangan yang sama. Kalau tidak diseragamkan,
database bisa menyimpan dua baris untuk ruangan yang sama.

### 25. Kenapa kode ruang tidak bisa diubah saat mode Ubah?

**Jawab:** `kode_ruang` adalah primary key dan dipakai sebagai foreign key oleh tabel `kelas`.
Mengubahnya berarti harus mengubah semua baris yang mengacu ke situ. Karena itu aplikasi hanya
mengizinkan perubahan kapasitas; kode hanya bisa dihapus lalu dibuat ulang kalau memang perlu.

---

## A7 - Pengelolaan Akun

### 26. Kenapa `nim` dan `kode_dosen` harus `null` untuk role yang tidak memakai?

**Jawab:** Supaya data tidak ambigu. Admin tidak punya NIM, mahasiswa tidak punya kode dosen.
Kalau dibiarkan terisi, laporan dan pengecekan role bisa salah. `UserDAO` menyimpan string kosong
sebagai `NULL`.

### 27. Kenapa akun yang sedang login tidak boleh dihapus?

**Jawab:** Supaya sesi yang sedang berjalan tidak menunjuk ke akun yang sudah tidak ada. Kalau
dihapus, operasi berikutnya yang memakai `Session.getUserId()` bisa gagal atau, lebih buruk,
menghapus data milik id yang sama di tabel lain. Aturan ini dicek di `UserViewModel`.

### 28. Kenapa password tidak ditampilkan di tabel akun?

**Jawab:** Tabel hanya menampilkan data yang perlu dilihat admin. Hash password tidak berguna untuk
ditampilkan dan menambah risiko terbaca orang lain. Kolom password hanya dipakai saat menambah
akun atau mereset password.

---

## A8 - Portal Mahasiswa

### 29. Kenapa NIM diambil dari `Session`, bukan dari parameter atau field?

**Jawab:** Supaya mahasiswa tidak bisa melihat data mahasiswa lain hanya dengan mengganti NIM.
`Session.getNim()` diisi saat login dari tabel `users` dan tidak bisa diubah dari Panel.

### 30. Bagaimana status "Sudah"/"Belum" dihitung?

**Jawab:** Dengan `LEFT JOIN pengumpulan_tugas` pada `tugas_id` dan `krs_id` milik mahasiswa.
Kalau tidak ada baris pengumpulan, `pengumpulan_id` bernilai `NULL` dan `CASE` menghasilkan
"Belum"; kalau ada, hasilnya "Sudah".

### 31. Kenapa memakai `INSERT ... ON DUPLICATE KEY UPDATE`?

**Jawab:** Supaya mahasiswa boleh mengumpulkan ulang sebelum batas waktu. Kalau memakai `INSERT`
biasa, pengumpulan kedua akan gagal karena kombinasi `tugas_id` + `krs_id` sudah ada. Dengan
`ON DUPLICATE KEY UPDATE`, jawaban dan waktu kumpul diperbarui.

### 32. Bagaimana tugas yang sudah lewat batas ditolak?

**Jawab:** `PortalDAO.kumpulkanTugas` membaca `batas_kumpul` lebih dulu, lalu membandingkannya
dengan `LocalDateTime.now()`. Kalau sudah lewat, dilempar `IllegalStateException` dengan pesan
"Batas pengumpulan sudah lewat." dan tidak ada data yang disimpan.

---

## A10 - Form Editor NetBeans

### 33. Kenapa setiap view sekarang punya file .form?

**Jawab:** File .form adalah tempat NetBeans menyimpan desain (posisi komponen,
ukuran, properti, model tabel). Tanpa file itu, NetBeans menganggap class ditulis
manual dan tab Design tidak bisa dibuka. File .java dan .form harus punya nama
dasar yang sama dan berada di folder yang sama.

### 34. Apa itu initComponents() dan penanda GEN-BEGIN?

**Jawab:** initComponents() adalah method yang dibuat otomatis oleh Form Editor untuk
membuat dan menata semua komponen. Penanda //GEN-BEGIN:initComponents dan
//GEN-END:initComponents membatasi bagian yang boleh ditulis ulang NetBeans. Kode di
luar penanda itu aman dari regenerasi.

### 35. Kenapa listener dan pemanggilan ViewModel tidak ditaruh di initComponents()?

**Jawab:** Karena isi initComponents() akan ditimpa setiap kali desain disimpan.
Listener, pengisian model tabel, dan pemanggilan m.load() diletakkan di constructor
setelah initComponents(), jadi tidak hilang saat desain diubah.

### 36. Apakah pemisahan lapisan masih sama setelah pakai Form Editor?

**Jawab:** Ya. Form Editor hanya mengubah cara komponen dibuat. View tetap hanya
memanggil ViewModel, ViewModel tetap tidak mengimpor Swing, dan DAO tetap satu-satunya
tempat SQL. Pemeriksaan cepat: javax.swing di dao = 0, di iewmodel = 0, dan
kata SELECT di iew = 0.