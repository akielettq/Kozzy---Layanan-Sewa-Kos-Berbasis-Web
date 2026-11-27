package com.kozzy.dao.impl;

import com.kozzy.config.DatabaseConnection;
import com.kozzy.dao.interfaces.IKamarDAO;
import com.kozzy.models.Fasilitas;
import com.kozzy.models.Kamar;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * KamarDAOImpl: Mengelola data 40 kamar, status pending, serta CRUD kamar & fasilitas di MySQL.
 */
public class KamarDAOImpl implements IKamarDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();
    private final OfflineFallback fallback = OfflineFallback.getInstance();

    @Override
    public List<Kamar> getAllKamar(String filterTipe) {
        if (db.isConnected()) {
            List<Kamar> list = new ArrayList<>();
            StringBuilder sql = new StringBuilder(
                "SELECT k.*, " +
                "GROUP_CONCAT(f.nama_fasilitas ORDER BY f.id_fasilitas SEPARATOR ', ') AS daftar_fasilitas, " +
                "GROUP_CONCAT(f.id_fasilitas ORDER BY f.id_fasilitas SEPARATOR ',') AS id_fasilitas_list, " +
                "(SELECT COUNT(*) FROM booking bp WHERE bp.kode_kamar = k.kode_kamar AND bp.status = 'pending') AS jml_pending, " +
                "(SELECT MIN(bp2.id_pengguna) FROM booking bp2 WHERE bp2.kode_kamar = k.kode_kamar AND bp2.status = 'pending') AS pending_user_id, " +
                "(SELECT COUNT(*) FROM booking ba WHERE ba.kode_kamar = k.kode_kamar) AS jml_booking " +
                "FROM kamar k " +
                "LEFT JOIN fasilitas_kamar fk ON k.kode_kamar = fk.kamar_kode_kamar " +
                "LEFT JOIN fasilitas f ON fk.fasilitas_id_fasilitas = f.id_fasilitas "
            );

            boolean hasFilter = (filterTipe != null && !filterTipe.isEmpty() && !filterTipe.equalsIgnoreCase("semua"));
            if (hasFilter) {
                sql.append("WHERE LOWER(k.tipe) = LOWER(?) ");
            }
            sql.append("GROUP BY k.kode_kamar ORDER BY " +
                       "CASE WHEN k.status = 'terisi' THEN 3 " +
                       "WHEN k.status = 'pemeliharaan' THEN 2 " +
                       "WHEN EXISTS (SELECT 1 FROM booking bp3 WHERE bp3.kode_kamar = k.kode_kamar AND bp3.status = 'pending') THEN 1 " +
                       "ELSE 0 END ASC, k.kode_kamar ASC");

            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                    if (hasFilter) ps.setString(1, filterTipe);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            list.add(mapResultSetToKamar(rs));
                        }
                    }
                }
                return list;
            } catch (SQLException e) {
                handleSqlError(e, "getAllKamar");
            }
        }
        return fallback.getAllRooms(filterTipe);
    }

    @Override
    public Kamar getByKode(String kodeKamar) {
        if (db.isConnected()) {
            String sql = "SELECT k.*, " +
                         "GROUP_CONCAT(f.nama_fasilitas ORDER BY f.id_fasilitas SEPARATOR ', ') AS daftar_fasilitas, " +
                         "GROUP_CONCAT(f.id_fasilitas ORDER BY f.id_fasilitas SEPARATOR ',') AS id_fasilitas_list, " +
                         "(SELECT COUNT(*) FROM booking bp WHERE bp.kode_kamar = k.kode_kamar AND bp.status = 'pending') AS jml_pending, " +
                         "(SELECT MIN(bp2.id_pengguna) FROM booking bp2 WHERE bp2.kode_kamar = k.kode_kamar AND bp2.status = 'pending') AS pending_user_id, " +
                         "(SELECT COUNT(*) FROM booking ba WHERE ba.kode_kamar = k.kode_kamar) AS jml_booking " +
                         "FROM kamar k " +
                         "LEFT JOIN fasilitas_kamar fk ON k.kode_kamar = fk.kamar_kode_kamar " +
                         "LEFT JOIN fasilitas f ON fk.fasilitas_id_fasilitas = f.id_fasilitas " +
                         "WHERE k.kode_kamar = ? GROUP BY k.kode_kamar";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, kodeKamar);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) return mapResultSetToKamar(rs);
                    }
                }
                return null;
            } catch (SQLException e) {
                handleSqlError(e, "getByKode");
            }
        }
        return fallback.getRoomByKode(kodeKamar);
    }

    @Override
    public boolean updateStatus(String kodeKamar, String newStatus) {
        return updateStatus(kodeKamar, newStatus, null);
    }

    @Override
    public boolean updateStatus(String kodeKamar, String newStatus, Date terisiHingga) {
        String dbStatus = newStatus.toLowerCase();
        if ("perbaikan".equals(dbStatus)) dbStatus = "pemeliharaan";

        if (db.isConnected()) {
            String sql = "UPDATE kamar SET status = ?, terisi_hingga = ? WHERE kode_kamar = ?";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, dbStatus);
                    ps.setDate(2, terisiHingga);
                    ps.setString(3, kodeKamar);
                    int rows = ps.executeUpdate();
                    fallback.updateRoomStatus(kodeKamar, dbStatus);
                    return rows > 0;
                }
            } catch (SQLException e) {
                handleSqlError(e, "updateStatus");
            }
        }
        return fallback.updateRoomStatus(kodeKamar, dbStatus);
    }

    @Override
    public void updateExpiredRooms() {
        fallback.updateExpiredRooms();
        if (db.isConnected()) {
            String sql = "UPDATE kamar SET status = 'tersedia', terisi_hingga = NULL " +
                         "WHERE status = 'terisi' AND terisi_hingga IS NOT NULL AND terisi_hingga < CURDATE()";
            try {
                Connection conn = db.getConnection();
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate(sql);
                }
            } catch (SQLException e) {
                handleSqlError(e, "updateExpiredRooms");
            }
        }
    }

    @Override
    public List<Fasilitas> getAllFasilitas() {
        if (db.isConnected()) {
            List<Fasilitas> list = new ArrayList<>();
            String sql = "SELECT * FROM fasilitas ORDER BY id_fasilitas ASC";
            try {
                Connection conn = db.getConnection();
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    while (rs.next()) {
                        list.add(new Fasilitas(rs.getInt("id_fasilitas"), rs.getString("nama_fasilitas")));
                    }
                }
                return list;
            } catch (SQLException e) {
                handleSqlError(e, "getAllFasilitas");
            }
        }
        return fallback.getAllFasilitas();
    }

    @Override
    public String tambahKamar(Kamar kamar, List<Integer> idFasilitasList) {
        if (db.isConnected()) {
            Connection conn = null;
            try {
                conn = db.getConnection();
                try (PreparedStatement cek = conn.prepareStatement("SELECT COUNT(*) FROM kamar WHERE kode_kamar = ?")) {
                    cek.setString(1, kamar.getKodeKamar());
                    try (ResultSet rs = cek.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            return "Kode kamar " + kamar.getKodeKamar() + " sudah dipakai.";
                        }
                    }
                }

                conn.setAutoCommit(false);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO kamar (kode_kamar, tipe, harga, status, deskripsi) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setString(1, kamar.getKodeKamar());
                    ps.setString(2, kamar.getTipe());
                    ps.setInt(3, kamar.getHarga());
                    ps.setString(4, kamar.getStatus());
                    ps.setString(5, kamar.getDeskripsi());
                    ps.executeUpdate();
                }
                simpanFasilitasKamar(conn, kamar.getKodeKamar(), idFasilitasList);
                conn.commit();
                fallback.tambahKamar(kamar, idFasilitasList);
                return null;
            } catch (SQLException e) {
                if (conn != null) {
                    try { conn.rollback(); } catch (SQLException ignored) {}
                }
                handleSqlError(e, "tambahKamar");
                return "Gagal menyimpan kamar: " + e.getMessage();
            } finally {
                if (conn != null) {
                    try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                }
            }
        }
        return fallback.tambahKamar(kamar, idFasilitasList);
    }

    @Override
    public String ubahKamar(Kamar kamar, List<Integer> idFasilitasList) {
        if (db.isConnected()) {
            Connection conn = null;
            try {
                conn = db.getConnection();
                Kamar existing = getByKode(kamar.getKodeKamar());
                if (existing == null) return "Kamar tidak ditemukan.";
                if ("terisi".equalsIgnoreCase(existing.getStatus())) {
                    return "Kamar " + kamar.getKodeKamar() + " sedang terisi, tidak bisa diubah.";
                }

                conn.setAutoCommit(false);
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE kamar SET tipe = ?, harga = ?, status = ?, deskripsi = ? WHERE kode_kamar = ?")) {
                    ps.setString(1, kamar.getTipe());
                    ps.setInt(2, kamar.getHarga());
                    ps.setString(3, kamar.getStatus());
                    ps.setString(4, kamar.getDeskripsi());
                    ps.setString(5, kamar.getKodeKamar());
                    ps.executeUpdate();
                }
                simpanFasilitasKamar(conn, kamar.getKodeKamar(), idFasilitasList);
                conn.commit();
                fallback.ubahKamar(kamar, idFasilitasList);
                return null;
            } catch (SQLException e) {
                if (conn != null) {
                    try { conn.rollback(); } catch (SQLException ignored) {}
                }
                handleSqlError(e, "ubahKamar");
                return "Gagal memperbarui kamar: " + e.getMessage();
            } finally {
                if (conn != null) {
                    try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                }
            }
        }
        return fallback.ubahKamar(kamar, idFasilitasList);
    }

    @Override
    public String hapusKamar(String kodeKamar) {
        if (db.isConnected()) {
            try {
                Connection conn = db.getConnection();
                Kamar existing = getByKode(kodeKamar);
                if (existing == null) return "Kamar tidak ditemukan.";
                if ("terisi".equalsIgnoreCase(existing.getStatus())) {
                    return "Kamar " + kodeKamar + " sedang terisi penghuni, tidak bisa dihapus.";
                }
                try (PreparedStatement psCek = conn.prepareStatement("SELECT COUNT(*) FROM booking WHERE kode_kamar = ?")) {
                    psCek.setString(1, kodeKamar);
                    try (ResultSet rs = psCek.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            return "Kamar " + kodeKamar + " punya " + rs.getInt(1) + " riwayat booking sehingga tidak bisa dihapus.";
                        }
                    }
                }
                try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM kamar WHERE kode_kamar = ?")) {
                    psDel.setString(1, kodeKamar);
                    psDel.executeUpdate();
                }
                fallback.hapusKamar(kodeKamar);
                return null;
            } catch (SQLException e) {
                handleSqlError(e, "hapusKamar");
                return "Kamar tidak dapat dihapus: " + e.getMessage();
            }
        }
        return fallback.hapusKamar(kodeKamar);
    }

    private void simpanFasilitasKamar(Connection conn, String kodeKamar, List<Integer> idFasilitasList) throws SQLException {
        try (PreparedStatement del = conn.prepareStatement("DELETE FROM fasilitas_kamar WHERE kamar_kode_kamar = ?")) {
            del.setString(1, kodeKamar);
            del.executeUpdate();
        }
        if (idFasilitasList != null && !idFasilitasList.isEmpty()) {
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO fasilitas_kamar (kamar_kode_kamar, fasilitas_id_fasilitas) VALUES (?, ?)")) {
                for (Integer fid : idFasilitasList) {
                    ins.setString(1, kodeKamar);
                    ins.setInt(2, fid);
                    ins.executeUpdate();
                }
            }
        }
    }

    private Kamar mapResultSetToKamar(ResultSet rs) throws SQLException {
        Kamar k = new Kamar(
                rs.getString("kode_kamar"),
                rs.getString("tipe"),
                rs.getInt("harga"),
                rs.getString("status"),
                rs.getDate("terisi_hingga"),
                rs.getString("deskripsi")
        );

        String fasText = rs.getString("daftar_fasilitas");
        if (fasText != null && !fasText.trim().isEmpty()) {
            k.setFasilitas(Arrays.asList(fasText.split(",\\s*")));
        }
        String fasIds = rs.getString("id_fasilitas_list");
        if (fasIds != null && !fasIds.trim().isEmpty()) {
            List<Integer> idList = new ArrayList<>();
            for (String s : fasIds.split(",")) {
                try { idList.add(Integer.parseInt(s.trim())); } catch (NumberFormatException ignored) {}
            }
            k.setIdFasilitasList(idList);
        }
        int jmlPending = rs.getInt("jml_pending");
        k.setAdaPending("tersedia".equalsIgnoreCase(k.getStatus()) && jmlPending > 0);
        k.setPendingUserId(rs.getInt("pending_user_id"));
        k.setJmlBooking(rs.getInt("jml_booking"));
        return k;
    }

    private void handleSqlError(SQLException e, String method) {
        if (e.getSQLState() != null && e.getSQLState().startsWith("08")) {
            db.markDisconnected(e.getMessage());
        }
        System.err.println("[KamarDAO] Galat SQL " + method + ": " + e.getMessage());
    }
}
