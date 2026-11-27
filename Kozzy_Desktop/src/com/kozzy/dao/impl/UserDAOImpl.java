package com.kozzy.dao.impl;

import com.kozzy.config.DatabaseConnection;
import com.kozzy.dao.interfaces.IUserDAO;
import com.kozzy.models.Admin;
import com.kozzy.models.Pencari;
import com.kozzy.models.Pengguna;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UserDAOImpl: Mengelola akun Pengguna (termasuk data diri & wali sesuai Kozzy_PHP).
 */
public class UserDAOImpl implements IUserDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();
    private final OfflineFallback fallback = OfflineFallback.getInstance();

    @Override
    public Pengguna findByEmail(String email) {
        if (db.isConnected()) {
            String sql = "SELECT * FROM pengguna WHERE LOWER(email) = LOWER(?)";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, email);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) return mapUser(rs);
                    }
                }
                return null;
            } catch (SQLException e) {
                handleSqlError(e, "findByEmail");
            }
        }
        return fallback.findUserByEmail(email);
    }

    @Override
    public Pengguna findById(int idPengguna) {
        if (db.isConnected()) {
            String sql = "SELECT * FROM pengguna WHERE id_pengguna = ?";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, idPengguna);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) return mapUser(rs);
                    }
                }
                return null;
            } catch (SQLException e) {
                handleSqlError(e, "findById");
            }
        }
        return fallback.findUserById(idPengguna);
    }

    @Override
    public boolean emailExists(String email) {
        return findByEmail(email) != null;
    }

    @Override
    public boolean register(Pengguna user) {
        if (db.isConnected()) {
            String sql = "INSERT INTO pengguna (nama, email, password, no_telepon, peran, " +
                         "jenis_kelamin, asal_daerah, status_penghuni, instansi, nama_wali, no_hp_wali) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, user.getNama());
                    ps.setString(2, user.getEmail().toLowerCase());
                    ps.setString(3, user.getPassword());
                    ps.setString(4, user.getNoTelepon());
                    ps.setString(5, user.getPeran());
                    ps.setString(6, user.getJenisKelamin());
                    ps.setString(7, user.getAsalDaerah());
                    ps.setString(8, user.getStatusPenghuni());
                    ps.setString(9, user.getInstansi());
                    ps.setString(10, user.getNamaWali());
                    ps.setString(11, user.getNoHpWali());

                    int affected = ps.executeUpdate();
                    if (affected > 0) {
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) user.setIdPengguna(rs.getInt(1));
                        }
                        fallback.addUser(user);
                        return true;
                    }
                }
                return false;
            } catch (SQLException e) {
                handleSqlError(e, "register");
            }
        }
        return fallback.addUser(user);
    }

    @Override
    public boolean updateDataDiri(Pengguna user) {
        if (db.isConnected()) {
            String sql = "UPDATE pengguna SET no_telepon = ?, jenis_kelamin = ?, asal_daerah = ?, " +
                         "status_penghuni = ?, instansi = ?, nama_wali = ?, no_hp_wali = ? WHERE id_pengguna = ?";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, user.getNoTelepon());
                    ps.setString(2, user.getJenisKelamin());
                    ps.setString(3, user.getAsalDaerah());
                    ps.setString(4, user.getStatusPenghuni());
                    ps.setString(5, user.getInstansi());
                    ps.setString(6, user.getNamaWali());
                    ps.setString(7, user.getNoHpWali());
                    ps.setInt(8, user.getIdPengguna());
                    int rows = ps.executeUpdate();
                    fallback.updateDataDiri(user);
                    return rows > 0;
                }
            } catch (SQLException e) {
                handleSqlError(e, "updateDataDiri");
            }
        }
        return fallback.updateDataDiri(user);
    }

    @Override
    public boolean updatePassword(int idPengguna, String newPassword) {
        if (db.isConnected()) {
            String sql = "UPDATE pengguna SET password = ? WHERE id_pengguna = ?";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, newPassword);
                    ps.setInt(2, idPengguna);
                    int rows = ps.executeUpdate();
                    fallback.updatePassword(idPengguna, newPassword);
                    return rows > 0;
                }
            } catch (SQLException e) {
                handleSqlError(e, "updatePassword");
            }
        }
        return fallback.updatePassword(idPengguna, newPassword);
    }

    @Override
    public List<Pengguna> getAllPencari() {
        if (db.isConnected()) {
            List<Pengguna> list = new ArrayList<>();
            String sql = "SELECT * FROM pengguna WHERE peran = 'pencari' ORDER BY nama ASC";
            try {
                Connection conn = db.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapUser(rs));
                    }
                }
                return list;
            } catch (SQLException e) {
                handleSqlError(e, "getAllPencari");
            }
        }
        return fallback.getAllPencari();
    }

    private Pengguna mapUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_pengguna");
        String nama = rs.getString("nama");
        String mail = rs.getString("email");
        String pass = rs.getString("password");
        String telp = rs.getString("no_telepon");
        String peran = rs.getString("peran");

        Pengguna u = "admin".equalsIgnoreCase(peran)
                ? new Admin(id, nama, mail, pass, telp)
                : new Pencari(id, nama, mail, pass, telp);

        u.setJenisKelamin(getOptionalString(rs, "jenis_kelamin"));
        u.setAsalDaerah(getOptionalString(rs, "asal_daerah"));
        u.setStatusPenghuni(getOptionalString(rs, "status_penghuni"));
        u.setInstansi(getOptionalString(rs, "instansi"));
        u.setNamaWali(getOptionalString(rs, "nama_wali"));
        u.setNoHpWali(getOptionalString(rs, "no_hp_wali"));
        return u;
    }

    private String getOptionalString(ResultSet rs, String col) {
        try {
            return rs.getString(col);
        } catch (SQLException ignored) {
            return null;
        }
    }

    private void handleSqlError(SQLException e, String method) {
        if (e.getSQLState() != null && e.getSQLState().startsWith("08")) {
            db.markDisconnected(e.getMessage());
        }
        System.err.println("[UserDAO] Galat SQL " + method + ": " + e.getMessage());
    }
}
