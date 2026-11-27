# Kozzy Desktop

Aplikasi Desktop Sistem Manajemen & Pemesanan Kos Bulanan **Kozzy** berbasis **Java Swing (PBO)** dengan pola **MVC + DAO**, disinkronkan penuh dengan **Kozzy Web (PHP)** dan skema database **9 tabel / 40 kamar** (`kozzy_db.sql`).

---

## Fitur Utama (Selaras dengan Kozzy Web PHP)

- **Hero Showcase Beranda**: Carousel 4 foto gedung & kamar dengan kontrol slide, statistik ketersediaan kamar real-time (`35 dari 40 kamar siap huni`), dan widget kontak WhatsApp pengelola (`0896-6132-7050`).
- **Katalog 40 Kamar (`A-01..A-20` Putra, `B-01..B-20` Putri)**: Filter tipe (`Semua`, `Putra`, `Putri`), filter status tersedia, pengurutan (`Nomor kamar`, `Termurah`, `Termahal`), pencarian cepat, badge tingkat kamar (`VIP`, `Deluxe`, `Standar`, `Ekonomi`), serta preload thumbnail di latar belakang.
- **Pendaftaran 3 Bagian & Profil Lengkap**: Data akun, data diri (`jenis_kelamin`, `asal_daerah`, `status_penghuni`, `instansi`), data wali (`nama_wali`, `no_hp_wali`), ubah data diri, dan ubah password.
- **Booking & Pembayaran**: Validasi kelengkapan data diri & kesesuaian jenis kelamin terhadap tipe kos, durasi fleksibel **1–24 bulan**, kategori pembayaran **Transfer Bank**, **E-Wallet**, dan **QRIS** (`assets/qris.jpeg`), serta unggah bukti transfer (maks. 2 MB).
- **Sewa Saya (`Sewaku`)**: Stepper 3 tahap (`Diajukan` → `Diverifikasi` → `Aktif`), batas verifikasi 48 jam (`expired`), pembatalan pengajuan (`cancelled`), dan pintasan lapor keluhan.
- **Keluhan Penghuni & Admin**: Penghuni dengan sewa berjalan dapat mengirim laporan kerusakan beserta foto opsional; Admin dapat memperbarui status (`Baru`, `Diproses`, `Selesai`) dan catatan penanganan.
- **Panel Admin & Kelola Kamar (CRUD)**: Verifikasi pengajuan lengkap dengan data diri/wali & peringatan ketidakcocokan gender, reset password sementara penghuni, serta tambah/edit/hapus kamar dengan 16 pilihan fasilitas.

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
│   ├── utils/                  # ImageHelper (cache, preload async, validasi upload)
│   └── views/                  # MainFrame, SidebarPanel, BerandaPanel, KamarPanel, BookingDialog, SewakuPanel, KeluhanPanel, ProfilPanel, LoginPanel, AdminPanel, AdminKamarPanel, AdminKeluhanPanel
├── compile.bat
├── run.bat
└── README.md
```

---

## Cara Menjalankan

1. Jalankan `compile.bat` untuk mengompilasi ke `bin/`.
2. Jalankan `run.bat` untuk membuka aplikasi.
3. Opsional: Impor `database/kozzy_db.sql` ke MySQL (`kozzy_db`) di XAMPP. Jika MySQL belum aktif, aplikasi berjalan dengan data cadangan offline yang identik.
