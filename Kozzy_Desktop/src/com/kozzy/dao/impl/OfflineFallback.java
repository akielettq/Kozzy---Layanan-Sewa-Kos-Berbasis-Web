package com.kozzy.dao.impl;

import com.kozzy.models.*;
import com.kozzy.utils.ImageHelper;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.*;

/**
 * OfflineFallback: Penyedia data cadangan in-memory yang identik dengan database Kozzy_PHP (kozzy_db.sql)
 * saat layanan MySQL di XAMPP belum aktif.
 */
public class OfflineFallback {
    private static OfflineFallback instance;

    private final List<Pengguna> users = new ArrayList<>();
    private final List<Fasilitas> masterFasilitas = new ArrayList<>();
    private final List<Kamar> rooms = new ArrayList<>();
    private final List<MetodePembayaran> methods = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();
    private final List<RiwayatVerifikasi> history = new ArrayList<>();
    private final List<Keluhan> keluhanList = new ArrayList<>();

    private int nextKeluhanId = 4;
    private int nextVerifId = 15;

    public static synchronized OfflineFallback getInstance() {
        if (instance == null) {
            instance = new OfflineFallback();
        }
        return instance;
    }

    private OfflineFallback() {
        initDefaultData();
        updateExpiredRooms();
    }

    private void initDefaultData() {
        // 1. Pengguna (13 akun sesuai kozzy_db.sql)
        users.add(new Admin(1, "Admin Kozzy (Akiel)", "admin@kozzy.id", "admin123", "089661327050"));
        users.add(new Pencari(2, "Farah Aprelia", "farah@kozzy.id", "123456", "081234567891", "P", "Pekanbaru, Riau", "mahasiswa", "Universitas Riau", "Wali Farah", "082112340002"));
        users.add(new Pencari(3, "Fildza Khusaini", "fildza@kozzy.id", "123456", "081234567892", "P", "Dumai, Riau", "mahasiswa", "Universitas Riau", "Wali Fildza", "082112340003"));
        users.add(new Pencari(4, "Muhammad Abiyyu", "abiyyu@kozzy.id", "abiyyu123", "081234567801", "L", "Bangkinang, Riau", "mahasiswa", "UIN Suska Riau", "Wali Abiyyu", "082112340004"));
        users.add(new Pencari(5, "Rania Syifa", "rania@kozzy.id", "rania123", "081234567802", "P", "Siak Sri Indrapura, Riau", "mahasiswa", "UIN Suska Riau", "Wali Rania", "082112340005"));
        users.add(new Pencari(6, "Ilyas Rahman", "ilyas@kozzy.id", "ilyas123", "081234567803", "L", "Duri, Riau", "mahasiswa", "Politeknik Caltex Riau", "Wali Ilyas", "082112340006"));
        users.add(new Pencari(7, "Najwa Khairunnisa", "najwa@kozzy.id", "najwa123", "081234567804", "P", "Rengat, Riau", "mahasiswa", "Universitas Riau", "Wali Najwa", "082112340007"));
        users.add(new Pencari(8, "Islam Rahmatan", "alam@kozzy.id", "alam123", "081234567805", "L", "Bengkalis, Riau", "mahasiswa", "Universitas Riau", "Wali Islam", "082112340008"));
        users.add(new Pencari(9, "Naurah Rafeylah", "naurah@kozzy.id", "naurah123", "081234567806", "P", "Padang, Sumatera Barat", "mahasiswa", "UIN Suska Riau", "Wali Naurah", "082112340009"));
        users.add(new Pencari(10, "Muhammad Hujjatul", "dihar@kozzy.id", "dihar123", "081234567807", "L", "Medan, Sumatera Utara", "mahasiswa", "Politeknik Caltex Riau", "Wali Hujjatul", "082112340010"));
        users.add(new Admin(11, "Backup Admin", "pengelola@kozzy.id", "pengelola123", "089661327099"));
        users.add(new Pencari(12, "Fakhry Ramdhani", "fakhry@kozzy.id", "fakhry123", "081234567808", "L", "Jambi, Jambi", "mahasiswa", "Universitas Riau", "Wali Fakhry", "082112340012"));
        users.add(new Pencari(13, "Fais Munawwar", "wars@kozzy.id", "fais123", "081234567808", "L", "Pasir Pengaraian, Riau", "mahasiswa", "UIN Suska Riau", "Wali Fais", "082112340013"));

        // 2. 16 Master Fasilitas
        masterFasilitas.add(new Fasilitas(1, "Wi-Fi Cepat 100 Mbps"));
        masterFasilitas.add(new Fasilitas(2, "Kasur Springbed & Bantal"));
        masterFasilitas.add(new Fasilitas(3, "Lemari Pakaian 2 Pintu"));
        masterFasilitas.add(new Fasilitas(4, "AC Dingin 1/2 PK"));
        masterFasilitas.add(new Fasilitas(5, "Meja Belajar & Kursi Kerja"));
        masterFasilitas.add(new Fasilitas(6, "Kamar Mandi Dalam"));
        masterFasilitas.add(new Fasilitas(7, "Water Heater (Pemanas Air)"));
        masterFasilitas.add(new Fasilitas(8, "Dapur Bersama & Kulkas"));
        masterFasilitas.add(new Fasilitas(9, "Area Parkir Motor Beratap"));
        masterFasilitas.add(new Fasilitas(10, "Keamanan CCTV 24 Jam"));
        masterFasilitas.add(new Fasilitas(11, "Kipas Angin"));
        masterFasilitas.add(new Fasilitas(12, "Balkon Pribadi"));
        masterFasilitas.add(new Fasilitas(13, "Mesin Cuci Bersama"));
        masterFasilitas.add(new Fasilitas(14, "Ruang Santai Bersama"));
        masterFasilitas.add(new Fasilitas(15, "Dispenser Air Minum"));
        masterFasilitas.add(new Fasilitas(16, "Meja Rias & Cermin"));

        // 3. 40 Kamar (A-01..A-20 Putra, B-01..B-20 Putri)
        addRoom("A-01", "putra", 850000, "terisi", "2026-11-01", "Kamar lantai 1, dekat area parkiran motor, sirkulasi udara baik.", 1, 2, 3, 4, 9, 10);
        addRoom("A-02", "putra", 950000, "terisi", "2027-02-15", "Kamar lantai 1 menghadap halaman taman dengan jendela kaca lebar.", 1, 2, 3, 4, 5, 9, 10);
        addRoom("A-03", "putra", 1100000, "terisi", "2026-12-01", "Kamar lantai 2 dengan lemari pakaian besar dan meja belajar ergonomis.", 1, 2, 4, 5, 9, 10);
        addRoom("A-04", "putra", 900000, "terisi", "2026-11-20", "Kamar lantai 2 dengan meja kerja dan rak buku minimalis.", 1, 2, 3, 5, 9, 10);
        addRoom("A-05", "putra", 1200000, "tersedia", null, "Kamar VIP putra lantai 2 dilengkapi pendingin AC dan kamar mandi dalam.", 1, 2, 3, 4, 5, 6, 7, 9, 10);
        addRoom("A-06", "putra", 750000, "tersedia", null, "Kamar hemat lantai 1 dekat lobi utama dengan kipas angin, cocok untuk mahasiswa.", 1, 2, 3, 9, 10, 11, 15);
        addRoom("A-07", "putra", 750000, "tersedia", null, "Kamar hemat lantai 1 dekat dapur bersama dengan kipas angin, cocok untuk mahasiswa.", 1, 2, 3, 9, 10, 11, 15);
        addRoom("A-08", "putra", 800000, "tersedia", null, "Kamar hemat lantai 1 dekat area parkir motor dengan kipas angin, cocok untuk mahasiswa.", 1, 2, 3, 9, 10, 11, 15);
        addRoom("A-09", "putra", 800000, "tersedia", null, "Kamar hemat lantai 1 menghadap taman dalam dengan kipas angin, cocok untuk mahasiswa.", 1, 2, 3, 9, 10, 11, 15);
        addRoom("A-10", "putra", 850000, "tersedia", null, "Kamar hemat lantai 1 dekat tangga dan area jemuran dengan kipas angin dan meja belajar.", 1, 2, 3, 5, 9, 10, 11, 15);
        addRoom("A-11", "putra", 950000, "tersedia", null, "Kamar lantai 2 dekat tangga dengan AC dan meja belajar, nyaman untuk belajar maupun bekerja.", 1, 2, 3, 4, 5, 9, 10, 13);
        addRoom("A-12", "putra", 950000, "tersedia", null, "Kamar lantai 2 menghadap halaman depan dengan AC dan meja belajar, nyaman untuk belajar maupun bekerja.", 1, 2, 3, 4, 5, 9, 10, 13);
        addRoom("A-13", "putra", 1000000, "pemeliharaan", null, "Kamar sedang dalam perbaikan rutin (pengecatan dan servis AC).", 1, 2, 3, 4, 5, 9, 10, 13, 14);
        addRoom("A-14", "putra", 1050000, "tersedia", null, "Kamar lantai 2 di sisi tenang bangunan dengan AC dan meja belajar, nyaman untuk belajar maupun bekerja.", 1, 2, 3, 4, 5, 9, 10, 13, 14);
        addRoom("A-15", "putra", 1100000, "tersedia", null, "Kamar lantai 2 dekat area jemuran dengan AC dan meja belajar, nyaman untuk belajar maupun bekerja.", 1, 2, 3, 4, 5, 9, 10, 13, 14);
        addRoom("A-16", "putra", 1200000, "tersedia", null, "Kamar deluxe lantai 3 di sisi tenang bangunan dengan AC dan kamar mandi dalam.", 1, 2, 3, 4, 5, 6, 9, 10, 14);
        addRoom("A-17", "putra", 1250000, "tersedia", null, "Kamar deluxe lantai 3 menghadap jalan dengan AC dan kamar mandi dalam.", 1, 2, 3, 4, 5, 6, 9, 10, 14);
        addRoom("A-18", "putra", 1350000, "tersedia", null, "Kamar VIP lantai 3 di sudut atas dengan pemandangan taman dengan kamar mandi dalam, water heater, dan balkon pribadi.", 1, 2, 3, 4, 5, 6, 7, 9, 10, 12, 13);
        addRoom("A-19", "putra", 1400000, "tersedia", null, "Kamar VIP lantai 3 dengan pemandangan halaman depan dengan kamar mandi dalam, water heater, dan balkon pribadi.", 1, 2, 3, 4, 5, 6, 7, 9, 10, 12, 13);
        addRoom("A-20", "putra", 1450000, "tersedia", null, "Kamar VIP lantai 3 di pojok atas yang paling tenang dengan kamar mandi dalam, water heater, dan balkon pribadi.", 1, 2, 3, 4, 5, 6, 7, 9, 10, 12, 13);

        addRoom("B-01", "putri", 950000, "tersedia", null, "Kamar lantai 1 dekat lobi utama, aman, nyaman, dan tenang.", 1, 2, 3, 4, 8, 10);
        addRoom("B-02", "putri", 1150000, "terisi", "2026-11-15", "Kamar lantai 1 dekat taman dalam dengan suasana asri dan sejuk.", 1, 2, 4, 6, 8, 10);
        addRoom("B-03", "putri", 1050000, "terisi", "2027-01-10", "Kamar lantai 2 dengan meja rias, lemari besar, dan pencahayaan optimal.", 1, 2, 3, 5, 8, 10);
        addRoom("B-04", "putri", 1350000, "pemeliharaan", null, "Kamar sedang dalam pemeliharaan rutin, pengecatan dinding, dan servis AC.", 1, 2, 3, 4, 8, 10);
        addRoom("B-05", "putri", 1250000, "tersedia", null, "Kamar VIP putri lantai 2 dilengkapi kamar mandi dalam dan balkon pribadi.", 1, 2, 3, 4, 5, 6, 7, 8, 10);
        addRoom("B-06", "putri", 750000, "tersedia", null, "Kamar hemat lantai 1 dekat lobi utama dengan kipas angin, cocok untuk mahasiswa.", 1, 2, 3, 9, 10, 11, 15);
        addRoom("B-07", "putri", 750000, "tersedia", null, "Kamar hemat lantai 1 dekat dapur bersama dengan kipas angin, cocok untuk mahasiswa.", 1, 2, 3, 9, 10, 11, 15);
        addRoom("B-08", "putri", 800000, "tersedia", null, "Kamar hemat lantai 1 dekat area parkir motor dengan kipas angin, cocok untuk mahasiswa.", 1, 2, 3, 9, 10, 11, 15);
        addRoom("B-09", "putri", 800000, "tersedia", null, "Kamar hemat lantai 1 menghadap taman dalam dengan kipas angin, cocok untuk mahasiswa.", 1, 2, 3, 9, 10, 11, 15);
        addRoom("B-10", "putri", 850000, "tersedia", null, "Kamar hemat lantai 1 dekat tangga dan area jemuran dengan kipas angin dan meja belajar.", 1, 2, 3, 5, 9, 10, 11, 15);
        addRoom("B-11", "putri", 950000, "tersedia", null, "Kamar lantai 2 dekat tangga dengan AC dan meja belajar, nyaman untuk belajar maupun bekerja.", 1, 2, 3, 4, 5, 9, 10, 13, 16);
        addRoom("B-12", "putri", 950000, "tersedia", null, "Kamar lantai 2 menghadap halaman depan dengan AC dan meja belajar, nyaman untuk belajar maupun bekerja.", 1, 2, 3, 4, 5, 9, 10, 13, 16);
        addRoom("B-13", "putri", 1000000, "tersedia", null, "Kamar lantai 2 dekat ruang santai dengan AC dan meja belajar, nyaman untuk belajar maupun bekerja.", 1, 2, 3, 4, 5, 9, 10, 13, 14, 16);
        addRoom("B-14", "putri", 1050000, "tersedia", null, "Kamar lantai 2 di sisi tenang bangunan dengan AC dan meja belajar, nyaman untuk belajar maupun bekerja.", 1, 2, 3, 4, 5, 9, 10, 13, 14, 16);
        addRoom("B-15", "putri", 1100000, "tersedia", null, "Kamar lantai 2 dekat area jemuran dengan AC dan meja belajar, nyaman untuk belajar maupun bekerja.", 1, 2, 3, 4, 5, 9, 10, 13, 14, 16);
        addRoom("B-16", "putri", 1200000, "tersedia", null, "Kamar deluxe lantai 3 di sisi tenang bangunan dengan AC dan kamar mandi dalam.", 1, 2, 3, 4, 5, 6, 9, 10, 14, 16);
        addRoom("B-17", "putri", 1250000, "tersedia", null, "Kamar deluxe lantai 3 menghadap jalan dengan AC dan kamar mandi dalam.", 1, 2, 3, 4, 5, 6, 9, 10, 14, 16);
        addRoom("B-18", "putri", 1350000, "tersedia", null, "Kamar VIP lantai 3 di sudut atas dengan pemandangan taman dengan kamar mandi dalam, water heater, dan balkon pribadi.", 1, 2, 3, 4, 5, 6, 7, 9, 10, 12, 13, 16);
        addRoom("B-19", "putri", 1400000, "tersedia", null, "Kamar VIP lantai 3 dengan pemandangan halaman depan dengan kamar mandi dalam, water heater, dan balkon pribadi.", 1, 2, 3, 4, 5, 6, 7, 9, 10, 12, 13, 16);
        addRoom("B-20", "putri", 1450000, "tersedia", null, "Kamar VIP lantai 3 di pojok atas yang paling tenang dengan kamar mandi dalam, water heater, dan balkon pribadi.", 1, 2, 3, 4, 5, 6, 7, 9, 10, 12, 13, 16);

        // 4. 10 Metode Pembayaran (sesuai kategori bank/ewallet/qris)
        methods.add(new MetodePembayaran(1, "Transfer BCA", "VA 8899 0812 1111 2223 (a.n. Kozzy)", "bank"));
        methods.add(new MetodePembayaran(2, "QRIS All Payment", "Scan QRIS melalui seluruh aplikasi m-Banking / e-Wallet", "qris"));
        methods.add(new MetodePembayaran(3, "E-Wallet GoPay", "0812-3456-7890 (a.n. Kos Kozzy)", "ewallet"));
        methods.add(new MetodePembayaran(4, "E-Wallet DANA", "0812-3456-7890 (a.n. Kos Kozzy)", "ewallet"));
        methods.add(new MetodePembayaran(5, "E-Wallet OVO", "0812-3456-7890 (a.n. Kos Kozzy)", "ewallet"));
        methods.add(new MetodePembayaran(6, "Transfer Bank Mandiri", "Rekening 108-00-1234567-8 (a.n. Kos Kozzy)", "bank"));
        methods.add(new MetodePembayaran(7, "Transfer Bank BNI", "Rekening 023-8899-771 (a.n. Kos Kozzy)", "bank"));
        methods.add(new MetodePembayaran(8, "Transfer Bank BRI", "Rekening 0012-01-098765-50-1 (a.n. Kos Kozzy)", "bank"));
        methods.add(new MetodePembayaran(9, "Transfer Bank BSI", "Rekening 714-5566-778 (a.n. Kos Kozzy)", "bank"));
        methods.add(new MetodePembayaran(10, "Transfer Bank Riau Kepri Syariah", "Rekening 101-22-33445 (a.n. Kos Kozzy)", "bank"));

        // 5. Data Booking (sesuai kozzy_db.sql)
        addSampleBooking("KZ-0101", "2026-08-01", 3, "approved", null, 4, "A-01", 1, "2026-07-28 10:00:00", "assets/uploads/bukti/bukti_KZ-0101_1722135600.jpg");
        addSampleBooking("KZ-0102", "2026-08-10", 1, "approved", null, 5, "B-01", 2, "2026-08-05 11:30:00", "assets/uploads/bukti/bukti_KZ-0102_1722832200.jpg");
        addSampleBooking("KZ-0103", "2026-08-15", 6, "approved", null, 6, "A-02", 6, "2026-08-12 14:15:00", "assets/uploads/bukti/bukti_KZ-0103_1723446900.png");
        addSampleBooking("KZ-0104", "2026-08-28", 1, "rejected", "Bukti transfer buram/tidak terbaca nomor referensinya.", 7, "B-03", 3, "2026-08-28 09:20:00", "assets/uploads/bukti/bukti_KZ-0104_1724811600.jpg");
        addSampleBooking("KZ-0105", "2026-09-01", 3, "approved", null, 8, "A-03", 4, "2026-09-01 16:45:00", "assets/uploads/bukti/bukti_KZ-0105_1725183900.png");
        addSampleBooking("KZ-0106", "2026-09-08", 1, "rejected", "Nominal transfer tidak sesuai dengan tarif sewa kamar yang dipilih.", 9, "B-01", 7, "2026-09-08 13:10:00", "assets/uploads/bukti/bukti_KZ-0106_1725772200.jpeg");
        addSampleBooking("KZ-0107", "2026-09-27", 1, "approved", null, 10, "A-04", 8, "2026-09-27 10:05:00", "assets/uploads/bukti/bukti_KZ-0107_1727409900.jpg");
        addSampleBooking("KZ-0108", "2026-10-10", 3, "approved", null, 12, "B-03", 9, "2026-10-10 15:40:00", "assets/uploads/bukti/bukti_KZ-0108_1728636000.png");
        addSampleBooking("KZ-0109", "2026-11-26", 1, "pending", null, 4, "A-05", 2, new Timestamp(System.currentTimeMillis() - 3600_000L * 4), "assets/uploads/bukti/bukti_KZ-0109_1729945800.jpg");
        addSampleBooking("KZ-0110", "2026-11-27", 3, "pending", null, 5, "B-05", 10, new Timestamp(System.currentTimeMillis() - 3600_000L * 2), "assets/uploads/bukti/bukti_KZ-0110_1729992000.png");
        addSampleBooking("KZ-0117", "2026-10-07", 1, "approved", null, 3, "B-02", 1, "2026-10-07 09:00:00", "assets/uploads/bukti/bukti_KZ-0117_1728291600.jpg");
        addSampleBooking("KZ-0118", "2026-10-31", 1, "rejected", "Kamu cewe", 2, "A-03", 2, "2026-10-27 21:00:00", "assets/uploads/bukti/bukti_KZ-0118_1729995600.png");
        addSampleBooking("KZ-2E63", "2026-10-30", 1, "rejected", "gatau", 2, "B-01", 1, "2026-10-30 09:21:55", null);

        // 6. Riwayat Verifikasi
        history.add(new RiwayatVerifikasi(14, "rejected", Timestamp.valueOf("2026-10-30 09:23:35"), "gatau", 1, "KZ-2E63", "Admin Kozzy (Akiel)"));
        history.add(new RiwayatVerifikasi(13, "rejected", Timestamp.valueOf("2026-10-30 09:19:44"), "Kamu cewe", 1, "KZ-0118", "Admin Kozzy (Akiel)"));
        history.add(new RiwayatVerifikasi(11, "approved", Timestamp.valueOf("2026-10-07 09:30:00"), "Pengajuan disetujui. Pembayaran via Transfer BCA telah dikonfirmasi.", 1, "KZ-0117", "Admin Kozzy (Akiel)"));
        history.add(new RiwayatVerifikasi(8, "approved", Timestamp.valueOf("2026-10-10 16:30:00"), "Pengajuan disetujui. Pembayaran melalui Bank BSI telah lunas.", 11, "KZ-0108", "Backup Admin"));
        history.add(new RiwayatVerifikasi(3, "approved", Timestamp.valueOf("2026-08-12 15:00:00"), "Pengajuan sewa 6 bulan disetujui. Bukti transfer Bank Mandiri sesuai tarif.", 11, "KZ-0103", "Backup Admin"));
        history.add(new RiwayatVerifikasi(1, "approved", Timestamp.valueOf("2026-07-28 11:00:00"), "Pengajuan disetujui. Pembayaran via Transfer BCA telah dikonfirmasi valid.", 1, "KZ-0101", "Admin Kozzy (Akiel)"));

        // 7. Keluhan Penghuni (3 data sampel dari kozzy_db.sql)
        addSampleKeluhan(1, 6, "A-02", "ac", "AC kamar tidak dingin sejak dua hari lalu, sudah dicoba mode cool 16 derajat.", null, "diproses", "Teknisi dijadwalkan datang hari Senin, mohon kamar dalam keadaan tidak terkunci.", "2026-11-10 09:15:00", "2026-11-11 10:00:00");
        addSampleKeluhan(2, 8, "A-03", "wifi", "Wi-Fi sering putus pada malam hari, terutama di atas jam 9.", null, "baru", null, "2026-11-13 20:40:00", null);
        addSampleKeluhan(3, 12, "B-03", "air", "Keran di kamar mandi bocor dan menetes terus.", null, "selesai", "Keran sudah diganti dan sudah dicek ulang.", "2026-11-03 08:20:00", "2026-11-04 14:30:00");
    }

    private void addRoom(String kode, String tipe, int harga, String status, String terisiHingga, String deskripsi, int... fasIds) {
        Kamar k = new Kamar(kode, tipe, harga, status, terisiHingga != null ? Date.valueOf(terisiHingga) : null, deskripsi);
        List<Integer> idList = new ArrayList<>();
        List<String> nameList = new ArrayList<>();
        for (int fid : fasIds) {
            idList.add(fid);
            for (Fasilitas f : masterFasilitas) {
                if (f.getIdFasilitas() == fid) {
                    nameList.add(f.getNamaFasilitas());
                    break;
                }
            }
        }
        k.setIdFasilitasList(idList);
        k.setFasilitas(nameList);
        rooms.add(k);
    }

    private void addSampleBooking(String id, String tglMulai, int durasi, String status, String alasan,
                                  int idPengguna, String kodeKamar, int idMetode, String createdAt, String fileBukti) {
        addSampleBooking(id, tglMulai, durasi, status, alasan, idPengguna, kodeKamar, idMetode, Timestamp.valueOf(createdAt), fileBukti);
    }

    private void addSampleBooking(String id, String tglMulai, int durasi, String status, String alasan,
                                  int idPengguna, String kodeKamar, int idMetode, Timestamp createdAt, String fileBukti) {
        Booking b = new Booking(id, Date.valueOf(tglMulai), durasi, status, alasan, idPengguna, kodeKamar, idMetode, createdAt);
        b.setFileBukti(fileBukti);
        enrichBooking(b);
        bookings.add(b);
    }

    private void enrichBooking(Booking b) {
        Pengguna u = findUserById(b.getIdPengguna());
        if (u != null) {
            b.setNamaPengguna(u.getNama());
            b.setEmailPengguna(u.getEmail());
            b.setNoTeleponPengguna(u.getNoTelepon());
            b.setJenisKelaminPengguna(u.getJenisKelamin());
            b.setAsalDaerahPengguna(u.getAsalDaerah());
            b.setStatusPenghuniPengguna(u.getStatusPenghuni());
            b.setInstansiPengguna(u.getInstansi());
            b.setNamaWaliPengguna(u.getNamaWali());
            b.setNoHpWaliPengguna(u.getNoHpWali());
        }
        Kamar k = findRawRoomByKode(b.getKodeKamar());
        if (k != null) {
            b.setTipeKamar(k.getTipe());
            b.setHargaKamar(k.getHarga());
            b.setStatusKamar(k.getStatus());
            b.setTerisiHinggaKamar(k.getTerisiHingga());
        }
        MetodePembayaran m = findMethodById(b.getIdMetode());
        if (m != null) {
            b.setNamaMetode(m.getNamaMetode());
            b.setNomorTujuan(m.getNomorTujuan());
        }
        if (b.getCreatedAt() != null) {
            long deadlineMs = b.getCreatedAt().getTime() + 48L * 3600L * 1000L;
            b.setSisaMenitVerifikasi((deadlineMs - System.currentTimeMillis()) / 60000L);
        }
    }

    private void addSampleKeluhan(int id, int idPengguna, String kodeKamar, String kategori, String deskripsi,
                                  String foto, String status, String catatanAdmin, String created, String updated) {
        Keluhan kl = new Keluhan(id, idPengguna, kodeKamar, kategori, deskripsi, foto, status, catatanAdmin,
                Timestamp.valueOf(created), updated != null ? Timestamp.valueOf(updated) : null);
        enrichKeluhan(kl);
        keluhanList.add(kl);
    }

    private void enrichKeluhan(Keluhan kl) {
        Pengguna u = findUserById(kl.getIdPengguna());
        if (u != null) {
            kl.setNamaPenghuni(u.getNama());
            kl.setNoTeleponPenghuni(u.getNoTelepon());
        }
        Kamar k = findRawRoomByKode(kl.getKodeKamar());
        if (k != null) {
            kl.setTipeKamar(k.getTipe());
        }
    }

    // --- Pengguna ---
    public Pengguna findUserByEmail(String email) {
        if (email == null) return null;
        for (Pengguna u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) return u;
        }
        return null;
    }

    public Pengguna findUserById(int idPengguna) {
        for (Pengguna u : users) {
            if (u.getIdPengguna() == idPengguna) return u;
        }
        return null;
    }

    public boolean addUser(Pengguna user) {
        if (user == null || findUserByEmail(user.getEmail()) != null) return false;
        if (user.getIdPengguna() <= 0) {
            user.setIdPengguna(users.size() + 1);
        }
        users.add(user);
        return true;
    }

    public boolean updateDataDiri(Pengguna updated) {
        Pengguna target = findUserById(updated.getIdPengguna());
        if (target == null) return false;
        target.setNoTelepon(updated.getNoTelepon());
        target.setJenisKelamin(updated.getJenisKelamin());
        target.setAsalDaerah(updated.getAsalDaerah());
        target.setStatusPenghuni(updated.getStatusPenghuni());
        target.setInstansi(updated.getInstansi());
        target.setNamaWali(updated.getNamaWali());
        target.setNoHpWali(updated.getNoHpWali());
        return true;
    }

    public boolean updatePassword(int idPengguna, String newPassword) {
        Pengguna target = findUserById(idPengguna);
        if (target == null) return false;
        target.setPassword(newPassword);
        return true;
    }

    public List<Pengguna> getAllPencari() {
        List<Pengguna> res = new ArrayList<>();
        for (Pengguna u : users) {
            if (!u.isAdmin()) res.add(u);
        }
        res.sort(Comparator.comparing(Pengguna::getNama, String.CASE_INSENSITIVE_ORDER));
        return res;
    }

    // --- Kamar & Fasilitas ---
    private Kamar findRawRoomByKode(String kodeKamar) {
        for (Kamar k : rooms) {
            if (k.getKodeKamar().equalsIgnoreCase(kodeKamar)) return k;
        }
        return null;
    }

    public List<Kamar> getAllRooms(String filterTipe) {
        List<Kamar> res = new ArrayList<>();
        boolean checkTipe = (filterTipe != null && !filterTipe.isEmpty() && !filterTipe.equalsIgnoreCase("semua"));
        for (Kamar k : rooms) {
            if (!checkTipe || k.getTipe().equalsIgnoreCase(filterTipe)) {
                syncRoomPendingAndCount(k);
                res.add(k);
            }
        }
        res.sort((a, b) -> {
            int oa = statusOrder(a);
            int ob = statusOrder(b);
            if (oa != ob) return Integer.compare(oa, ob);
            return a.getKodeKamar().compareToIgnoreCase(b.getKodeKamar());
        });
        return res;
    }

    private int statusOrder(Kamar k) {
        if ("terisi".equalsIgnoreCase(k.getStatus())) return 3;
        if ("pemeliharaan".equalsIgnoreCase(k.getStatus())) return 2;
        if (k.isAdaPending()) return 1;
        return 0;
    }

    private void syncRoomPendingAndCount(Kamar k) {
        int jml = 0;
        boolean pending = false;
        int pUser = 0;
        for (Booking b : bookings) {
            if (b.getKodeKamar().equalsIgnoreCase(k.getKodeKamar())) {
                jml++;
                if ("pending".equalsIgnoreCase(b.getStatus())) {
                    pending = true;
                    pUser = b.getIdPengguna();
                }
            }
        }
        k.setJmlBooking(jml);
        k.setAdaPending("tersedia".equalsIgnoreCase(k.getStatus()) && pending);
        k.setPendingUserId(pUser);
    }

    public Kamar getRoomByKode(String kodeKamar) {
        Kamar k = findRawRoomByKode(kodeKamar);
        if (k != null) syncRoomPendingAndCount(k);
        return k;
    }

    public boolean updateRoomStatus(String kodeKamar, String newStatus) {
        Kamar k = findRawRoomByKode(kodeKamar);
        if (k != null) {
            k.setStatus(newStatus.toLowerCase());
            if (!"terisi".equalsIgnoreCase(newStatus)) {
                k.setTerisiHingga(null);
            }
            return true;
        }
        return false;
    }

    public void updateExpiredRooms() {
        LocalDate today = LocalDate.now();
        for (Kamar k : rooms) {
            if ("terisi".equalsIgnoreCase(k.getStatus()) && k.getTerisiHingga() != null
                    && k.getTerisiHingga().toLocalDate().isBefore(today)) {
                k.setStatus("tersedia");
                k.setTerisiHingga(null);
            }
        }
    }

    public List<Fasilitas> getAllFasilitas() {
        return new ArrayList<>(masterFasilitas);
    }

    public String tambahKamar(Kamar kamar, List<Integer> idFasilitasList) {
        if (findRawRoomByKode(kamar.getKodeKamar()) != null) {
            return "Kode kamar " + kamar.getKodeKamar() + " sudah dipakai.";
        }
        applyFasilitasToKamar(kamar, idFasilitasList);
        rooms.add(kamar);
        return null;
    }

    public String ubahKamar(Kamar kamar, List<Integer> idFasilitasList) {
        Kamar existing = findRawRoomByKode(kamar.getKodeKamar());
        if (existing == null) return "Kamar tidak ditemukan.";
        if ("terisi".equalsIgnoreCase(existing.getStatus())) {
            return "Kamar sedang terisi, tidak bisa diubah.";
        }
        existing.setTipe(kamar.getTipe());
        existing.setHarga(kamar.getHarga());
        existing.setStatus(kamar.getStatus());
        existing.setDeskripsi(kamar.getDeskripsi());
        applyFasilitasToKamar(existing, idFasilitasList);
        return null;
    }

    public String hapusKamar(String kodeKamar) {
        Kamar existing = findRawRoomByKode(kodeKamar);
        if (existing == null) return "Kamar tidak ditemukan.";
        if ("terisi".equalsIgnoreCase(existing.getStatus())) return "Kamar sedang terisi penghuni, tidak bisa dihapus.";
        for (Booking b : bookings) {
            if (b.getKodeKamar().equalsIgnoreCase(kodeKamar)) {
                return "Kamar " + kodeKamar + " memiliki riwayat booking sehingga tidak bisa dihapus. Ubah status ke Perbaikan jika perlu.";
            }
        }
        rooms.remove(existing);
        return null;
    }

    private void applyFasilitasToKamar(Kamar k, List<Integer> idFasilitasList) {
        List<Integer> ids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        if (idFasilitasList != null) {
            for (Integer fid : idFasilitasList) {
                for (Fasilitas f : masterFasilitas) {
                    if (f.getIdFasilitas() == fid) {
                        ids.add(fid);
                        names.add(f.getNamaFasilitas());
                        break;
                    }
                }
            }
        }
        k.setIdFasilitasList(ids);
        k.setFasilitas(names);
    }

    // --- Metode Pembayaran ---
    public List<MetodePembayaran> getAllMethods() {
        return new ArrayList<>(methods);
    }

    private MetodePembayaran findMethodById(int idMetode) {
        for (MetodePembayaran m : methods) {
            if (m.getIdMetode() == idMetode) return m;
        }
        return null;
    }

    // --- Booking ---
    public List<Booking> getBookingsByPengguna(int idPengguna) {
        List<Booking> res = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getIdPengguna() == idPengguna) {
                enrichBooking(b);
                res.add(b);
            }
        }
        return res;
    }

    public List<Booking> getAllBookings(String statusFilter) {
        List<Booking> res = new ArrayList<>();
        boolean check = (statusFilter != null && !statusFilter.isEmpty() && !statusFilter.equalsIgnoreCase("semua"));
        for (Booking b : bookings) {
            if (!check || b.getStatus().equalsIgnoreCase(statusFilter)) {
                enrichBooking(b);
                res.add(b);
            }
        }
        return res;
    }

    public Booking getById(String idBooking) {
        for (Booking b : bookings) {
            if (b.getIdBooking().equalsIgnoreCase(idBooking)) {
                enrichBooking(b);
                return b;
            }
        }
        return null;
    }

    public boolean idBookingExists(String idBooking) {
        return getById(idBooking) != null;
    }

    public boolean hasActiveBooking(int idPengguna) {
        LocalDate today = LocalDate.now();
        for (Booking b : bookings) {
            if (b.getIdPengguna() != idPengguna) continue;
            if ("pending".equalsIgnoreCase(b.getStatus())) return true;
            if ("approved".equalsIgnoreCase(b.getStatus())) {
                Kamar k = findRawRoomByKode(b.getKodeKamar());
                if (k != null && "terisi".equalsIgnoreCase(k.getStatus())
                        && b.hitungTanggalSelesai() != null
                        && !b.hitungTanggalSelesai().toLocalDate().isBefore(today)) {
                    return true;
                }
            }
        }
        return false;
    }

    public Booking getSewaBerjalan(int idPengguna) {
        for (Booking b : bookings) {
            if (b.getIdPengguna() == idPengguna) {
                enrichBooking(b);
                if (b.isSedangBerjalan()) return b;
            }
        }
        return null;
    }

    public boolean hasPendingBookingForRoom(String kodeKamar) {
        for (Booking b : bookings) {
            if (b.getKodeKamar().equalsIgnoreCase(kodeKamar) && "pending".equalsIgnoreCase(b.getStatus())) {
                return true;
            }
        }
        return false;
    }

    public boolean addBooking(Booking b, String proofFilePath) {
        if (b == null) return false;
        if (b.getIdBooking() == null || b.getIdBooking().isEmpty()) {
            b.setIdBooking("KZ-" + UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase());
        }
        b.setStatus("pending");
        if (b.getCreatedAt() == null) {
            b.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        }
        if (proofFilePath != null && !proofFilePath.trim().isEmpty()) {
            b.setFileBukti(proofFilePath);
        }
        enrichBooking(b);
        bookings.add(0, b);
        return true;
    }

    public boolean approveBooking(String idBooking, String catatan, int adminId) {
        for (Booking b : bookings) {
            if (b.getIdBooking().equalsIgnoreCase(idBooking)) {
                b.setStatus("approved");
                b.setAlasan(null);

                Kamar k = findRawRoomByKode(b.getKodeKamar());
                if (k != null) {
                    k.setStatus("terisi");
                    LocalDate start = b.getTanggalMulai() != null ? b.getTanggalMulai().toLocalDate() : LocalDate.now();
                    k.setTerisiHingga(Date.valueOf(start.plusMonths(b.getDurasi())));
                }

                Pengguna admin = findUserById(adminId);
                history.add(0, new RiwayatVerifikasi(
                        nextVerifId++, "approved", new Timestamp(System.currentTimeMillis()),
                        catatan, adminId, idBooking, admin != null ? admin.getNama() : "Admin Kozzy"
                ));
                return true;
            }
        }
        return false;
    }

    public boolean rejectBooking(String idBooking, String alasan, int adminId) {
        for (Booking b : bookings) {
            if (b.getIdBooking().equalsIgnoreCase(idBooking)) {
                b.setStatus("rejected");
                b.setAlasan(alasan);

                Pengguna admin = findUserById(adminId);
                history.add(0, new RiwayatVerifikasi(
                        nextVerifId++, "rejected", new Timestamp(System.currentTimeMillis()),
                        alasan, adminId, idBooking, admin != null ? admin.getNama() : "Admin Kozzy"
                ));
                return true;
            }
        }
        return false;
    }

    public boolean cancelBooking(String idBooking, int idPengguna) {
        for (Booking b : bookings) {
            if (b.getIdBooking().equalsIgnoreCase(idBooking)
                    && b.getIdPengguna() == idPengguna
                    && "pending".equalsIgnoreCase(b.getStatus())) {
                b.setStatus("cancelled");
                b.setAlasan("Dibatalkan oleh penyewa.");
                return true;
            }
        }
        return false;
    }

    public int expireOldPendingBookings() {
        long cutoff = System.currentTimeMillis() - (48L * 3600L * 1000L);
        int count = 0;
        for (Booking b : bookings) {
            if ("pending".equalsIgnoreCase(b.getStatus()) && b.getCreatedAt() != null && b.getCreatedAt().getTime() < cutoff) {
                b.setStatus("expired");
                b.setAlasan("Pengajuan kedaluwarsa karena belum diverifikasi dalam 48 jam.");
                count++;
            }
        }
        return count;
    }

    // --- Riwayat Verifikasi ---
    public List<RiwayatVerifikasi> getAllHistory() {
        return new ArrayList<>(history);
    }

    // --- Keluhan ---
    public List<Keluhan> getKeluhanByPengguna(int idPengguna) {
        List<Keluhan> res = new ArrayList<>();
        for (Keluhan kl : keluhanList) {
            if (kl.getIdPengguna() == idPengguna) {
                enrichKeluhan(kl);
                res.add(kl);
            }
        }
        return res;
    }

    public int countAktifKeluhanByPengguna(int idPengguna) {
        int c = 0;
        for (Keluhan kl : keluhanList) {
            if (kl.getIdPengguna() == idPengguna && !"selesai".equalsIgnoreCase(kl.getStatus())) c++;
        }
        return c;
    }

    public boolean createKeluhan(Keluhan kl, String fotoSourcePath) {
        if (kl.getIdKeluhan() <= 0) {
            kl.setIdKeluhan(nextKeluhanId++);
        } else {
            nextKeluhanId = Math.max(nextKeluhanId, kl.getIdKeluhan() + 1);
        }
        kl.setStatus("baru");
        kl.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        if (fotoSourcePath != null && !fotoSourcePath.trim().isEmpty()) {
            String[] copy = ImageHelper.copyUploadedImage(fotoSourcePath, "keluhan");
            if (copy[0] != null) kl.setFoto(copy[0]);
        }
        enrichKeluhan(kl);
        keluhanList.add(0, kl);
        return true;
    }

    public List<Keluhan> getAllKeluhan(String statusFilter) {
        List<Keluhan> res = new ArrayList<>();
        boolean filter = (statusFilter != null && !statusFilter.isEmpty() && !"semua".equalsIgnoreCase(statusFilter));
        for (Keluhan kl : keluhanList) {
            if (!filter || kl.getStatus().equalsIgnoreCase(statusFilter)) {
                enrichKeluhan(kl);
                res.add(kl);
            }
        }
        res.sort((a, b) -> {
            int oa = keluhanOrder(a.getStatus());
            int ob = keluhanOrder(b.getStatus());
            if (oa != ob) return Integer.compare(oa, ob);
            return Long.compare(
                    b.getCreatedAt() != null ? b.getCreatedAt().getTime() : 0,
                    a.getCreatedAt() != null ? a.getCreatedAt().getTime() : 0
            );
        });
        return res;
    }

    private int keluhanOrder(String status) {
        if ("baru".equalsIgnoreCase(status)) return 0;
        if ("diproses".equalsIgnoreCase(status)) return 1;
        return 2;
    }

    public int countKeluhanBaru() {
        int c = 0;
        for (Keluhan kl : keluhanList) {
            if ("baru".equalsIgnoreCase(kl.getStatus())) c++;
        }
        return c;
    }

    public boolean updateStatusKeluhan(int idKeluhan, String statusBaru, String catatanAdmin) {
        for (Keluhan kl : keluhanList) {
            if (kl.getIdKeluhan() == idKeluhan) {
                kl.setStatus(statusBaru.toLowerCase());
                kl.setCatatanAdmin(catatanAdmin != null && !catatanAdmin.trim().isEmpty() ? catatanAdmin.trim() : null);
                kl.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
                return true;
            }
        }
        return false;
    }
}
