package com.kozzy.controllers;

import com.kozzy.config.DatabaseConnection;
import com.kozzy.config.SessionManager;
import com.kozzy.dao.impl.BookingDAOImpl;
import com.kozzy.dao.impl.KamarDAOImpl;
import com.kozzy.dao.impl.UserDAOImpl;
import com.kozzy.dao.impl.VerifikasiDAOImpl;
import com.kozzy.dao.interfaces.IBookingDAO;
import com.kozzy.dao.interfaces.IKamarDAO;
import com.kozzy.dao.interfaces.IUserDAO;
import com.kozzy.dao.interfaces.IVerifikasiDAO;
import com.kozzy.models.Booking;
import com.kozzy.models.Fasilitas;
import com.kozzy.models.Kamar;
import com.kozzy.models.Pengguna;
import com.kozzy.models.RiwayatVerifikasi;

import java.security.SecureRandom;
import java.util.List;

/**
 * AdminController: Menangani verifikasi booking, CRUD kamar, reset password penghuni, dan riwayat verifikasi.
 */
public class AdminController {
    private final IBookingDAO bookingDAO;
    private final IKamarDAO kamarDAO;
    private final IVerifikasiDAO verifikasiDAO;
    private final IUserDAO userDAO;

    public AdminController() {
        this.bookingDAO = new BookingDAOImpl();
        this.kamarDAO = new KamarDAOImpl();
        this.verifikasiDAO = new VerifikasiDAOImpl();
        this.userDAO = new UserDAOImpl();
    }

    public List<Booking> getBookings(String statusFilter) {
        return bookingDAO.getAllBookings(statusFilter);
    }

    public List<Kamar> getAllKamar() {
        return kamarDAO.getAllKamar("semua");
    }

    public List<Fasilitas> getAllFasilitas() {
        return kamarDAO.getAllFasilitas();
    }

    public List<RiwayatVerifikasi> getRiwayatVerifikasi() {
        return verifikasiDAO.getAllRiwayat();
    }

    public List<Pengguna> getAllPencari() {
        return userDAO.getAllPencari();
    }

    public boolean updateStatusKamar(String kodeKamar, String statusBaru) {
        if (kodeKamar == null || statusBaru == null) return false;
        return kamarDAO.updateStatus(kodeKamar.trim(), statusBaru.trim(), null);
    }

    public String approveBooking(String idBooking) {
        if (idBooking == null || idBooking.trim().isEmpty()) return "ID booking tidak valid.";
        Booking b = bookingDAO.getById(idBooking.trim());
        if (b == null) return "Booking tidak ditemukan.";
        if (!"pending".equalsIgnoreCase(b.getStatus())) return "Booking ini sudah diproses sebelumnya.";

        Kamar k = kamarDAO.getByKode(b.getKodeKamar());
        if (k == null || !"tersedia".equalsIgnoreCase(k.getStatus())) {
            return "Kamar sudah tidak tersedia — silakan tolak pengajuan ini.";
        }

        Pengguna admin = SessionManager.getInstance().getCurrentUser();
        int idAdmin = (admin != null) ? admin.getIdPengguna() : 1;
        return bookingDAO.approveBooking(idBooking.trim(), idAdmin)
                ? null : "Gagal menyetujui booking.";
    }

    public String rejectBooking(String idBooking, String alasan) {
        if (idBooking == null || idBooking.trim().isEmpty()) return "ID booking tidak valid.";
        String reason = alasan != null ? alasan.trim() : "";
        if (reason.length() < 5) {
            return "Tulis alasan penolakan secara jelas (minimal 5 karakter).";
        }
        Pengguna admin = SessionManager.getInstance().getCurrentUser();
        int idAdmin = (admin != null) ? admin.getIdPengguna() : 1;
        return bookingDAO.rejectBooking(idBooking.trim(), reason, idAdmin)
                ? null : "Gagal menolak booking.";
    }

    public String simpanKamar(boolean isTambah, String kode, String tipe, String hargaText,
                              String status, String deskripsi, List<Integer> idFasilitasList) {
        String cleanKode = kode != null ? kode.trim().toUpperCase() : "";
        if (isTambah && !cleanKode.matches("^[A-Z0-9-]{1,10}$")) {
            return "Kode kamar wajib diisi (maks. 10 karakter huruf/angka/minus), contoh A-21.";
        }
        if (!"putra".equalsIgnoreCase(tipe) && !"putri".equalsIgnoreCase(tipe)) {
            return "Tipe kamar harus putra atau putri.";
        }
        int harga;
        try {
            harga = Integer.parseInt(hargaText != null ? hargaText.trim() : "");
        } catch (NumberFormatException e) {
            return "Harga harus berupa angka bulat yang valid.";
        }
        if (harga < 1 || harga > 100_000_000) {
            return "Harga harus antara Rp 1 sampai Rp 100.000.000.";
        }
        String st = status != null ? status.trim().toLowerCase() : "tersedia";
        if (!"tersedia".equals(st) && !"pemeliharaan".equals(st)) {
            return "Status kamar harus Tersedia atau Perbaikan (Pemeliharaan).";
        }
        String desc = deskripsi != null ? deskripsi.trim() : "";
        if (desc.length() > 500) {
            return "Deskripsi maksimal 500 karakter.";
        }

        Kamar k = new Kamar(cleanKode, tipe.toLowerCase(), harga, st, null, desc);
        if (isTambah) {
            return kamarDAO.tambahKamar(k, idFasilitasList);
        }
        return kamarDAO.ubahKamar(k, idFasilitasList);
    }

    public String hapusKamar(String kodeKamar) {
        if (kodeKamar == null || kodeKamar.trim().isEmpty()) return "Kode kamar tidak valid.";
        return kamarDAO.hapusKamar(kodeKamar.trim());
    }

    /**
     * Membuat password sementara 8 karakter hex untuk penghuni yang lupa password.
     */
    public String resetPasswordPenghuni(int idPengguna) {
        Pengguna target = userDAO.findById(idPengguna);
        if (target == null || target.isAdmin()) return null;
        byte[] bytes = new byte[4];
        new SecureRandom().nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        String sandiSementara = sb.toString();
        return userDAO.updatePassword(idPengguna, sandiSementara) ? sandiSementara : null;
    }

    public boolean isDatabaseConnected() {
        return DatabaseConnection.checkConnection();
    }
}
