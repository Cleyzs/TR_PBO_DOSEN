# Penjelasan Kode — Anggota A (SIAKAD)

Dokumen ini menjelaskan setiap class yang dibuat Anggota A dengan bahasa sederhana,
supaya siap dipakai saat responsi. Diperbarui setiap langkah selesai.

Status: **A1 selesai** (kerangka proyek). A2–A8 menyusul di bagian bawah saat dikerjakan.

---

## Gambaran besar

Aplikasi ini memakai tiga lapisan. Aturannya sederhana:

```
View (Panel/Frame)  ->  ViewModel  ->  DAO  ->  Database (tabel)
     Swing               logika        SQL        MySQL/MariaDB
```

- **View** cuma mengurus tampilan: bikin komponen, baca teks dari field, panggil ViewModel.
  View **tidak boleh** berisi SQL.
- **ViewModel** memegang state layar (daftar data, pesan error), memvalidasi input, memanggil DAO,
  lalu memberi tahu View lewat `PropertyChangeListener`. ViewModel **tidak boleh** mengimpor
  komponen Swing (`JTextField`, `JButton`, `JOptionPane`).
- **DAO** cuma bicara dengan database: `PreparedStatement`, `ResultSet`, `try-with-resources`.
  DAO **tidak boleh** mengimpor `javax.swing`.
- **Model** adalah POJO: field private, constructor, getter/setter. Tanpa logika database, tanpa Swing.

Alasan pemisahan ini: kalau nanti tampilan diubah (misalnya tabel diganti kartu), logika dan SQL
tidak perlu disentuh. Sebaliknya, kalau query berubah, View tidak ikut diubah. Ini juga yang
dinilai di komponen "Penerapan OOP dan struktur kode" (25%).

---

## A1 — Kerangka proyek

### 1. `siakad.app.Main`

**Fungsi:** titik masuk aplikasi (`main`).

**Alurnya:**
1. Coba buka koneksi ke database lewat `DatabaseConnection.getConnection()`.
2. Kalau gagal, tampilkan dialog "Koneksi database gagal" lalu `System.exit(1)`.
3. Kalau berhasil, tampilkan `LoginFrame` di Event Dispatch Thread lewat `SwingUtilities.invokeLater`.

**Kenapa koneksi dites di awal?** Supaya kalau MySQL mati, pengguna langsung tahu penyebabnya.
Kalau tidak dites, aplikasi tetap terbuka lalu error aneh muncul jauh di dalam modul lain
(misalnya saat klik menu). Ini jauh lebih sulit dilacak.

**Kenapa `SwingUtilities.invokeLater`?** Swing tidak thread-safe. Semua pembuatan dan perubahan
komponen harus terjadi di Event Dispatch Thread (EDT). `main` berjalan di thread utama, bukan EDT.

**Kenapa `try (Connection conn = ...)`?** Itu try-with-resources: koneksi otomatis ditutup
walaupun terjadi exception, jadi tidak ada koneksi yang menggantung.

---

### 2. `siakad.db.DatabaseConnection`

**Fungsi:** satu-satunya tempat yang tahu alamat database.

| Anggota | Isi |
|---|---|
| `URL` | `jdbc:mariadb://localhost:3306/siasat_db` |
| `USER` | `root` |
| `PASSWORD` | kosong (default XAMPP/Laragon) |
| `getConnection()` | `DriverManager.getConnection(URL, USER, PASSWORD)` |

**Kenapa dipusatkan?** Kalau port atau password berubah, cukup ubah satu file. Semua DAO
memanggil `DatabaseConnection.getConnection()`, jadi tidak ada alamat database yang tersebar
di banyak class.

**Kenapa constructor-nya `private`?** Ini class utilitas berisi method static. Membuat objek
`new DatabaseConnection()` tidak ada gunanya, jadi sengaja dilarang.

**Catatan driver:** proyek memakai `mariadb-java-client` 3.5.11, bukan `mysql-connector-j`.
Driver MariaDB bisa dipakai untuk MySQL 8.x karena protokolnya kompatibel, dan ini yang
disepakati di grup.

---

### 3. `siakad.util.Session`

**Fungsi:** menyimpan siapa yang sedang login, supaya menu dan hak akses bisa menyesuaikan.

| Method | Gunanya |
|---|---|
| `login(userId, username, role, nim, kodeDosen)` | menyimpan data pengguna |
| `logout()` | mengosongkan semua field |
| `isLoggedIn()` | true kalau `username != null` |
| `getUserId()`, `getUsername()`, `getRole()` | data dasar |
| `getNim()` | null kecuali mahasiswa |
| `getKodeDosen()` | null kecuali dosen |
| `isAdmin()`, `isDosen()`, `isMahasiswa()` | cek role, dipakai MainFrame dan Panel |

**Kenapa field-nya `static`?** Karena hanya ada satu pengguna aktif di satu aplikasi. Semua
Panel bisa membaca `Session.getRole()` tanpa harus saling mengirim objek.

**Kenapa parameternya tipe dasar (`int`, `String`), bukan objek `User`?** Supaya anggota B dan C
tidak perlu bergantung pada `siakad.model.User` milik A. Ini aturan "keluar dari ketergantungan
antarkode" di dokumen pembagian tugas.

**Kenapa `"admin".equals(role)` dan bukan `role.equals("admin")`?** Kalau `role` null,
`role.equals(...)` melempar `NullPointerException`, sedangkan `"admin".equals(null)` aman
dan mengembalikan false.

---

### 4. `siakad.util.ComboItem`

**Fungsi:** isi `JComboBox` yang perlu menyimpan id di belakang teks yang tampil.

Contoh: `new ComboItem("D001", "D001 - Dosen Satu")`. Pengguna melihat label, program memakai
`getId()` untuk dikirim ke database.

**Kenapa `toString()` mengembalikan label?** `JComboBox` menampilkan `toString()` dari objek.
Dengan begitu tidak perlu `ListCellRenderer` sendiri.

**Kenapa `equals` dan `hashCode` berdasarkan id?** Supaya dua item dengan id sama dianggap sama,
misalnya saat View ingin menyeleksi ulang item yang tersimpan di database:
`cmbDosen.setSelectedItem(new ComboItem(kodeDosen, ""))` tetap bekerja.

---

### 5. `siakad.util.Validator`

**Fungsi:** memeriksa input dan melempar `IllegalArgumentException` dengan pesan yang sudah siap
ditampilkan.

| Method | Pesan kalau gagal |
|---|---|
| `requireNotBlank` | `<field> wajib diisi.` |
| `requireMaxLength` | `<field> maksimal N karakter.` |
| `parseInt` | `<field> harus berupa angka.` |
| `parsePositiveInt` | `<field> harus lebih dari 0.` |
| `parseDouble` | `<field> harus berupa angka.` |
| `parseDate` | `<field> harus berformat yyyy-MM-dd.` |
| `parseDateTime` | `<field> harus berformat yyyy-MM-dd HH:mm.` |
| `parseTime` | `<field> harus berformat HH:mm.` |
| `isDigits(value, length)` | mengembalikan boolean |
| `isEmail(value)` | mengembalikan boolean |

**Kenapa semua parameter dari View berupa String?** Karena `JTextField.getText()` memang
menghasilkan String. Kalau View yang mengubah ke angka, aturan validasi akan tersebar di banyak
Panel. Dengan pola ini, satu tempat (`Validator`) yang menentukan format dan pesan.

**Kenapa `parseDouble` mengganti `,` jadi `.`?** Supaya pengguna yang mengetik `3,5` (kebiasaan
Indonesia) tetap diterima.

**Kenapa pesan errornya lengkap sampai titik?** Supaya bisa langsung dimasukkan ke `setMessage`
tanpa dirangkai lagi di Panel, dan semua modul punya gaya pesan yang sama.

---

### 6. `siakad.util.DialogUtil`

**Fungsi:** membungkus `JOptionPane` supaya judul dan gaya dialog konsisten, plus menerjemahkan
error SQL.

| Method | Gunanya |
|---|---|
| `showInfo` | dialog informasi |
| `showError` | dialog kesalahan |
| `confirm` | dialog Ya/Tidak, mengembalikan boolean |
| `translateSql` | mengubah `SQLException` jadi kalimat ramah |

**Isi `translateSql`:**
- Kalau `SQLState` = `23000` (pelanggaran integritas: foreign key atau duplikat) →
  `"Operasi ditolak database (data masih dipakai atau duplikat). " + fkHint`
- Selain itu → `"Operasi database gagal: " + e.getMessage()`

**Kenapa `23000` diperlakukan khusus?** Karena pesan asli MySQL seperti
`Cannot delete or update a parent row: a foreign key constraint fails (...)`
tidak bisa dimengerti pengguna. Dengan `fkHint`, tiap modul bisa memberi penjelasan spesifik,
misalnya "Fakultas masih punya program studi, hapus prodi-nya dulu."

**Kenapa ViewModel boleh memanggil `translateSql` padahal isinya Swing?** Karena yang dipanggil
hanya method static yang mengembalikan String; dialognya tidak muncul dari ViewModel. Ini tetap
menjaga aturan "ViewModel tidak menampilkan dialog".

---

### 7. `siakad.util.BaseViewModel`

**Fungsi:** induk semua ViewModel. Menyimpan pesan status dan memberi tahu View.

| Anggota | Isi |
|---|---|
| `pcs` | `PropertyChangeSupport`, mesin pemberitahu |
| `message` | teks pesan terakhir |
| `error` | true kalau pesan itu kesalahan |
| `addPropertyChangeListener` | View mendaftarkan diri |
| `removePropertyChangeListener` | View berhenti mendengarkan |
| `firePropertyChange(name, oldV, newV)` | protected, dipakai subclass |
| `setMessage(text, error)` | simpan pesan lalu `firePropertyChange("message", null, text)` |
| `getMessage()`, `isError()` | dibaca View untuk mengisi label status |

**Apa itu `PropertyChangeSupport`?** Mekanisme Java untuk memberi tahu "ada yang berubah".
ViewModel tidak tahu siapa yang mendengarkan; ia hanya menembak event. View mendaftar dengan
lambda:

```java
vm.addPropertyChangeListener(evt -> {
    if ("items".equals(evt.getPropertyName()))   refreshTable();
    if ("message".equals(evt.getPropertyName())) tampilkanPesan();
});
```

**Kenapa tidak langsung `lblStatus.setText(...)` dari ViewModel?** Karena itu berarti ViewModel
bergantung pada Swing. Akibatnya ViewModel tidak bisa diuji tanpa GUI, dan aturan pemisahan
lapisan dilanggar.

**Kenapa `firePropertyChange` dan `setMessage` protected?** Supaya hanya subclass (ViewModel
milik modul) yang boleh menembak event, bukan class lain.

---

### 8. `siakad.util.PasswordUtil` (masih kerangka di A1)

**Fungsi nanti:** hash dan verifikasi password dengan PBKDF2.

| Konstanta | Nilai |
|---|---|
| `ALGORITHM` | `PBKDF2WithHmacSHA256` |
| `ITERATIONS` | 65536 |
| `KEY_LENGTH` | 256 bit |
| `SALT_BYTES` | 16 |

**Kondisi sekarang:** `hash()` dan `verify()` masih melempar `UnsupportedOperationException`.
Ini disengaja supaya struktur class dan kontraknya sudah ada di `develop` (dipakai `UserDAO`
dan `UserViewModel`), tetapi isinya baru diisi pada A2.

**Kenapa password tidak disimpan sebagai teks biasa?** Kalau database bocor, password asli
langsung terbaca dan bisa dipakai di situs lain (banyak orang memakai password yang sama).
Dengan hash + salt, isi database tidak bisa dibalik menjadi password.

**Apa itu salt?** Angka acak yang ditambahkan sebelum hashing, disimpan bersama hash-nya.
Fungsinya supaya dua orang dengan password sama tetap menghasilkan hash berbeda, sehingga
penyerang tidak bisa membuat tabel hash sekali jadi untuk menebak semua password.

**Kenapa PBKDF2, bukan MD5/SHA-1?** PBKDF2 sengaja lambat (65536 iterasi). MD5/SHA-1 terlalu
cepat, jadi bisa ditebak miliaran kali per detik dengan GPU.

Detail lengkapnya ditulis di bagian A2 nanti.

---

### 9. `siakad.view.MainFrame`

**Fungsi:** jendela utama setelah login. Menu di kiri, isi di tengah.

**Struktur:**

| Field | Isi |
|---|---|
| `contentPanel` | `JPanel` berisi semua Panel modul |
| `cardLayout` | pengatur tampilan, satu kartu terlihat |
| `menuMap` | `LinkedHashMap<String, Supplier<JPanel>>` — nama menu → cara membuat Panel-nya |
| `opened` | `Set<String>` — menu yang Panel-nya sudah dibuat |

**Alur klik menu:**
1. Kalau menu belum ada di `opened`: panggil `supplier.get()` untuk membuat Panel, tambahkan ke
   `contentPanel` dengan nama menu, lalu catat di `opened`.
2. `cardLayout.show(contentPanel, nama)` menampilkan kartu itu.

**Kenapa `Supplier<JPanel>` dan bukan langsung `new FakultasPanel()`?** Supaya Panel tidak dibuat
semua di awal. Dengan 13 menu admin, membuat semuanya sekaligus berarti 13 Panel menunggu di
memori padahal belum tentu dibuka. `Supplier` menunda pembuatan sampai benar-benar dipakai.

**Kenapa `LinkedHashMap`?** Karena urutan menu harus sesuai spesifikasi (Fakultas, Prodi, Periode,
Ruang, Akun, ...). `LinkedHashMap` menjaga urutan penyisipan, sedangkan `HashMap` tidak.

**Kenapa menu disusun berdasarkan role?** Admin melihat 13 menu master, dosen 3 menu, mahasiswa
2 menu. `isAdmin()`, `isDosen()`, `isMahasiswa()` dari `Session` menentukan isinya.

**Apa itu `CardLayout`?** Pengatur tata letak yang menumpuk beberapa Panel dan menampilkan satu
saja, seperti tumpukan kartu. Cocok untuk aplikasi menu, karena Panel tidak perlu dibongkar-pasang.

**Tombol Logout:** memanggil `Session.logout()`, `dispose()` untuk menutup jendela, lalu
`new LoginFrame().setVisible(true)` untuk kembali ke halaman login.

---

### 10. `siakad.view.LoginFrame`

**Fungsi:** jendela login.

| Komponen | Isi |
|---|---|
| `txtUsername` | username |
| `pwdPassword` | password (`JPasswordField`, karakter disamarkan) |
| `cmbRole` | pilihan sementara admin/dosen/mahasiswa |
| `btnLogin` | tombol masuk |
| `lblPesan` | tempat pesan kesalahan |

**PENTING — ini masih kerangka.** Di A1, `btnLogin` **belum** memeriksa username dan password ke
tabel `users`. Ia hanya memanggil `Session.login(...)` dengan data contoh sesuai role yang dipilih,
lalu membuka `MainFrame`. Ini supaya anggota B dan C bisa langsung menekan Run dan melihat semua
menu serta stub Panel, tanpa menunggu A2 selesai.

Catatan di layar menyatakan hal ini secara terbuka. Pada A2, isi `cobaLogin()` diganti dengan
`LoginViewModel.login(username, password)` yang memanggil `UserDAO.findByUsername` dan
`PasswordUtil.verify`.

**Kenapa `new String(pwdPassword.getPassword())`?** `getPassword()` mengembalikan `char[]`,
bukan `String`. Array char lebih aman karena bisa dikosongkan setelah dipakai, sedangkan
`String` tidak bisa dihapus dari memori.

**Kenapa `getRootPane().setDefaultButton(btnLogin)`?** Supaya tombol Enter di mana pun di form
sama dengan menekan Login.

---

### 11. Stub Panel (`siakad.view.*Panel`)

15 class: `FakultasPanel`, `ProdiPanel`, `PeriodePanel`, `RuangPanel`, `UserPanel`,
`MahasiswaPanel`, `DosenPanel`, `MataKuliahPanel`, `JadwalPanel`, `KstPanel`, `TugasPanel`,
`PenilaianPanel`, `RekapStudiPanel`, `PortalDosenPanel`, `PortalMahasiswaPanel`.

**Isi tiap stub:** `extends JPanel`, constructor tanpa parameter, `BorderLayout`, satu `JLabel`
bertuliskan "<nama modul> belum dibuat".

**Kenapa stub dibuat sekali di A1?** Supaya `MainFrame` bisa dikompilasi dan dijalankan walaupun
modul B dan C belum ada. Pemilik modul mengganti **isi** file stub miliknya, bukan membuat file
baru dan bukan mengubah nama class. Dengan begitu `MainFrame` tidak perlu diedit lagi.

**Kenapa constructor harus tanpa parameter?** Karena `MainFrame` memanggilnya lewat
`FakultasPanel::new` (method reference ke constructor). Kalau butuh parameter, `MainFrame` harus
tahu nilainya, dan itu melanggar pemisahan tanggung jawab. Data yang dibutuhkan Panel diambil
sendiri dari DAO/ViewModel atau dari `Session`.

---

## Cara menjalankan

```powershell
# JDK 26 bawaan NetBeans (JDK di PATH versi 25, jadi harus ditunjuk eksplisit)
$env:JAVA_HOME = 'C:\Program Files\Apache NetBeans\jdk'

# Maven bawaan NetBeans (tidak ada di PATH)
& 'C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd' clean package

# jalankan
& 'C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd' exec:java
```

Atau lewat NetBeans: buka folder proyek, klik kanan → **Run** (main class `siakad.app.Main`).

**Prasyarat:** MySQL/MariaDB menyala di port 3306 dan database `siasat_db` sudah diimpor dari
`sql/siasat_db_v2.sql` (21 tabel, 3 akun contoh).
