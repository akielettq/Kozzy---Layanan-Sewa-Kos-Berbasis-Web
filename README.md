# Kozzy Desktop

![Java](https://img.shields.io/badge/Java-Swing%20(PBO)-orange)
![Look & Feel](https://img.shields.io/badge/UI-FlatLaf%203.5.4-blue)
![Architecture](https://img.shields.io/badge/Architecture-MVC%20%2B%20DAO-purple)
![Database](https://img.shields.io/badge/Database-MySQL%209%20Tabel%20%2F%20Offline%20Fallback-green)

Aplikasi Desktop Sistem Manajemen & Pemesanan Kos Bulanan **Kozzy** berbasis **Java Swing (PBO)** dengan pola **MVC + DAO**, disinkronkan penuh dengan **Kozzy Web (PHP)** dan skema database **9 tabel / 40 kamar** (`kozzy_db.sql`).

---

## Tentang Aplikasi

**Kozzy Desktop** adalah solusi desktop terpadu untuk pengelolaan kos bulanan Putra dan Putri. Aplikasi ini menghubungkan kebutuhan **pencari/penghuni kos** (mencari kamar, memesan secara online, mengunggah bukti bayar, memantau status sewa, dan melaporkan keluhan) dengan **admin/pengelola kos** (memverifikasi pengajuan sewa, mengelola data kamar & fasilitas, mereset password penghuni, serta menangani keluhan).

Selain terhubung langsung ke database **MySQL** (`kozzy_db`) yang sama dengan versi **Kozzy Web (PHP)**, aplikasi ini juga dilengkapi mekanisme **Offline Fallback** (*in-memory*) sehingga tetap dapat dijalankan dan diuji secara penuh meskipun layanan MySQL di XAMPP belum diaktifkan.

---

## Fitur Utama (Selaras dengan Kozzy Web PHP)

### Fitur Pencari & Penghuni
- **Hero Showcase Beranda:** Carousel 4 foto gedung & kamar (`utama.jpg`, `samping.jpg`, `putra.jpg`, `putri.jpg`) dengan kontrol slide otomatis & manual, statistik ketersediaan kamar *real-time* (kondisi awal `35 dari 40 kamar siap huni`), serta widget kontak WhatsApp pengelola (`0896-6132-7050`).
- **Katalog 40 Kamar (`A-01..A-20` Putra, `B-01..B-20` Putri):** Filter tipe (`Semua`, `Putra`, `Putri`), filter status tersedia, pengurutan (`Nomor kamar`, `Termurah`, `Termahal`), pencarian cepat, badge tingkat kamar (`VIP`, `Deluxe`, `Standar`, `Ekonomi`), dialog detail fasilitas, serta *preload* thumbnail di latar belakang agar navigasi tetap mulus.
- **Pendaftaran 3 Bagian & Profil Lengkap:**
  - Registrasi terstruktur: **Data Akun**, **Data Diri** (`jenis_kelamin`, `asal_daerah`, `status_penghuni`, `instansi`), dan **Data Wali** (`nama_wali`, `no_hp_wali`).
  - Halaman Profil dilengkapi statistik transaksi, fitur ubah data diri & wali, serta ubah password.
- **Booking & Pembayaran:** Validasi kelengkapan data diri & kesesuaian jenis kelamin terhadap tipe kos, durasi fleksibel **1–24 bulan**, kategori pembayaran **Transfer Bank**, **E-Wallet**, dan **QRIS** (`assets/qris.jpeg`), tombol salin nomor rekening/VA, serta unggah bukti transfer (maks. 2 MB).
- **Sewa Saya (`Sewaku`):** *Stepper* 3 tahap (`Diajukan` → `Diverifikasi` → `Aktif`), batas verifikasi 48 jam (`expired`), pembatalan pengajuan (`cancelled`), dan pintasan langsung untuk lapor keluhan.
- **Keluhan Penghuni:** Penghuni dengan sewa berjalan dapat mengirim laporan kerusakan berdasarkan kategori, deskripsi, serta foto opsional, lalu memantau progres penanganannya.

### Fitur Admin / Pengelola
- **Panel Admin Utama:** 5 kartu statistik hunian, antrean verifikasi pengajuan lengkap dengan data diri/wali & peringatan ketidakcocokan gender (*mismatch warning*), riwayat keputusan verifikasi, serta fitur **reset password sementara** untuk penghuni yang lupa kata sandi.
- **Kelola Kamar (CRUD):** Tambah, edit, dan hapus data kamar beserta **16 pilihan fasilitas**, dilengkapi penguncian otomatis untuk kamar berstatus `terisi`.
- **Manajemen Keluhan Penghuni:** Filter laporan (`Semua`, `Baru`, `Diproses`, `Selesai`), pembaruan status penanganan, dan catatan balasan untuk penghuni.

---

## Prasyarat & Teknologi

- **Java Development Kit (JDK)** (disarankan JDK 17 atau lebih baru)
- **GUI & Tema:** Java Swing + `flatlaf-3.5.4.jar`
- **Database & Konektor:** MySQL + `mysql-connector-j-8.4.0.jar` *(library sudah tersedia di folder `lib/`)*
- **Opsional:** XAMPP / MySQL Server (untuk mode database aktif)

---

## Cara Instalasi & Menjalankan

### 1. Unduh atau Clone Proyek
```bash
git clone https://github.com/username/kozzy-gui.git
cd kozzy-gui/Kozzy_Desktop
```

### 2. Setup Database MySQL (Opsional)
1. Jalankan layanan **MySQL** pada XAMPP Control Panel.
2. Buka **phpMyAdmin** (`http://localhost/phpmyadmin`), buat database bernama `kozzy_db`, lalu impor file `database/kozzy_db.sql`.
3. Konfigurasi koneksi default pada `src/com/kozzy/config/DatabaseConnection.java` menggunakan host `127.0.0.1:3306`, user `root`, dan password kosong (`""`).

> **Catatan:** Jika MySQL belum aktif, aplikasi tetap dapat dijalankan dan otomatis menggunakan data cadangan offline (`OfflineFallback`) yang identik dengan `kozzy_db.sql`.

### 3. Kompilasi Proyek
Jalankan `compile.bat` untuk mengompilasi seluruh source code ke dalam folder `bin/`:
```bat
compile.bat
```

### 4. Jalankan Aplikasi
Setelah kompilasi berhasil, jalankan `run.bat` untuk membuka aplikasi:
```bat
run.bat
```
Atau jalankan langsung melalui terminal dari direktori `Kozzy_Desktop`:
```bat
java -cp "bin;lib/*" com.kozzy.Main
```

---

## Akun Demo Bawaan

Akun berikut tersedia di `kozzy_db.sql` maupun mode *Offline Fallback* untuk langsung menguji aplikasi:

| Peran | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@kozzy.id` | `admin123` |
| **Admin Cadangan** | `pengelola@kozzy.id` | `pengelola123` |
| **Penghuni Putra** | `abiyyu@kozzy.id` | `abiyyu123` |
| **Penghuni Putri** | `farah@kozzy.id` | `123456` |

---

## Struktur Direktori Proyek

```text
Kozzy_Desktop/
├── assets/
│   ├── logo.png, utama.jpg, samping.jpg, putra.jpg, putri.jpg, qris.jpeg
│   ├── kamar/                  # 40 foto kamar (A-01..A-20 & B-01..B-20)
│   └── uploads/
│       ├── bukti/              # Unggahan & sampel bukti pembayaran
│       └── keluhan/            # Unggahan foto laporan keluhan
├── bin/                        # Hasil kompilasi bytecode (.class)
├── database/
│   └── kozzy_db.sql            # Skema & data awal MySQL (9 tabel, 40 kamar)
├── lib/
│   ├── flatlaf-3.5.4.jar
│   └── mysql-connector-j-8.4.0.jar
├── src/com/kozzy/
│   ├── Main.java
│   ├── config/                 # DatabaseConnection, SessionManager, UITheme
│   ├── controllers/            # AuthController, KamarController, BookingController, KeluhanController, AdminController
│   ├── dao/                    # interfaces/ & impl/ (JDBC MySQL + OfflineFallback)
│   ├── models/                 # Pengguna, Admin, Pencari, Kamar, Fasilitas, MetodePembayaran, Booking, BuktiPembayaran, RiwayatVerifikasi, Keluhan
│   ├── services/               # AuthService, BookingService, SessionManager
│   ├── utils/                  # ImageHelper (cache, preload async, validasi upload)
│   └── views/                  # MainFrame, SidebarPanel, BerandaPanel, KamarPanel, BookingDialog, SewakuPanel, KeluhanPanel, ProfilPanel, LoginPanel, AdminPanel, AdminKamarPanel, AdminKeluhanPanel
├── compile.bat
├── run.bat
└── README.md
```
