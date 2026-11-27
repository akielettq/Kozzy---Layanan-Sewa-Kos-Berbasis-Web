package com.kozzy.controllers;

import com.kozzy.config.DatabaseConnection;
import com.kozzy.dao.impl.BookingDAOImpl;
import com.kozzy.dao.impl.KamarDAOImpl;
import com.kozzy.dao.impl.MetodeDAOImpl;
import com.kozzy.dao.interfaces.IBookingDAO;
import com.kozzy.dao.interfaces.IKamarDAO;
import com.kozzy.dao.interfaces.IMetodeDAO;
import com.kozzy.models.Booking;
import com.kozzy.models.Kamar;
import com.kozzy.models.MetodePembayaran;
import com.kozzy.models.Pengguna;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * BookingController: Mengelola logika pemesanan, pembatalan, validasi gender/data diri, dan riwayat sewa.
 */
public class BookingController {
    public static final int MIN_DURASI_BULAN = 1;
    public static final int MAX_DURASI_BULAN = 24;

    private final IBookingDAO bookingDAO;
    private final IKamarDAO kamarDAO;
    private final IMetodeDAO metodeDAO;

    public BookingController() {
        this.bookingDAO = new BookingDAOImpl();
        this.kamarDAO = new KamarDAOImpl();
        this.metodeDAO = new MetodeDAOImpl();
    }

    public void cekMasaSewa() {
        kamarDAO.updateExpiredRooms();
        bookingDAO.expireOldPendingBookings();
    }

    public List<MetodePembayaran> getAllPaymentMethods() {
        return metodeDAO.getAllMetode();
    }

    public int hitungTotalBiaya(Kamar kamar, int durasiBulan) {
        if (kamar == null || durasiBulan <= 0) return 0;
        return kamar.getHarga() * durasiBulan;
    }

    public List<Booking> getUserBookings(int idPengguna) {
        return bookingDAO.getByPengguna(idPengguna);
    }

    public Booking getSewaBerjalan(int idPengguna) {
        return bookingDAO.getSewaBerjalan(idPengguna);
    }

    public boolean hasActiveBooking(int idPengguna) {
        return bookingDAO.hasActiveBooking(idPengguna);
    }

    /**
     * Validasi kelayakan booking persis seperti Kozzy_PHP/booking.php.
     */
    public String validasiKelayakanBooking(Pengguna user, Kamar kamar) {
        if (user == null) {
            return "Silakan masuk ke akun pencari kos terlebih dahulu.";
        }
        if (!user.bisaBooking()) {
            return "Akun admin hanya dapat meninjau detail kamar dan mengelola verifikasi.";
        }
        if (!user.isDataDiriLengkap()) {
            return "LENGKAPI_DATA_DIRI";
        }
        String tipeSesuai = user.getTipeKosSesuai();
        if (tipeSesuai != null && kamar != null && !tipeSesuai.equalsIgnoreCase(kamar.getTipe())) {
            return "Kamar ini khusus Kos " + capitalize(kamar.getTipe()) + ". Akunmu terdaftar sebagai "
                    + user.getLabelJenisKelamin() + ", sehingga hanya bisa memesan Kos " + capitalize(tipeSesuai) + ".";
        }
        if (bookingDAO.hasActiveBooking(user.getIdPengguna())) {
            return "Kamu sudah memiliki pengajuan atau sewa aktif. Satu akun hanya bisa menyewa satu kamar.";
        }
        if (kamar == null || !"tersedia".equalsIgnoreCase(kamar.getStatus())) {
            return "Kamar ini sedang tidak tersedia untuk dipesan.";
        }
        if (bookingDAO.hasPendingBookingForRoom(kamar.getKodeKamar())) {
            return "Ada pengajuan lain yang sedang menunggu verifikasi admin untuk kamar ini.";
        }
        return null;
    }

    public String ajukanBooking(Pengguna user, Kamar kamar, Booking booking, String proofFilePath, boolean setujuSyarat) {
        String layakErr = validasiKelayakanBooking(user, kamar);
        if (layakErr != null) {
            return "LENGKAPI_DATA_DIRI".equals(layakErr)
                    ? "Lengkapi data diri terlebih dahulu (jenis kelamin, asal daerah, dan kontak wali) di halaman Profil."
                    : layakErr;
        }
        if (booking == null || booking.getTanggalMulai() == null) {
            return "Tanggal mulai sewa wajib diisi.";
        }
        if (booking.getTanggalMulai().toLocalDate().isBefore(LocalDate.now())) {
            return "Pilih tanggal mulai sewa yang valid (minimal hari ini).";
        }
        if (booking.getDurasi() < MIN_DURASI_BULAN || booking.getDurasi() > MAX_DURASI_BULAN) {
            return "Durasi sewa harus antara " + MIN_DURASI_BULAN + " dan " + MAX_DURASI_BULAN + " bulan.";
        }
        if (booking.getIdMetode() <= 0) {
            return "Pilih cara pembayaran terlebih dahulu.";
        }
        if (!setujuSyarat) {
            return "Kamu harus menyetujui syarat & ketentuan sewa.";
        }

        String idBooking;
        do {
            idBooking = "KZ-" + UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
        } while (bookingDAO.idBookingExists(idBooking));
        booking.setIdBooking(idBooking);

        if (bookingDAO.createBooking(booking, proofFilePath)) {
            return null;
        }
        return "Gagal memproses pengajuan booking ke basis data.";
    }

    public boolean batalkanBooking(String idBooking, int idPengguna) {
        if (idBooking == null || idBooking.trim().isEmpty()) return false;
        return bookingDAO.cancelBooking(idBooking.trim(), idPengguna);
    }

    public boolean isDatabaseConnected() {
        return DatabaseConnection.checkConnection();
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
