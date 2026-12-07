# PROMPT UNTUK OPENCODE: Anggota A (Fondasi, Login, Struktur Akademik)

> Cara pakai: letakkan file ini di folder `docs/` repositori (misalnya `docs/PROMPT_A.md`), buka opencode di root repositori, lalu kirim pesan:
> **"Baca docs/PROMPT_A.md lalu kerjakan sesuai instruksinya, mulai dari A1."**
> Siapkan dulu: XAMPP (Apache + MySQL) menyala, `sql/siasat_db_v2.sql` sudah diimpor lewat phpMyAdmin (database `siasat_db`, 21 tabel), Git sudah terpasang, dan branch kerja `feat-a` sudah dibuat.

---

## PERAN DAN KONTEKS

Kamu adalah engineer yang membangun bagian **Anggota A** dari proyek kelompok **SIAKAD** (Tugas Rancang Pemrograman Berorientasi Objek 2026, FTI UKSW): aplikasi desktop **Java Swing + JDBC MariaDB**, proyek **Maven**, pola **MVVM + DAO**, database `siasat_db`. Ada tiga anggota (A, B, C). Kamu hanya mengerjakan bagian A. Anggota B dan C mengerjakan modul lain di repositori yang sama dengan komputer masing-masing.

Dosen mengizinkan penggunaan AI untuk menulis kode, dengan syarat mahasiswa **mempelajari dan memahami** kodenya, karena responsi dilakukan per orang dan mahasiswa dapat diminta menjelaskan file miliknya. Karena itu, selain menulis kode, kamu juga **wajib menyiapkan bahan belajar** (lihat bagian BAHAN BELAJAR).

Spesifikasi lengkap ada di bagian **SPESIFIKASI** di bawah dokumen ini. Itu sumber kebenaran: ikuti nama package, class, field, method, signature, aturan validasi, dan teks pesan **persis** seperti tertulis, karena B dan C menulis kode yang memanggil util buatanmu berdasarkan kontrak yang sama.

## LINGKUP PEKERJAAN

Kerjakan, **berurutan**: A1 → A2 → A3 → A4 → A5 → A6 → A7. A8 (Portal Mahasiswa) dan A9 (dokumentasi) dikerjakan setelah A1 sampai A7 selesai dan diuji, dan hanya bila diminta pengguna.

Yang menjadi **milikmu** (boleh dibuat dan diubah):
- `pom.xml`, `.gitignore`, `README.md`, folder `docs/` (kecuali PDF dan SQL yang sudah ada), `sql/`
- `siakad.app.Main`, `siakad.db.DatabaseConnection`, semua isi `siakad.util` (Session, ComboItem, Validator, DialogUtil, BaseViewModel, PasswordUtil)
- `siakad.view.MainFrame`, `siakad.view.LoginFrame`
- Entitas: User, Fakultas, Prodi, Periode, Ruang (model, DAO, ViewModel, Panel), dan nanti PortalMahasiswa
- **Stub** semua Panel milik anggota lain (nama pada bagian 1.4 spesifikasi). Stub hanya dibuat **sekali** pada A1. Jangan pernah mengubah file milik B atau C setelah itu.

**Jangan** membuat atau mengubah: isi modul B (Mahasiswa, Dosen, MataKuliah, Kelas/Jadwal, Penilaian, RekapStudi, PortalDosen) dan C (Kst, Tugas), selain stub kosong di A1.

## ATURAN TEKNIS WAJIB

1. Bahasa Java, Swing, Maven. Pada A1 jalankan `java -version` dan `mvn -v`. Gunakan versi JDK yang terpasang di komputer ini untuk `maven.compiler.release`, dan **laporkan versinya ke pengguna** supaya B dan C memakai versi yang sama. Jika `mvn` tidak ada di PATH, beri tahu pengguna cara memakai Maven bawaan NetBeans atau memasangnya, jangan menebak.
2. Dependency: `org.mariadb.jdbc:mariadb-java-client:3.5.11`. Tanpa framework lain.
3. Koneksi: `jdbc:mariadb://localhost:3306/siasat_db`, user `root`, password kosong.
4. Pemisahan lapisan: **tidak ada** `import javax.swing` di package `dao` dan `viewmodel`; **tidak ada** SQL di package `view`. Semua SQL memakai `PreparedStatement` dengan parameter `?` dan try-with-resources. Insert, update, delete mengembalikan `int`.
5. Password tidak boleh disimpan atau dicatat sebagai teks biasa (PBKDF2WithHmacSHA256, 65536 iterasi, 256 bit, salt 16 byte; format `pbkdf2$65536$<salt base64>$<hash base64>`). Akun contoh di tabel `users` sudah memakai format ini: `admin/admin123`, `dosen1/dosen123`, `mhs672099001/mhs123`; `PasswordUtil.verify` harus lolos untuk ketiganya.
6. Pesan untuk pengguna: Bahasa Indonesia, sesuai teks di spesifikasi. Error SQLState `23000` diterjemahkan lewat `DialogUtil.translateSql`.
7. Jangan menulis kredensial pribadi, token, atau data pribadi nyata ke repositori. Data contoh hanya data dummy.
8. Kode harus **dapat dikompilasi** setelah setiap langkah: jalankan `mvn -q compile` (atau `mvn -q clean package -DskipTests`) dan perbaiki error sebelum lanjut.
9. Kamu tidak bisa melihat GUI. Setelah modul yang punya tampilan selesai, minta pengguna menjalankannya dan melaporkan hasilnya. Untuk uji DAO tanpa GUI, boleh membuat class kecil di `siakad.dev` yang memanggil DAO dan mencetak hasil; class itu bukan fitur dan boleh dihapus nanti.
10. Jika spesifikasi ambigu atau bertentangan dengan keadaan nyata (misalnya nama kolom di database berbeda), **berhenti dan tanya pengguna**; jangan mengarang.

## ALUR KERJA PER LANGKAH

Untuk setiap langkah (A1, A2, ..., A7):
1. Baca bagian spesifikasi langkah itu dan sebutkan singkat apa yang akan dibuat.
2. Tulis kodenya, mengikuti urutan dalam modul: **model → DAO → ViewModel → Panel**.
3. Kompilasi. Jika ada DAO, uji lewat class uji di `siakad.dev` terhadap database yang sedang berjalan. Jalankan uji kasus gagal yang tertulis di spesifikasi modul tersebut dan laporkan hasilnya jujur (lulus atau gagal beserta penyebabnya).
4. Minta pengguna menjalankan aplikasi untuk memeriksa tampilan, bila ada Panel atau Frame.
5. Tulis bahan belajar untuk langkah itu (lihat BAHAN BELAJAR).
6. **Git:** pastikan berada di branch `feat-a`. Lakukan `git add` dan `git commit` dengan pesan seperti `"A1: kerangka proyek"`, `"A3: Fakultas model, DAO, ViewModel, Panel"`. **Jangan** melakukan `git push`, `git merge`, `git rebase`, atau `git reset --hard` tanpa persetujuan eksplisit pengguna. Setelah A1 selesai dan terkompilasi, ingatkan pengguna bahwa B dan C menunggu: pengguna yang menjalankan `git push` ke `feat-a`, lalu menggabungkan ke `develop` dan mengabari grup.
7. Berhenti dan tunggu konfirmasi pengguna sebelum langkah berikutnya.

## URUTAN DAN TITIK KRITIS

- **A1 adalah prioritas utama.** B dan C tidak dapat menulis kode sebelum kerangka ini ada di `develop`. Selesaikan A1 secepat mungkin dengan kualitas yang cukup: proyek harus dapat di-clone dan dijalankan, `MainFrame` menampilkan semua menu (stub) sesuai role, dan util sesuai kontrak persis.
- A2 (Login) berikutnya, karena menentukan Session yang dipakai semua orang.
- A3 (Fakultas) adalah **template pola** untuk A4 sampai A7: kerjakan serapi mungkin, lalu modul berikutnya mengikuti pola yang sama.
- Stub Panel di A1: `extends JPanel`, constructor tanpa parameter, `BorderLayout`, satu `JLabel` bertuliskan nama modul dan "belum dibuat".
- Perubahan skema database **tidak boleh dilakukan sendiri**: bila perlu kolom atau tabel baru, jelaskan ke pengguna supaya diminta ke grup; file SQL hanya diubah atas keputusan pengguna.

## BAHAN BELAJAR (WAJIB, supaya mahasiswa siap responsi)

Buat dan perbarui dua berkas di `docs/`:

1. `docs/PENJELASAN_KODE_A.md`: untuk setiap class yang kamu tulis, tulis (Bahasa Indonesia sederhana, gaya mahasiswa) fungsi class, alur data (View → ViewModel → DAO → tabel), penjelasan tiap method penting, dan keputusan rancangan (misalnya kenapa `FOR UPDATE`, kenapa hash dengan salt, kenapa DAO tidak mengimpor Swing). Tambahkan istilah yang perlu dipahami (PreparedStatement, try-with-resources, PropertyChangeSupport, CardLayout, PBKDF2).
2. `docs/TANYA_JAWAB_RESPONSI_A.md`: minimal 3 pertanyaan responsi beserta jawaban singkat untuk setiap modul (A1 sampai A7), misalnya "kenapa password di-hash dan bagaimana verifikasinya", "apa beda DAO, ViewModel, dan View", "kenapa memilih periode aktif memakai transaksi".

Di akhir tiap langkah, tawarkan pengguna **mini kuis lisan** (3 pertanyaan) dan koreksi jawabannya.

## BERKAS PENDUKUNG DI REPOSITORI

- `sql/siasat_db_v2.sql`: skema dan data contoh (21 tabel).
- `docs/ERD_siasat_db_v2.png`: ERD.
- `docs/Spesifikasi_Anggota_A.pdf`: sumber PDF dari spesifikasi di bawah.

## LAPORAN AKHIR

Setelah A1 sampai A7 selesai, buat ringkasan: daftar file yang dibuat, hasil uji tiap modul, hal yang belum diuji (karena tidak bisa melihat GUI atau database), dan daftar tindak lanjut (A8, A9, versi JDK yang dipakai).

---

# SPESIFIKASI


# BAGIAN 1. Kontrak bersama (sama untuk A, B, C)

Bagian ini menjadi janji antar anggota. Siapa pun yang mengubahnya harus memberi tahu grup. Class di bagian 1.2 sampai 1.4 dibuat oleh **A** pada Gate 1; B dan C hanya **memakai**, tidak mengubah.


## 1.1 Konvensi penamaan dan lapisan

| Hal | Aturan |
|---|---|
| Package | `siakad.app`, `siakad.db`, `siakad.util`, `siakad.model`, `siakad.dao`, `siakad.viewmodel`, `siakad.view`, `siakad.dev` |
| Class | `<Entitas>`, `<Entitas>DAO`, `<Entitas>ViewModel`, `<Entitas>Panel`. Pengecualian: tabel `kelas` → `Kelas`, `KelasDAO`, `KelasViewModel`, **`JadwalPanel`**; tabel `krs` → model `Krs`, **`KstDAO`**, `KstViewModel`, `KstPanel`; penilaian → `NilaiDAO`, `NilaiViewModel`, `PenilaianPanel`. |
| Field dan variabel | camelCase mengikuti kolom: `kode_mk` → `kodeMk`, `tgl_lahir` → `tglLahir`, `status_ambil` → `statusAmbil`. |
| Konstanta | UPPER_SNAKE_CASE, misalnya `MAX_SKS`, `ITERATIONS`. |
| Komponen Swing | Awalan jenis: `lbl` JLabel, `txt` JTextField, `txa` JTextArea, `pwd` JPasswordField, `cmb` JComboBox, `tbl` JTable, `btn` JButton, `chk` JCheckBox. Contoh: `txtNama`, `cmbProdi`, `btnTambah`, `tblData`. |
| Model | POJO: field `private`, constructor, getter dan setter. Tanpa logika database dan tanpa Swing. |
| DAO | Hanya JDBC (`PreparedStatement`, try-with-resources). Tanpa import `javax.swing`. Insert, update, delete mengembalikan `int` (jumlah baris). Parameter `?`, jangan menyambung string. |
| ViewModel | Menyimpan state, validasi, memanggil DAO, memberi tahu View lewat `firePropertyChange`. **Tanpa import komponen Swing** (JTextField, JButton, JOptionPane). |
| View (Panel) | Hanya Swing: membangun komponen, membaca teks dari field (String), memanggil ViewModel, menampilkan hasil. Tanpa SQL. Constructor tanpa parameter: `public XPanel()`. |
| Input dari View | Semua parameter ke ViewModel berupa **String** (apa adanya dari field). ViewModel yang mengubah ke angka atau tanggal dan memvalidasinya. |
| Tipe tanggal | `LocalDate` (yyyy-MM-dd), `LocalDateTime` (yyyy-MM-dd HH:mm), `LocalTime` (HH:mm). Ke JDBC: `Timestamp.valueOf(...)`, `Date.valueOf(...)`, `Time.valueOf(...)`. |
| Teks pesan | Bahasa Indonesia, kalimat lengkap, diakhiri titik. |


## 1.2 Koneksi dan Session (milik A)

| Class | Anggota publik static | Keterangan |
|---|---|---|
| `siakad.db.DatabaseConnection` | `Connection getConnection() throws SQLException` | URL `jdbc:mariadb://localhost:3306/siasat_db`, user `root`, password kosong. Pola sama dengan DatabaseConnection praktikum. |
| `siakad.util.Session` | `login(int userId, String username, String role, String nim, String kodeDosen)`, `logout()`, `isLoggedIn()`, `getUserId()`, `getUsername()`, `getRole()`, `getNim()`, `getKodeDosen()`, `isAdmin()`, `isDosen()`, `isMahasiswa()` | Menyimpan pengguna yang login. `getRole()` bernilai `"admin"`, `"dosen"`, atau `"mahasiswa"`. `getNim()` null kecuali mahasiswa, `getKodeDosen()` null kecuali dosen. Parameter berupa tipe dasar supaya B dan C tidak bergantung pada class `User`. |


## 1.3 Util pendukung (milik A)

| Class | Anggota publik | Keterangan |
|---|---|---|
| `ComboItem` | Constructor `ComboItem(String id, String label)`, `getId()`, `getLabel()`, `toString()` mengembalikan label, `equals` berdasarkan id | Isi `JComboBox<ComboItem>`. Contoh id: nim, kode dosen, `String.valueOf(kelasId)`. |
| `Validator` | `requireNotBlank(String fieldName, String value)`, `requireMaxLength(String fieldName, String value, int max)`, `int parseInt(String fieldName, String value)`, `int parsePositiveInt(...)`, `double parseDouble(...)`, `LocalDate parseDate(...)` (yyyy-MM-dd), `LocalDateTime parseDateTime(...)` (yyyy-MM-dd HH:mm), `LocalTime parseTime(...)` (HH:mm), `boolean isDigits(String value, int length)`, `boolean isEmail(String value)` | Semua method `parse...` dan `require...` melempar `IllegalArgumentException` dengan pesan siap tampil: "`<fieldName>` wajib diisi.", "`<fieldName>` harus berupa angka.", "`<fieldName>` harus lebih dari 0.", "`<fieldName>` harus berformat yyyy-MM-dd." dan seterusnya. ViewModel menangkapnya dan memanggil `setMessage(e.getMessage(), true)`. |
| `DialogUtil` | `showInfo(Component parent, String msg)`, `showError(Component parent, String msg)`, `boolean confirm(Component parent, String msg)`, `String translateSql(SQLException e, String fkHint)` | `translateSql`: jika `e.getSQLState()` = `"23000"` kembalikan "Operasi ditolak database (data masih dipakai atau duplikat). " + fkHint; selain itu "Operasi database gagal: " + `e.getMessage()`. Hanya View yang memanggil `showInfo/showError/confirm`. |
| `BaseViewModel` | `addPropertyChangeListener(PropertyChangeListener l)`, `removePropertyChangeListener(...)`, `protected firePropertyChange(String name, Object oldV, Object newV)`, `protected setMessage(String text, boolean error)`, `String getMessage()`, `boolean isError()` | Membungkus `PropertyChangeSupport`. `setMessage` menyimpan teks dan flag lalu `firePropertyChange("message", null, text)`. |


## 1.4 MainFrame dan daftar Panel (kerangka dari A)

A membuat **stub** untuk semua Panel di bawah pada Gate 1 (class kosong yang menampilkan tulisan "Modul belum dibuat"). Pemilik modul **mengganti isi** file stub miliknya, tidak membuat file baru dan tidak mengubah nama. MainFrame memakai `CardLayout` di tengah dan menu di kiri; panel dibuat saat pertama kali menunya diklik.

| Role | Menu yang tampil (urut) | Panel (package siakad.view) |
|---|---|---|
| admin | Fakultas, Prodi, Periode, Ruang, Akun, Mahasiswa, Dosen, Mata Kuliah, Jadwal Kuliah, KST, Tugas, Penilaian, Rekap Studi, Logout | `FakultasPanel`, `ProdiPanel`, `PeriodePanel`, `RuangPanel`, `UserPanel`, `MahasiswaPanel`, `DosenPanel`, `MataKuliahPanel`, `JadwalPanel`, `KstPanel`, `TugasPanel`, `PenilaianPanel`, `RekapStudiPanel` |
| dosen | Portal Dosen, Tugas, Penilaian, Logout | `PortalDosenPanel`, `TugasPanel`, `PenilaianPanel` |
| mahasiswa | Portal Mahasiswa, KST, Logout | `PortalMahasiswaPanel`, `KstPanel` |

Panel yang dipakai beberapa role (`KstPanel`, `TugasPanel`, `PenilaianPanel`) memeriksa `Session.getRole()` di constructor: admin bebas memilih; dosen dibatasi ke kelasnya (`Session.getKodeDosen()`); mahasiswa dikunci ke dirinya (`Session.getNim()`).


## 1.5 Pola kerja untuk SETIAP modul (urutan wajib)

1. **Model**: field, constructor, getter/setter. Commit: `"X: model"`.
2. **DAO**: `findAll` dulu, uji lewat `main` kecil atau DevLauncher; lalu `insert`, `update`, `delete`. Commit: `"X: DAO"`.
3. **ViewModel**: state, validasi, pesan. Commit: `"X: ViewModel"`.
4. **Panel**: susun komponen, hubungkan ke ViewModel lewat `PropertyChangeListener`. Commit: `"X: Panel"`.
5. **Uji kasus gagal** yang tertulis di tiap modul. Commit: `"X: validasi dan uji"`. Setelah itu baru lanjut modul berikutnya.


## 1.6 Pola View dan ViewModel (kerangka, bukan kode jadi)

```
// di constructor Panel:
//   vm = new XViewModel();
//   vm.addPropertyChangeListener(evt -> {
//       if ("items".equals(evt.getPropertyName()))   refreshTable();
//       if ("message".equals(evt.getPropertyName())) tampilkanPesan();
//   });
//   vm.load();
// tombol Tambah : vm.save(txtA.getText(), txtB.getText());
// refreshTable(): tableModel.setRowCount(0); for (X x : vm.getItems()) tableModel.addRow(new Object[]{...});
// tampilkanPesan(): lblStatus.setText(vm.getMessage()); warna sesuai vm.isError()
```

**DevLauncher:** tiap anggota boleh membuat `siakad.dev.DevLauncherX` berisi `main` yang membuka satu Panel di `JFrame` kecil (tanpa login) supaya bisa diuji sendiri. Jika Panel butuh Session, panggil `Session.login(...)` dengan akun contoh di dalam launcher. Launcher tidak dikumpulkan sebagai fitur.


## 1.7 Data contoh yang bisa dipakai untuk uji

| Data | Isi |
|---|---|
| Akun | `admin/admin123`, `dosen1/dosen123` (D001), `mhs672099001/mhs123` (672099001) |
| Mahasiswa | 672099001 Siti Dummy, 672099002 Budi Dummy (prodi 1, wali D003) |
| Dosen | D001 Dosen Satu, D002 Dosen Dua, D003 Dosen Tiga, A001 Asisten Satu (tipe asisten) |
| Mata kuliah | TC511, TC513, TC612, TC613, TC631 (masing-masing 3 SKS) |
| Periode | 1 = 2025-2026/1, 2 = 2025-2026/2, 3 = **2026-2027/1 (aktif)** |
| Kelas | id 1 TC513-A (periode 1), id 2 TC511-B (periode 1), id 3 TC613-B, id 4 TC612-G, id 5 TC631-C (periode 3) |
| KST | 7 baris (krs_id 1 sampai 7); nilai terisi pada krs 1, 2, dan 6 |
| Tugas | 3 tugas (kelas 3 dan 4); 1 pengumpulan (krs 3, tugas 1) |


# BAGIAN 2. Spesifikasi Anggota A: Fondasi, Login, dan Struktur Akademik

**Urutan besar:** A1 Kerangka (GATE 1, semua menunggu ini) → A2 Login → A3 Fakultas → A4 Prodi → A5 Periode → A6 Ruang → A7 Akun → A8 Portal Mahasiswa (tambahan, setelah Gate 3) → A9 Dokumentasi.


## A1. Kerangka proyek (GATE 1, kerjakan pertama, target Minggu malam)

**Tujuan:** B dan C bisa clone proyek, Run, dan melihat MainFrame berisi semua menu tanpa error. Tanpa ini B dan C tidak bisa menulis kode.


### Langkah

1. NetBeans: New Project → Maven → Java Application. groupId `siakad`, artifactId `SIAKAD`, package awal `siakad.app`.
2. `pom.xml`: tambah dependency `org.mariadb.jdbc:mariadb-java-client:3.5.11`; set `maven.compiler.source/target` (atau `release`) ke versi JDK yang **sama di ketiga laptop** (sepakati di grup); tambah konfigurasi exec agar main class `siakad.app.Main`. Reload Project, Clean and Build.
3. Buat package: `siakad.app`, `siakad.db`, `siakad.util`, `siakad.model`, `siakad.dao`, `siakad.viewmodel`, `siakad.view`, `siakad.dev`.
4. Buat class di tabel di bawah. Isi util sesuai kontrak bagian 1.2 dan 1.3.
5. Buat **semua stub Panel** di `siakad.view` (daftar di 1.4), tiap stub: `extends JPanel`, constructor tanpa parameter, `setLayout(new BorderLayout())`, menambah `JLabel` bertuliskan nama modul dan "belum dibuat".
6. Buat `MainFrame` (menu per role + CardLayout) dan `LoginFrame` kerangka. Commit `"A1: kerangka proyek"`, push ke `develop`, kabari grup.

| File | Isi singkat |
|---|---|
| `siakad.app.Main` | `main`: `SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));` Sebelum itu coba `DatabaseConnection.getConnection()`; kalau gagal tampilkan dialog "Koneksi database gagal" dan keluar. |
| `siakad.db.DatabaseConnection` | Konstanta `URL`, `USER`, `PASSWORD`; `getConnection()`. |
| `siakad.util.Session` | Field static `userId`, `username`, `role`, `nim`, `kodeDosen`; method sesuai 1.2. `logout()` mengosongkan semua. |
| `siakad.util.ComboItem`, `Validator`, `DialogUtil`, `BaseViewModel` | Sesuai 1.3. `BaseViewModel` punya field `private final PropertyChangeSupport pcs = new PropertyChangeSupport(this)`, `private String message`, `private boolean error`. |
| `siakad.util.PasswordUtil` | Dikerjakan di A2 (stub dulu: dua method yang melempar `UnsupportedOperationException`). |
| `siakad.view.MainFrame` | `extends JFrame`. Field: `private final JPanel contentPanel` (CardLayout), `private final CardLayout cardLayout`, `private final Map<String, Supplier<JPanel>> menuMap` (LinkedHashMap, isi sesuai role), `private final Set<String> opened`. Judul "SIAKAD - " + username + " (" + role + ")". Klik menu: kalau belum pernah dibuka, `contentPanel.add(supplier.get(), namaMenu)`; lalu `cardLayout.show(...)`. Menu **Logout**: `Session.logout()`, tutup frame, buka `LoginFrame`. |
| `siakad.view.*Panel` (stub) | 14 panel pada 1.4 ditambah `RekapStudiPanel`. |


## A2. Login dan PasswordUtil

**Urutan:** PasswordUtil → User (model) → UserDAO.findByUsername → LoginViewModel → LoginFrame. **Tabel:** `users`.


### PasswordUtil (siakad.util)

| Anggota | Isi |
|---|---|
| Konstanta | `ALGORITHM = "PBKDF2WithHmacSHA256"`, `ITERATIONS = 65536`, `KEY_LENGTH = 256` (bit), `SALT_BYTES = 16` |
| `static String hash(String plain)` | Buat salt acak 16 byte dengan `SecureRandom`. Hitung PBKDF2 memakai `SecretKeyFactory` dan `PBEKeySpec(plain.toCharArray(), salt, ITERATIONS, KEY_LENGTH)`. Kembalikan teks `"pbkdf2$" + ITERATIONS + "$" + base64(salt) + "$" + base64(hash)`. |
| `static boolean verify(String plain, String stored)` | Pecah `stored` dengan `split("\\$")` (harus 4 bagian dan bagian pertama "pbkdf2"). Ambil iterasi dan salt dari string, hitung ulang hash dari `plain`, bandingkan dengan `MessageDigest.isEqual`. Format salah → return false (jangan melempar). |
| Uji | `verify("admin123", <hash admin di tabel users>)` harus true; `verify("salah", ...)` false; dua kali `hash("x")` menghasilkan string berbeda (salt berbeda) tetapi keduanya lolos `verify`. |


### Model User dan DAO (A memiliki)

| Field `User` | Tipe |
|---|---|
| `userId` | int |
| `username` | String |
| `passwordHash` | String |
| `role` | String ("admin"/"dosen"/"mahasiswa") |
| `nim` | String (null jika bukan mahasiswa) |
| `kodeDosen` | String (null jika bukan dosen) |

| Method `UserDAO` | Isi |
|---|---|
| `User findByUsername(String username)` | `SELECT user_id, username, password_hash, role, nim, kode_dosen FROM users WHERE username = ?`; null jika tidak ada. |
| `List<User> findAll()` | Semua akun, urut `user_id`. |
| `int insert(User u)` | `passwordHash` sudah berupa hasil `PasswordUtil.hash`. `nim` / `kodeDosen` null → `stmt.setNull(idx, Types.VARCHAR)`. |
| `int update(User u)` | Ubah username, role, nim, kodeDosen (tanpa password) dengan `WHERE user_id = ?`. |
| `int updatePassword(int userId, String newHash)` | Reset password. |
| `int delete(int userId)` | Hapus akun. |
| `List<ComboItem> findMahasiswaOptions()` | `SELECT nim, nama FROM mahasiswa ORDER BY nim`; id = nim, label = nim + " - " + nama. |
| `List<ComboItem> findDosenOptions()` | `SELECT kode_dosen, nama FROM dosen ORDER BY kode_dosen`; label = kode + " - " + nama. |


### LoginViewModel dan LoginFrame

| Anggota | Isi |
|---|---|
| `boolean login(String username, String password)` | 1) `Validator.requireNotBlank` → "Username dan password wajib diisi." 2) `userDao.findByUsername`. 3) Jika null **atau** `PasswordUtil.verify` false → `setMessage("Username atau password salah.", true)`, return false (pesan sama untuk dua kasus supaya tidak membocorkan username). 4) Berhasil: `Session.login(u.getUserId(), u.getUsername(), u.getRole(), u.getNim(), u.getKodeDosen())`, return true. |
| `LoginFrame` komponen | `txtUsername` JTextField, `pwdPassword` JPasswordField (ambil dengan `new String(pwdPassword.getPassword())`), `btnLogin`, `lblPesan`. Enter di password = klik Login. Berhasil: `dispose()` lalu `new MainFrame().setVisible(true)`. |


### Uji

1. Tiga akun contoh berhasil masuk dan MainFrame menampilkan menu yang sesuai role.
2. Password salah dan username tidak ada menghasilkan pesan yang sama.
3. Field kosong → pesan wajib diisi.
4. Tidak ada password polos di tabel `users` maupun di kode (kecuali daftar akun contoh di dokumen).


## A3. Fakultas

**Urutan:** Model → DAO → ViewModel → Panel

**Tabel database:** `fakultas(fakultas_id PK auto, nama NOT NULL)`


### 1) Model `Fakultas` (package siakad.model)

| Field (private) | Tipe | Keterangan |
|---|---|---|
| `fakultasId` | int | Konstruktor: `Fakultas(int fakultasId, String nama)` dan `Fakultas(String nama)` (untuk insert). |
| `nama` | String | Maks 100 karakter. |


### 2) DAO `FakultasDAO` (package siakad.dao)

| Method (semua throws SQLException) | Isi / query |
|---|---|
| `List<Fakultas> findAll()` | `SELECT fakultas_id, nama FROM fakultas ORDER BY fakultas_id` |
| `int insert(Fakultas f)` | `INSERT INTO fakultas (nama) VALUES (?)` |
| `int update(Fakultas f)` | `UPDATE fakultas SET nama = ? WHERE fakultas_id = ?` |
| `int delete(int fakultasId)` | `DELETE FROM fakultas WHERE fakultas_id = ?` |


### 3) ViewModel `FakultasViewModel` extends BaseViewModel

| Anggota | Isi |
|---|---|
| `private final FakultasDAO dao = new FakultasDAO();` | Satu-satunya akses ke database. |
| `private List<Fakultas> items = new ArrayList<>();` | Data yang sedang ditampilkan. Getter: `List<Fakultas> getItems()`. |
| `void load()` | Panggil `dao.findAll()`, isi `items`, lalu `firePropertyChange("items", null, items)`. SQLException: `setMessage(DialogUtil.translateSql(e, ""), true)`. |
| `boolean save(String nama)` | Validasi, buat objek model, `dao.insert(...)`. Berhasil: `setMessage("Data berhasil disimpan.", false)`, `load()`, return true. |
| `boolean update(String fakultasId, String nama)` | Validasi, `dao.update(...)`. Jika baris yang berubah = 0: "Data tidak ditemukan." Berhasil: "Data berhasil diubah.". |
| `boolean delete(String fakultasId)` | `dao.delete(...)`. Jika 0 baris: "Data tidak ditemukan." Berhasil: "Data berhasil dihapus.". SQLException: `DialogUtil.translateSql(e, "Fakultas masih punya program studi, hapus prodi-nya dulu.")`. |


### Aturan validasi dan pesan

| Aturan | Pesan (setMessage, error = true) |
|---|---|
| nama kosong | "Nama fakultas wajib diisi." |
| nama lebih dari 100 karakter | "Nama fakultas maksimal 100 karakter." |
| `fakultasId` bukan angka (update/delete) | "ID fakultas harus berupa angka." |


### 4) View `FakultasPanel` extends JPanel

| Variabel | Tipe | Fungsi |
|---|---|---|
| `txtId` | JTextField (nonaktif) | Menampilkan ID baris terpilih; kosong saat tambah. |
| `txtNama` | JTextField | Nama fakultas. |
| `tableModel` | DefaultTableModel | Model tabel; kolom sesuai tabel data. Sel tabel tidak bisa diedit. |
| `tblData` | JTable (dalam JScrollPane) | Klik baris: isi semua field form dari baris itu. |
| `btnTambah` `btnUbah` `btnHapus` `btnBersihkan` | JButton | Tambah memanggil `vm.save(...)`, Ubah `vm.update(...)`, Hapus meminta `DialogUtil.confirm` lalu `vm.delete(...)`, Bersihkan mengosongkan form. |
| `lblStatus` | JLabel | Menampilkan `vm.getMessage()`; teks merah jika `vm.isError()`, hijau jika tidak. |


### Uji sebelum commit

1. Tambah "Fakultas Dummy", ubah namanya, hapus (berhasil).
2. Hapus fakultas id 1 (punya prodi) → pesan ramah, bukan stack trace.
3. Tambah dengan nama kosong → pesan wajib diisi.


## A4. Program Studi

**Urutan:** Menunggu Fakultas (FK). Model → DAO → ViewModel → Panel

**Tabel database:** `prodi(prodi_id PK auto, fakultas_id FK, nama_prodi NOT NULL)`


### 1) Model `Prodi` (package siakad.model)

| Field (private) | Tipe | Keterangan |
|---|---|---|
| `prodiId` | int |  |
| `fakultasId` | int | FK ke fakultas. |
| `namaProdi` | String | Maks 100. |
| `namaFakultas` | String | Hanya untuk tampilan (hasil JOIN), tidak disimpan. |


### 2) DAO `ProdiDAO` (package siakad.dao)

| Method (semua throws SQLException) | Isi / query |
|---|---|
| `List<Prodi> findAll()` | `SELECT p.prodi_id, p.fakultas_id, p.nama_prodi, f.nama AS nama_fakultas FROM prodi p JOIN fakultas f ON p.fakultas_id = f.fakultas_id ORDER BY p.prodi_id` |
| `int insert(Prodi p)` / `update` / `delete(int)` | Insert 2 kolom (`fakultas_id`, `nama_prodi`); update dengan `WHERE prodi_id = ?`; delete dengan `WHERE prodi_id = ?`. |
| `List<ComboItem> findFakultasOptions()` | `SELECT fakultas_id, nama FROM fakultas`; id = fakultas_id sebagai String. |


### 3) ViewModel `ProdiViewModel` extends BaseViewModel

| Anggota | Isi |
|---|---|
| `private final ProdiDAO dao = new ProdiDAO();` | Satu-satunya akses ke database. |
| `private List<Prodi> items = new ArrayList<>();` | Data yang sedang ditampilkan. Getter: `List<Prodi> getItems()`. |
| `void load()` | Panggil `dao.findAll()`, isi `items`, lalu `firePropertyChange("items", null, items)`. SQLException: `setMessage(DialogUtil.translateSql(e, ""), true)`. |
| `boolean save(String namaProdi, String fakultasId)` | Validasi, buat objek model, `dao.insert(...)`. Berhasil: `setMessage("Data berhasil disimpan.", false)`, `load()`, return true. |
| `boolean update(String prodiId, String namaProdi, String fakultasId)` | Validasi, `dao.update(...)`. Jika baris yang berubah = 0: "Data tidak ditemukan." Berhasil: "Data berhasil diubah.". |
| `boolean delete(String prodiId)` | `dao.delete(...)`. Jika 0 baris: "Data tidak ditemukan." Berhasil: "Data berhasil dihapus.". SQLException: `DialogUtil.translateSql(e, "Prodi masih dipakai mahasiswa.")`. |
| `List<ComboItem> getFakultasOptions()` | Dari `dao.findFakultasOptions()` (dipanggil di constructor Panel). |


### Aturan validasi dan pesan

| Aturan | Pesan (setMessage, error = true) |
|---|---|
| namaProdi kosong | "Nama program studi wajib diisi." |
| fakultas belum dipilih (id kosong) | "Fakultas wajib dipilih." |


### 4) View `ProdiPanel` extends JPanel

| Variabel | Tipe | Fungsi |
|---|---|---|
| `txtId` | JTextField (nonaktif) | ID prodi. |
| `txtNamaProdi` | JTextField | Nama prodi. |
| `cmbFakultas` | JComboBox<ComboItem> | Isi dari `vm.getFakultasOptions()`. |
| `tableModel` | DefaultTableModel | Model tabel; kolom sesuai tabel data. Sel tabel tidak bisa diedit. |
| `tblData` | JTable (dalam JScrollPane) | Klik baris: isi semua field form dari baris itu. |
| `btnTambah` `btnUbah` `btnHapus` `btnBersihkan` | JButton | Tambah memanggil `vm.save(...)`, Ubah `vm.update(...)`, Hapus meminta `DialogUtil.confirm` lalu `vm.delete(...)`, Bersihkan mengosongkan form. |
| `lblStatus` | JLabel | Menampilkan `vm.getMessage()`; teks merah jika `vm.isError()`, hijau jika tidak. |


### Uji sebelum commit

1. Tambah prodi dengan fakultas dari combo; kolom "Fakultas" di tabel menampilkan nama, bukan angka.
2. Hapus prodi 1 (dipakai mahasiswa) → pesan ramah.


## A5. Periode Kuliah (dengan periode aktif)

**Urutan:** Model → DAO (termasuk transaksi setAktif) → ViewModel → Panel

**Tabel database:** `periode(periode_id PK auto, tahun_ajaran, semester, reg_mulai, reg_selesai, aktif)`; unik (tahun_ajaran, semester)


### 1) Model `Periode` (package siakad.model)

| Field (private) | Tipe | Keterangan |
|---|---|---|
| `periodeId` | int |  |
| `tahunAjaran` | String | Format `2026-2027`. |
| `semester` | int | 1 ganjil, 2 genap, 3 pendek. |
| `regMulai` | LocalDateTime | Boleh null. |
| `regSelesai` | LocalDateTime | Boleh null. |
| `aktif` | boolean | Dipetakan dari kolom TINYINT. |


### 2) DAO `PeriodeDAO` (package siakad.dao)

| Method (semua throws SQLException) | Isi / query |
|---|---|
| `List<Periode> findAll()` | Urut `tahun_ajaran DESC, semester DESC`. `aktif` dibaca dengan `rs.getInt("aktif") == 1`. |
| `Periode findAktif()` | `... WHERE aktif = 1`; null jika tidak ada. |
| `int insert` / `update` / `delete(int periodeId)` | Insert dengan `aktif` selalu 0 (aktif hanya lewat `setAktif`). Timestamp memakai `Timestamp.valueOf(LocalDateTime)`, null → `setNull(idx, Types.TIMESTAMP)`. |
| `void setAktif(int periodeId)` | **Transaksi:** `conn.setAutoCommit(false)`; `UPDATE periode SET aktif = 0`; `UPDATE periode SET aktif = 1 WHERE periode_id = ?`; jika baris berubah = 0 → `rollback` dan lempar `SQLException("Periode tidak ditemukan.")`; selain itu `commit`. `catch` → `rollback`; `finally` → `setAutoCommit(true)`. |


### 3) ViewModel `PeriodeViewModel` extends BaseViewModel

| Anggota | Isi |
|---|---|
| `private final PeriodeDAO dao = new PeriodeDAO();` | Satu-satunya akses ke database. |
| `private List<Periode> items = new ArrayList<>();` | Data yang sedang ditampilkan. Getter: `List<Periode> getItems()`. |
| `void load()` | Panggil `dao.findAll()`, isi `items`, lalu `firePropertyChange("items", null, items)`. SQLException: `setMessage(DialogUtil.translateSql(e, ""), true)`. |
| `boolean save(String tahunAjaran, String semester, String regMulai, String regSelesai)` | Validasi, buat objek model, `dao.insert(...)`. Berhasil: `setMessage("Data berhasil disimpan.", false)`, `load()`, return true. |
| `boolean update(String periodeId, String tahunAjaran, String semester, String regMulai, String regSelesai)` | Validasi, `dao.update(...)`. Jika baris yang berubah = 0: "Data tidak ditemukan." Berhasil: "Data berhasil diubah.". |
| `boolean delete(String periodeId)` | `dao.delete(...)`. Jika 0 baris: "Data tidak ditemukan." Berhasil: "Data berhasil dihapus.". SQLException: `DialogUtil.translateSql(e, "Periode masih dipakai kelas, KST, atau tagihan.")`. |
| `boolean jadikanAktif(String periodeId)` | Memanggil `dao.setAktif`; pesan sukses "Periode aktif diubah.". |


### Aturan validasi dan pesan

| Aturan | Pesan (setMessage, error = true) |
|---|---|
| tahunAjaran tidak cocok `\d{4}-\d{4}` atau tahun kedua bukan tahun pertama + 1 | "Tahun ajaran harus berformat 2026-2027." |
| semester bukan 1, 2, atau 3 | "Semester harus 1, 2, atau 3." |
| regMulai/regSelesai diisi tetapi format salah | "Masa registrasi harus berformat yyyy-MM-dd HH:mm." |
| regSelesai sebelum regMulai | "Akhir registrasi harus setelah awal registrasi." |
| duplikat (tahun, semester) → SQLState 23000 | Lewat `translateSql`: "... Periode dengan tahun ajaran dan semester sama sudah ada." |


### 4) View `PeriodePanel` extends JPanel

| Variabel | Tipe | Fungsi |
|---|---|---|
| `txtId` | JTextField (nonaktif) |  |
| `txtTahunAjaran` | JTextField | Contoh 2026-2027. |
| `cmbSemester` | JComboBox<String> | "1", "2", "3". |
| `txtRegMulai`, `txtRegSelesai` | JTextField | Format yyyy-MM-dd HH:mm, boleh kosong. |
| `btnJadikanAktif` | JButton | Memanggil `vm.jadikanAktif(txtId.getText())`. Kolom "Aktif" di tabel menampilkan "Ya" atau kosong. |
| `tableModel` | DefaultTableModel | Model tabel; kolom sesuai tabel data. Sel tabel tidak bisa diedit. |
| `tblData` | JTable (dalam JScrollPane) | Klik baris: isi semua field form dari baris itu. |
| `btnTambah` `btnUbah` `btnHapus` `btnBersihkan` | JButton | Tambah memanggil `vm.save(...)`, Ubah `vm.update(...)`, Hapus meminta `DialogUtil.confirm` lalu `vm.delete(...)`, Bersihkan mengosongkan form. |
| `lblStatus` | JLabel | Menampilkan `vm.getMessage()`; teks merah jika `vm.isError()`, hijau jika tidak. |


### Uji sebelum commit

1. Jadikan periode 2 aktif → periode 3 otomatis tidak aktif; selalu tepat satu baris aktif.
2. Simulasikan kegagalan (ID tidak ada) → tidak ada periode yang kehilangan status aktif (bukti rollback).
3. Tahun "2026-2028" ditolak.


## A6. Ruang

**Urutan:** Model → DAO → ViewModel → Panel

**Tabel database:** `ruang(kode_ruang PK varchar(10), kapasitas)`


### 1) Model `Ruang` (package siakad.model)

| Field (private) | Tipe | Keterangan |
|---|---|---|
| `kodeRuang` | String | PK, bukan auto-increment; maks 10 karakter, simpan huruf besar (`toUpperCase()`). |
| `kapasitas` | int | Lebih dari 0. |


### 2) DAO `RuangDAO` (package siakad.dao)

| Method (semua throws SQLException) | Isi / query |
|---|---|
| `List<Ruang> findAll()` | `SELECT kode_ruang, kapasitas FROM ruang ORDER BY kode_ruang` |
| `int insert(Ruang r)` | Duplikat kode → SQLState 23000. |
| `int update(Ruang r)` | Hanya `kapasitas` yang diubah: `UPDATE ruang SET kapasitas = ? WHERE kode_ruang = ?`. |
| `int delete(String kodeRuang)` |  |


### 3) ViewModel `RuangViewModel` extends BaseViewModel

| Anggota | Isi |
|---|---|
| `private final RuangDAO dao = new RuangDAO();` | Satu-satunya akses ke database. |
| `private List<Ruang> items = new ArrayList<>();` | Data yang sedang ditampilkan. Getter: `List<Ruang> getItems()`. |
| `void load()` | Panggil `dao.findAll()`, isi `items`, lalu `firePropertyChange("items", null, items)`. SQLException: `setMessage(DialogUtil.translateSql(e, ""), true)`. |
| `boolean save(String kodeRuang, String kapasitas)` | Validasi, buat objek model, `dao.insert(...)`. Berhasil: `setMessage("Data berhasil disimpan.", false)`, `load()`, return true. |
| `boolean update(String kodeRuang, String kapasitas)` | Validasi, `dao.update(...)`. Jika baris yang berubah = 0: "Data tidak ditemukan." Berhasil: "Data berhasil diubah.". |
| `boolean delete(String kodeRuang)` | `dao.delete(...)`. Jika 0 baris: "Data tidak ditemukan." Berhasil: "Data berhasil dihapus.". SQLException: `DialogUtil.translateSql(e, "Ruang masih dipakai jadwal kuliah.")`. |


### Aturan validasi dan pesan

| Aturan | Pesan (setMessage, error = true) |
|---|---|
| kodeRuang kosong atau lebih dari 10 karakter | "Kode ruang wajib diisi (maksimal 10 karakter)." |
| kapasitas bukan angka atau kurang dari 1 | "Kapasitas harus lebih dari 0." |


### 4) View `RuangPanel` extends JPanel

| Variabel | Tipe | Fungsi |
|---|---|---|
| `txtKodeRuang` | JTextField | Nonaktif saat mode ubah (kode tidak boleh diubah). |
| `txtKapasitas` | JTextField | Angka. |
| `tableModel` | DefaultTableModel | Model tabel; kolom sesuai tabel data. Sel tabel tidak bisa diedit. |
| `tblData` | JTable (dalam JScrollPane) | Klik baris: isi semua field form dari baris itu. |
| `btnTambah` `btnUbah` `btnHapus` `btnBersihkan` | JButton | Tambah memanggil `vm.save(...)`, Ubah `vm.update(...)`, Hapus meminta `DialogUtil.confirm` lalu `vm.delete(...)`, Bersihkan mengosongkan form. |
| `lblStatus` | JLabel | Menampilkan `vm.getMessage()`; teks merah jika `vm.isError()`, hijau jika tidak. |


### Uji sebelum commit

1. Tambah FTI999 kapasitas 30, ubah ke 35, hapus.
2. Tambah kode yang sudah ada → pesan duplikat ramah.
3. Hapus FTI455 (dipakai kelas) → pesan ramah.


## A7. Pengelolaan Akun (UserPanel)

**Urutan:** Memakai User dan UserDAO dari A2 → UserViewModel → UserPanel. Butuh: Login selesai

**Tabel database:** `users`


### 2) DAO `UserDAO` (package siakad.dao)

| Method (semua throws SQLException) | Isi / query |
|---|---|
| (sudah dibuat di A2) | `findAll`, `insert`, `update`, `updatePassword`, `delete`, `findMahasiswaOptions`, `findDosenOptions`. |


### 3) ViewModel `UserViewModel` extends BaseViewModel

| Anggota | Isi |
|---|---|
| `private final UserDAO dao = new UserDAO();` | Satu-satunya akses ke database. |
| `private List<User> items = new ArrayList<>();` | Data yang sedang ditampilkan. Getter: `List<User> getItems()`. |
| `void load()` | Panggil `dao.findAll()`, isi `items`, lalu `firePropertyChange("items", null, items)`. SQLException: `setMessage(DialogUtil.translateSql(e, ""), true)`. |
| `boolean save(String username, String password, String role, String nim, String kodeDosen)` | Validasi, buat objek model, `dao.insert(...)`. Berhasil: `setMessage("Data berhasil disimpan.", false)`, `load()`, return true. |
| `boolean update(String userId, String username, String role, String nim, String kodeDosen)` | Validasi, `dao.update(...)`. Jika baris yang berubah = 0: "Data tidak ditemukan." Berhasil: "Data berhasil diubah.". |
| `boolean delete(String userId)` | `dao.delete(...)`. Jika 0 baris: "Data tidak ditemukan." Berhasil: "Data berhasil dihapus.". SQLException: `DialogUtil.translateSql(e, "Akun tidak dapat dihapus.")`. |
| `boolean resetPassword(String userId, String passwordBaru)` | Validasi panjang, `PasswordUtil.hash`, `dao.updatePassword`. |
| `getMahasiswaOptions()` / `getDosenOptions()` | Untuk combo. |


### Aturan validasi dan pesan

| Aturan | Pesan (setMessage, error = true) |
|---|---|
| username kosong atau kurang dari 3 / lebih dari 50 karakter | "Username harus 3 sampai 50 karakter." |
| password kurang dari 6 karakter (save dan reset) | "Password minimal 6 karakter." |
| role bukan salah satu dari tiga nilai | "Role tidak valid." |
| role mahasiswa tanpa nim | "NIM wajib dipilih untuk role mahasiswa." |
| role dosen tanpa kode dosen | "Dosen wajib dipilih untuk role dosen." |
| role admin tetapi nim atau kode dosen diisi | Abaikan keduanya dan simpan sebagai null. |
| hapus akun yang sedang login (`id == Session.getUserId()`) | "Akun yang sedang dipakai tidak dapat dihapus." |


### 4) View `UserPanel` extends JPanel

| Variabel | Tipe | Fungsi |
|---|---|---|
| `txtId` | JTextField (nonaktif) |  |
| `txtUsername` | JTextField |  |
| `pwdPassword` | JPasswordField | Hanya dipakai saat tambah dan reset; tidak pernah diisi dari tabel. |
| `cmbRole` | JComboBox<String> | admin, dosen, mahasiswa. Mengubah role mengaktifkan/menonaktifkan `cmbNim` dan `cmbKodeDosen`. |
| `cmbNim` | JComboBox<ComboItem> | Aktif jika role mahasiswa. |
| `cmbKodeDosen` | JComboBox<ComboItem> | Aktif jika role dosen. |
| `btnResetPassword` | JButton | Memanggil `vm.resetPassword`. |
| `tableModel` | DefaultTableModel | Model tabel; kolom sesuai tabel data. Sel tabel tidak bisa diedit. |
| `tblData` | JTable (dalam JScrollPane) | Klik baris: isi semua field form dari baris itu. |
| `btnTambah` `btnUbah` `btnHapus` `btnBersihkan` | JButton | Tambah memanggil `vm.save(...)`, Ubah `vm.update(...)`, Hapus meminta `DialogUtil.confirm` lalu `vm.delete(...)`, Bersihkan mengosongkan form. |
| `lblStatus` | JLabel | Menampilkan `vm.getMessage()`; teks merah jika `vm.isError()`, hijau jika tidak. |

- Kolom tabel tidak menampilkan password hash.


### Uji sebelum commit

1. Tambah akun mahasiswa untuk Budi Dummy, logout, login dengan akun itu.
2. Tambah akun role mahasiswa tanpa memilih nim → ditolak.
3. Cek di phpMyAdmin bahwa kolom `password_hash` berformat `pbkdf2$65536$...`.


## A8. Portal Mahasiswa (tambahan; kerjakan setelah semua fitur wajib A-C selesai, Gate 3)

**Tujuan:** mahasiswa melihat KST, jadwal, tugas, dan nilai miliknya, dan mengumpulkan tugas. Semua query ada di `PortalDAO` milik A sendiri; tidak bergantung pada kode B atau C. NIM selalu dari `Session.getNim()`, **bukan** dari input.

| Method `PortalDAO` | Isi |
|---|---|
| `List<String[]> findKst(String nim)` | Kolom: [tahunAjaran, semester, kodeMk, namaMk, sks, hurufKelas, namaDosen, hari, jam, ruang, nilaiHuruf]. JOIN krs, kelas, matakuliah, dosen, periode; `WHERE krs.nim = ?`; urut periode terbaru. |
| `List<String[]> findTugas(String nim)` | Kolom: [tugasId, kodeMk, namaMk, judul, batasKumpul, status, nilaiTugas]. Tugas dari kelas yang diikuti `nim` (JOIN krs ke tugas lewat `kelas_id`); `status` "Sudah" jika ada baris `pengumpulan_tugas`, selain itu "Belum" (LEFT JOIN). |
| `int kumpulkanTugas(String nim, int tugasId, String jawaban)` | Cari `krs_id` milik `nim` pada kelas tugas itu; tidak ada → lempar `IllegalStateException("Anda bukan peserta kelas ini.")`. Jika sekarang melewati `batas_kumpul` → `IllegalStateException("Batas pengumpulan sudah lewat.")`. Simpan dengan `INSERT ... ON DUPLICATE KEY UPDATE jawaban = VALUES(jawaban), tgl_kumpul = NOW()` (kumpul ulang boleh sebelum batas). |

| Anggota | Isi |
|---|---|
| `PortalMahasiswaViewModel` | `loadKst()`, `loadTugas()`, `boolean kumpulkan(String tugasIdText, String jawaban)`. Jawaban kosong → "Jawaban wajib diisi.". |
| `PortalMahasiswaPanel` | `JTabbedPane tabPortal` dengan tab "KST" (`tblKst`), "Tugas" (`tblTugas`, `txaJawaban`, `btnKumpulkan`), dan "Nilai" (memakai data KST, kolom nilai). |


### Uji

1. Login `mhs672099001`: hanya KST milik Siti yang tampil.
2. Kumpulkan tugas 2 → baris baru di `pengumpulan_tugas`; kumpul ulang memperbarui jawaban.
3. Tugas yang batasnya sudah lewat ditolak.


## A9. Dokumentasi dan integrasi

- `README.md`: prasyarat (JDK, XAMPP), cara impor `siasat_db_v2.sql`, cara mengubah koneksi, cara menjalankan (main class `siakad.app.Main`), akun contoh.
- ERD final: phpMyAdmin → siasat_db → Designer → Export schema (PNG/PDF).
- Kompilasi screenshot dari B dan C, tabel pembagian kerja, dan paket zip akhir (Clean dulu).
- Review pemisahan lapisan menjelang Rabu: cari `import javax.swing` di folder `dao` dan `viewmodel`, cari string `SELECT` di folder `view`. Keduanya harus nol.
