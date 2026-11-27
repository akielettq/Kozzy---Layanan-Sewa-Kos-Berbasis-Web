package com.kozzy.dao.impl;

import com.kozzy.config.DatabaseConnection;
import com.kozzy.dao.interfaces.IKeluhanDAO;
import com.kozzy.models.Keluhan;
import com.kozzy.utils.ImageHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * KeluhanDAOImpl: Mengelola laporan keluhan penghuni dan penanganan admin di MySQL (tabel keluhan).
 */
public class KeluhanDAOImpl implements IKeluhanDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();
    private final OfflineFallback fallback = OfflineFallback.getInstance();

    @Override
    public List<Keluhan> getByPengguna(int idPengguna) {
        if (db.isConnected()) {
            List<Keluhan> list = new ArrayList<>();
            String sql = "SELECT kl.*, u.nama AS nama_penghuni, u.no_telepon, k.tipe AS tipe_kamar " +
                         "FROM keluhan kl " +
                         "JOIN pengguna u ON kl.id_pengguna = u.id_pengguna " +
                         "JOIN kamar k ON kl.kode_kamar = k.kode_kamar " +
                         "WHERE kl.id_pengguna = ? ORDER BY kl.created_at DESC, kl.id_keluhan DESC";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, idPengguna);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) list.add(mapKeluhan(rs));
                    }
                }
                return list;
            } catch (SQLException e) {
                handleSqlError(e, "getByPengguna");
            }
        }
        return fallback.getKeluhanByPengguna(idPengguna);
    }

    @Override
    public int countAktifByPengguna(int idPengguna) {
        if (db.isConnected()) {
            String sql = "SELECT COUNT(*) FROM keluhan WHERE id_pengguna = ? AND status <> 'selesai'";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, idPengguna);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) return rs.getInt(1);
                    }
                }
                return 0;
            } catch (SQLException e) {
                handleSqlError(e, "countAktifByPengguna");
            }
        }
        return fallback.countAktifKeluhanByPengguna(idPengguna);
    }

    @Override
    public boolean createKeluhan(Keluhan keluhan, String fotoSourcePath) {
        String storedFoto = null;
        if (fotoSourcePath != null && !fotoSourcePath.trim().isEmpty()) {
            String[] copied = ImageHelper.copyUploadedImage(fotoSourcePath, "keluhan");
            if (copied[0] != null) {
                storedFoto = copied[0];
            }
        }

        if (db.isConnected()) {
            String sql = "INSERT INTO keluhan (id_pengguna, kode_kamar, kategori, deskripsi, foto) VALUES (?, ?, ?, ?, ?)";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, keluhan.getIdPengguna());
                    ps.setString(2, keluhan.getKodeKamar());
                    ps.setString(3, keluhan.getKategori());
                    ps.setString(4, keluhan.getDeskripsi());
                    ps.setString(5, storedFoto);
                    int rows = ps.executeUpdate();
                    if (rows > 0) {
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) keluhan.setIdKeluhan(rs.getInt(1));
                        }
                        fallback.createKeluhan(keluhan, storedFoto);
                        return true;
                    }
                }
                return false;
            } catch (SQLException e) {
                handleSqlError(e, "createKeluhan");
                return false;
            }
        }
        return fallback.createKeluhan(keluhan, storedFoto != null ? storedFoto : fotoSourcePath);
    }

    @Override
    public List<Keluhan> getAllKeluhan(String statusFilter) {
        if (db.isConnected()) {
            List<Keluhan> list = new ArrayList<>();
            boolean hasFilter = (statusFilter != null && !statusFilter.isEmpty() && !"semua".equalsIgnoreCase(statusFilter));
            String sql = "SELECT kl.*, u.nama AS nama_penghuni, u.no_telepon, k.tipe AS tipe_kamar " +
                         "FROM keluhan kl " +
                         "JOIN pengguna u ON kl.id_pengguna = u.id_pengguna " +
                         "JOIN kamar k ON kl.kode_kamar = k.kode_kamar " +
                         (hasFilter ? "WHERE kl.status = ? " : "") +
                         "ORDER BY FIELD(kl.status, 'baru', 'diproses', 'selesai'), kl.created_at DESC, kl.id_keluhan DESC";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    if (hasFilter) ps.setString(1, statusFilter.toLowerCase());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) list.add(mapKeluhan(rs));
                    }
                }
                return list;
            } catch (SQLException e) {
                handleSqlError(e, "getAllKeluhan");
            }
        }
        return fallback.getAllKeluhan(statusFilter);
    }

    @Override
    public int countKeluhanBaru() {
        if (db.isConnected()) {
            String sql = "SELECT COUNT(*) FROM keluhan WHERE status = 'baru'";
            try {
                Connection conn = db.getConnection();
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) return rs.getInt(1);
                }
            } catch (SQLException e) {
                handleSqlError(e, "countKeluhanBaru");
            }
        }
        return fallback.countKeluhanBaru();
    }

    @Override
    public boolean updateStatusKeluhan(int idKeluhan, String statusBaru, String catatanAdmin) {
        if (db.isConnected()) {
            String sql = "UPDATE keluhan SET status = ?, catatan_admin = ?, updated_at = NOW() WHERE id_keluhan = ?";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, statusBaru.toLowerCase());
                    ps.setString(2, catatanAdmin != null && !catatanAdmin.trim().isEmpty() ? catatanAdmin.trim() : null);
                    ps.setInt(3, idKeluhan);
                    int rows = ps.executeUpdate();
                    fallback.updateStatusKeluhan(idKeluhan, statusBaru, catatanAdmin);
                    return rows > 0;
                }
            } catch (SQLException e) {
                handleSqlError(e, "updateStatusKeluhan");
                return false;
            }
        }
        return fallback.updateStatusKeluhan(idKeluhan, statusBaru, catatanAdmin);
    }

    private Keluhan mapKeluhan(ResultSet rs) throws SQLException {
        Keluhan kl = new Keluhan(
                rs.getInt("id_keluhan"),
                rs.getInt("id_pengguna"),
                rs.getString("kode_kamar"),
                rs.getString("kategori"),
                rs.getString("deskripsi"),
                rs.getString("foto"),
                rs.getString("status"),
                rs.getString("catatan_admin"),
                rs.getTimestamp("created_at"),
                rs.getTimestamp("updated_at")
        );
        kl.setNamaPenghuni(rs.getString("nama_penghuni"));
        kl.setNoTeleponPenghuni(rs.getString("no_telepon"));
        kl.setTipeKamar(rs.getString("tipe_kamar"));
        return kl;
    }

    private void handleSqlError(SQLException e, String method) {
        if (e.getSQLState() != null && e.getSQLState().startsWith("08")) {
            db.markDisconnected(e.getMessage());
        }
        System.err.println("[KeluhanDAO] Galat SQL " + method + ": " + e.getMessage());
    }
}
