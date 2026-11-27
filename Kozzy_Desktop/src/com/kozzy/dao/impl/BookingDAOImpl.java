package com.kozzy.dao.impl;

import com.kozzy.config.DatabaseConnection;
import com.kozzy.dao.interfaces.IBookingDAO;
import com.kozzy.models.Booking;
import com.kozzy.utils.ImageHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BookingDAOImpl: Mengelola transaksi booking, pembatalan, kedaluwarsa 48 jam, dan verifikasi admin.
 */
public class BookingDAOImpl implements IBookingDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();
    private final OfflineFallback fallback = OfflineFallback.getInstance();

    @Override
    public boolean createBooking(Booking booking, String proofFilePath) {
        String storedPath = null;
        if (proofFilePath != null && !proofFilePath.trim().isEmpty()) {
            String[] copied = ImageHelper.copyUploadedImage(proofFilePath, "bukti");
            if (copied[0] != null) {
                storedPath = copied[0];
            }
        }

        if (db.isConnected()) {
            String sqlBooking = "INSERT INTO booking (id_booking, tanggal_mulai, durasi, status, id_pengguna, kode_kamar, id_metode, created_at) " +
                                "VALUES (?, ?, ?, 'pending', ?, ?, ?, NOW())";
            String sqlBukti = "INSERT INTO bukti_pembayaran (file_bukti, tanggal_unggah, id_booking) VALUES (?, NOW(), ?)";

            Connection conn = null;
            try {
                conn = db.getConnection();
                conn.setAutoCommit(false);

                try (PreparedStatement psB = conn.prepareStatement(sqlBooking)) {
                    psB.setString(1, booking.getIdBooking());
                    psB.setDate(2, booking.getTanggalMulai());
                    psB.setInt(3, booking.getDurasi());
                    psB.setInt(4, booking.getIdPengguna());
                    psB.setString(5, booking.getKodeKamar());
                    psB.setInt(6, booking.getIdMetode());
                    psB.executeUpdate();
                }

                if (storedPath != null) {
                    try (PreparedStatement psP = conn.prepareStatement(sqlBukti)) {
                        psP.setString(1, storedPath);
                        psP.setString(2, booking.getIdBooking());
                        psP.executeUpdate();
                    }
                }

                conn.commit();
                fallback.addBooking(booking, storedPath);
                return true;
            } catch (SQLException e) {
                if (conn != null) {
                    try { conn.rollback(); } catch (SQLException ignored) {}
                }
                handleSqlError(e, "createBooking");
                return false;
            } finally {
                if (conn != null) {
                    try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                }
            }
        }
        return fallback.addBooking(booking, storedPath != null ? storedPath : proofFilePath);
    }

    @Override
    public List<Booking> getByPengguna(int idPengguna) {
        if (db.isConnected()) {
            List<Booking> list = new ArrayList<>();
            String sql = "SELECT b.*, k.tipe AS tipe_kamar, k.harga AS harga_kamar, k.status AS status_kamar, k.terisi_hingga AS terisi_hingga_kamar, " +
                         "m.nama_metode, m.nomor_tujuan, bp.file_bukti, " +
                         "TIMESTAMPDIFF(MINUTE, NOW(), DATE_ADD(b.created_at, INTERVAL 48 HOUR)) AS sisa_menit " +
                         "FROM booking b " +
                         "JOIN kamar k ON b.kode_kamar = k.kode_kamar " +
                         "JOIN metode_pembayaran m ON b.id_metode = m.id_metode " +
                         "LEFT JOIN bukti_pembayaran bp ON b.id_booking = bp.id_booking " +
                         "WHERE b.id_pengguna = ? " +
                         "ORDER BY b.created_at DESC";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, idPengguna);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            list.add(mapResultSetToBooking(rs));
                        }
                    }
                }
                return list;
            } catch (SQLException e) {
                handleSqlError(e, "getByPengguna");
            }
        }
        return fallback.getBookingsByPengguna(idPengguna);
    }

    @Override
    public List<Booking> getAllBookings(String statusFilter) {
        if (db.isConnected()) {
            List<Booking> list = new ArrayList<>();
            StringBuilder sql = new StringBuilder(
                "SELECT b.*, p.nama AS nama_penyewa, p.email AS email_penyewa, p.no_telepon, " +
                "p.jenis_kelamin, p.asal_daerah, p.status_penghuni, p.instansi, p.nama_wali, p.no_hp_wali, " +
                "k.tipe AS tipe_kamar, k.harga AS harga_kamar, k.status AS status_kamar, k.terisi_hingga AS terisi_hingga_kamar, " +
                "m.nama_metode, m.nomor_tujuan, bp.file_bukti, " +
                "TIMESTAMPDIFF(MINUTE, NOW(), DATE_ADD(b.created_at, INTERVAL 48 HOUR)) AS sisa_menit " +
                "FROM booking b " +
                "JOIN pengguna p ON b.id_pengguna = p.id_pengguna " +
                "JOIN kamar k ON b.kode_kamar = k.kode_kamar " +
                "JOIN metode_pembayaran m ON b.id_metode = m.id_metode " +
                "LEFT JOIN bukti_pembayaran bp ON b.id_booking = bp.id_booking "
            );

            boolean hasFilter = (statusFilter != null && !statusFilter.isEmpty() && !statusFilter.equalsIgnoreCase("semua"));
            if (hasFilter) {
                sql.append("WHERE LOWER(b.status) = LOWER(?) ");
            }
            sql.append("ORDER BY b.created_at DESC");

            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                    if (hasFilter) ps.setString(1, statusFilter);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Booking b = mapResultSetToBooking(rs);
                            b.setNamaPengguna(rs.getString("nama_penyewa"));
                            b.setEmailPengguna(getOpt(rs, "email_penyewa"));
                            b.setNoTeleponPengguna(getOpt(rs, "no_telepon"));
                            b.setJenisKelaminPengguna(getOpt(rs, "jenis_kelamin"));
                            b.setAsalDaerahPengguna(getOpt(rs, "asal_daerah"));
                            b.setStatusPenghuniPengguna(getOpt(rs, "status_penghuni"));
                            b.setInstansiPengguna(getOpt(rs, "instansi"));
                            b.setNamaWaliPengguna(getOpt(rs, "nama_wali"));
                            b.setNoHpWaliPengguna(getOpt(rs, "no_hp_wali"));
                            list.add(b);
                        }
                    }
                }
                return list;
            } catch (SQLException e) {
                handleSqlError(e, "getAllBookings");
            }
        }
        return fallback.getAllBookings(statusFilter);
    }

    @Override
    public boolean approveBooking(String idBooking, int idAdmin) {
        return approveBooking(idBooking, "Pengajuan booking disetujui oleh admin.", idAdmin);
    }

    @Override
    public boolean approveBooking(String idBooking, String catatan, int adminId) {
        if (db.isConnected()) {
            Booking b = getById(idBooking);
            if (b == null || !"pending".equalsIgnoreCase(b.getStatus())) return false;

            String sqlBooking = "UPDATE booking SET status = 'approved', alasan = NULL WHERE id_booking = ?";
            String sqlKamar = "UPDATE kamar SET status = 'terisi', terisi_hingga = DATE_ADD(?, INTERVAL ? MONTH) WHERE kode_kamar = ?";
            String sqlVerif = "INSERT INTO riwayat_verifikasi (keputusan, tanggal_keputusan, catatan, id_pengguna, id_booking) " +
                              "VALUES ('approved', NOW(), ?, ?, ?)";

            Connection conn = null;
            try {
                conn = db.getConnection();
                conn.setAutoCommit(false);

                try (PreparedStatement ps1 = conn.prepareStatement(sqlBooking)) {
                    ps1.setString(1, idBooking);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement(sqlKamar)) {
                    ps2.setDate(1, b.getTanggalMulai());
                    ps2.setInt(2, b.getDurasi());
                    ps2.setString(3, b.getKodeKamar());
                    ps2.executeUpdate();
                }
                try (PreparedStatement ps3 = conn.prepareStatement(sqlVerif)) {
                    ps3.setString(1, (catatan != null && !catatan.isEmpty()) ? catatan : "Pengajuan booking disetujui oleh admin.");
                    ps3.setInt(2, adminId);
                    ps3.setString(3, idBooking);
                    ps3.executeUpdate();
                }

                conn.commit();
                fallback.approveBooking(idBooking, catatan, adminId);
                return true;
            } catch (SQLException e) {
                if (conn != null) {
                    try { conn.rollback(); } catch (SQLException ignored) {}
                }
                handleSqlError(e, "approveBooking");
                return false;
            } finally {
                if (conn != null) {
                    try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                }
            }
        }
        return fallback.approveBooking(idBooking, catatan, adminId);
    }

    @Override
    public boolean rejectBooking(String idBooking, String alasan, int adminId) {
        if (db.isConnected()) {
            String sqlBooking = "UPDATE booking SET status = 'rejected', alasan = ? WHERE id_booking = ?";
            String sqlVerif = "INSERT INTO riwayat_verifikasi (keputusan, tanggal_keputusan, catatan, id_pengguna, id_booking) " +
                              "VALUES ('rejected', NOW(), ?, ?, ?)";

            Connection conn = null;
            try {
                conn = db.getConnection();
                conn.setAutoCommit(false);

                try (PreparedStatement ps1 = conn.prepareStatement(sqlBooking)) {
                    ps1.setString(1, alasan);
                    ps1.setString(2, idBooking);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement(sqlVerif)) {
                    ps2.setString(1, alasan);
                    ps2.setInt(2, adminId);
                    ps2.setString(3, idBooking);
                    ps2.executeUpdate();
                }

                conn.commit();
                fallback.rejectBooking(idBooking, alasan, adminId);
                return true;
            } catch (SQLException e) {
                if (conn != null) {
                    try { conn.rollback(); } catch (SQLException ignored) {}
                }
                handleSqlError(e, "rejectBooking");
                return false;
            } finally {
                if (conn != null) {
                    try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                }
            }
        }
        return fallback.rejectBooking(idBooking, alasan, adminId);
    }

    @Override
    public boolean cancelBooking(String idBooking, int idPengguna) {
        if (db.isConnected()) {
            String sql = "UPDATE booking SET status = 'cancelled', alasan = 'Dibatalkan oleh penyewa.' " +
                         "WHERE id_booking = ? AND id_pengguna = ? AND status = 'pending'";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, idBooking);
                    ps.setInt(2, idPengguna);
                    int rows = ps.executeUpdate();
                    fallback.cancelBooking(idBooking, idPengguna);
                    return rows == 1;
                }
            } catch (SQLException e) {
                handleSqlError(e, "cancelBooking");
                return false;
            }
        }
        return fallback.cancelBooking(idBooking, idPengguna);
    }

    @Override
    public int expireOldPendingBookings() {
        int offlineCount = fallback.expireOldPendingBookings();
        if (db.isConnected()) {
            String sql = "UPDATE booking SET status = 'expired', " +
                         "alasan = 'Pengajuan kedaluwarsa karena belum diverifikasi dalam 48 jam.' " +
                         "WHERE status = 'pending' AND created_at < (NOW() - INTERVAL 48 HOUR)";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    return ps.executeUpdate();
                }
            } catch (SQLException e) {
                handleSqlError(e, "expireOldPendingBookings");
            }
        }
        return offlineCount;
    }

    @Override
    public boolean hasActiveBooking(int idPengguna) {
        if (db.isConnected()) {
            String sql = "SELECT COUNT(*) FROM booking b JOIN kamar k ON b.kode_kamar = k.kode_kamar " +
                         "WHERE b.id_pengguna = ? AND (b.status = 'pending' OR " +
                         "(b.status = 'approved' AND k.status = 'terisi' AND DATE_ADD(b.tanggal_mulai, INTERVAL b.durasi MONTH) >= CURDATE()))";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, idPengguna);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) return rs.getInt(1) > 0;
                    }
                }
                return false;
            } catch (SQLException e) {
                handleSqlError(e, "hasActiveBooking");
            }
        }
        return fallback.hasActiveBooking(idPengguna);
    }

    @Override
    public boolean hasPendingBookingForRoom(String kodeKamar) {
        if (db.isConnected()) {
            String sql = "SELECT COUNT(*) FROM booking WHERE kode_kamar = ? AND status = 'pending'";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, kodeKamar);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) return rs.getInt(1) > 0;
                    }
                }
                return false;
            } catch (SQLException e) {
                handleSqlError(e, "hasPendingBookingForRoom");
            }
        }
        return fallback.hasPendingBookingForRoom(kodeKamar);
    }

    @Override
    public Booking getSewaBerjalan(int idPengguna) {
        if (db.isConnected()) {
            String sql = "SELECT b.*, k.tipe AS tipe_kamar, k.harga AS harga_kamar, k.status AS status_kamar, k.terisi_hingga AS terisi_hingga_kamar, " +
                         "m.nama_metode, m.nomor_tujuan, bp.file_bukti, 0 AS sisa_menit " +
                         "FROM booking b " +
                         "JOIN kamar k ON b.kode_kamar = k.kode_kamar " +
                         "JOIN metode_pembayaran m ON b.id_metode = m.id_metode " +
                         "LEFT JOIN bukti_pembayaran bp ON b.id_booking = bp.id_booking " +
                         "WHERE b.id_pengguna = ? AND b.status = 'approved' AND k.status = 'terisi' " +
                         "AND b.tanggal_mulai <= CURDATE() AND DATE_ADD(b.tanggal_mulai, INTERVAL b.durasi MONTH) >= CURDATE() " +
                         "ORDER BY b.tanggal_mulai DESC LIMIT 1";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, idPengguna);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) return mapResultSetToBooking(rs);
                    }
                }
                return null;
            } catch (SQLException e) {
                handleSqlError(e, "getSewaBerjalan");
            }
        }
        return fallback.getSewaBerjalan(idPengguna);
    }

    @Override
    public Booking getById(String idBooking) {
        if (db.isConnected()) {
            String sql = "SELECT b.*, k.tipe AS tipe_kamar, k.harga AS harga_kamar, k.status AS status_kamar, k.terisi_hingga AS terisi_hingga_kamar, " +
                         "m.nama_metode, m.nomor_tujuan, bp.file_bukti, " +
                         "TIMESTAMPDIFF(MINUTE, NOW(), DATE_ADD(b.created_at, INTERVAL 48 HOUR)) AS sisa_menit " +
                         "FROM booking b " +
                         "JOIN kamar k ON b.kode_kamar = k.kode_kamar " +
                         "JOIN metode_pembayaran m ON b.id_metode = m.id_metode " +
                         "LEFT JOIN bukti_pembayaran bp ON b.id_booking = bp.id_booking " +
                         "WHERE b.id_booking = ?";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, idBooking);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) return mapResultSetToBooking(rs);
                    }
                }
                return null;
            } catch (SQLException e) {
                handleSqlError(e, "getById");
            }
        }
        return fallback.getById(idBooking);
    }

    @Override
    public boolean idBookingExists(String idBooking) {
        return getById(idBooking) != null;
    }

    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking(
                rs.getString("id_booking"),
                rs.getDate("tanggal_mulai"),
                rs.getInt("durasi"),
                rs.getString("status"),
                rs.getString("alasan"),
                rs.getInt("id_pengguna"),
                rs.getString("kode_kamar"),
                rs.getInt("id_metode"),
                rs.getTimestamp("created_at")
        );
        b.setTipeKamar(rs.getString("tipe_kamar"));
        b.setHargaKamar(rs.getInt("harga_kamar"));
        b.setStatusKamar(getOpt(rs, "status_kamar"));
        try { b.setTerisiHinggaKamar(rs.getDate("terisi_hingga_kamar")); } catch (SQLException ignored) {}
        b.setNamaMetode(rs.getString("nama_metode"));
        b.setNomorTujuan(getOpt(rs, "nomor_tujuan"));
        b.setFileBukti(rs.getString("file_bukti"));
        try { b.setSisaMenitVerifikasi(rs.getLong("sisa_menit")); } catch (SQLException ignored) {}
        return b;
    }

    private String getOpt(ResultSet rs, String col) {
        try { return rs.getString(col); } catch (SQLException ignored) { return null; }
    }

    private void handleSqlError(SQLException e, String method) {
        if (e.getSQLState() != null && e.getSQLState().startsWith("08")) {
            db.markDisconnected(e.getMessage());
        }
        System.err.println("[BookingDAO] Galat SQL " + method + ": " + e.getMessage());
    }
}
