package com.kozzy.controllers;

import com.kozzy.config.SessionManager;
import com.kozzy.dao.impl.UserDAOImpl;
import com.kozzy.dao.interfaces.IUserDAO;
import com.kozzy.models.Pencari;
import com.kozzy.models.Pengguna;

/**
 * AuthController: Mengelola autentikasi, pendaftaran 3-bagian, data diri, dan ubah password.
 */
public class AuthController {
    private final IUserDAO userDAO;
    private final SessionManager sessionManager;

    public AuthController() {
        this.userDAO = new UserDAOImpl();
        this.sessionManager = SessionManager.getInstance();
    }

    public boolean login(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return false;
        }
        Pengguna user = userDAO.findByEmail(email.trim().toLowerCase());
        if (user != null && user.getPassword().equals(password.trim())) {
            sessionManager.setCurrentUser(user);
            return true;
        }
        return false;
    }

    public static String bersihkanNomorHp(String nomor) {
        if (nomor == null) return "";
        String n = nomor.trim().replaceAll("[^0-9+]", "");
        if (n.startsWith("+62")) n = "0" + n.substring(3);
        else if (n.startsWith("62")) n = "0" + n.substring(2);
        return n.replaceAll("\\D", "");
    }

    public static boolean nomorHpValid(String nomor) {
        return nomor != null && nomor.matches("^08[0-9]{8,12}$");
    }

    public static String validasiDataDiri(String telpClean, String jk, String asal,
                                          String statusPenghuni, String instansi,
                                          String namaWali, String hpWaliClean) {
        if (!nomorHpValid(telpClean)) {
            return "No. WhatsApp harus diawali 08 dan terdiri dari 10-14 digit.";
        }
        if (!"L".equals(jk) && !"P".equals(jk)) {
            return "Pilih jenis kelamin terlebih dahulu.";
        }
        if (asal == null || asal.trim().length() < 3 || asal.trim().length() > 100) {
            return "Asal daerah wajib diisi (3-100 karakter), contoh: Pekanbaru, Riau.";
        }
        if (!"mahasiswa".equals(statusPenghuni) && !"pekerja".equals(statusPenghuni) && !"lainnya".equals(statusPenghuni)) {
            return "Pilih status penghuni: Mahasiswa, Pekerja, atau Lainnya.";
        }
        String inst = instansi != null ? instansi.trim() : "";
        if (!"lainnya".equals(statusPenghuni) && inst.length() < 2) {
            return "mahasiswa".equals(statusPenghuni) ? "Nama kampus wajib diisi." : "Nama tempat kerja wajib diisi.";
        }
        if (inst.length() > 100) {
            return "Nama kampus / tempat kerja maksimal 100 karakter.";
        }
        if (namaWali == null || namaWali.trim().length() < 3 || namaWali.trim().length() > 100) {
            return "Nama wali wajib diisi (minimal 3 karakter).";
        }
        if (!nomorHpValid(hpWaliClean)) {
            return "No. HP wali harus diawali 08 dan terdiri dari 10-14 digit.";
        }
        if (hpWaliClean.equals(telpClean)) {
            return "No. HP wali harus berbeda dengan No. WhatsApp kamu.";
        }
        return null;
    }

    public String register(String nama, String email, String sandi, String sandi2,
                           String telp, String jenisKelamin, String asalDaerah,
                           String statusPenghuni, String instansi,
                           String namaWali, String noHpWali) {
        String cleanNama = nama != null ? nama.trim() : "";
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        String cleanSandi = sandi != null ? sandi.trim() : "";
        String cleanSandi2 = sandi2 != null ? sandi2.trim() : "";
        String cleanTelp = bersihkanNomorHp(telp);
        String cleanHpWali = bersihkanNomorHp(noHpWali);
        String cleanAsal = asalDaerah != null ? asalDaerah.trim().replaceAll("\\s+", " ") : "";
        String cleanInst = instansi != null ? instansi.trim().replaceAll("\\s+", " ") : "";
        String cleanWali = namaWali != null ? namaWali.trim().replaceAll("\\s+", " ") : "";

        if (cleanNama.length() < 3) {
            return "Nama lengkap minimal 3 karakter.";
        }
        if (!cleanEmail.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,6}$")) {
            return "Format email belum benar.";
        }
        if (cleanSandi.length() < 6) {
            return "Password minimal 6 karakter.";
        }
        if (!cleanSandi.equals(cleanSandi2)) {
            return "Konfirmasi password belum sama dengan password.";
        }
        String errDiri = validasiDataDiri(cleanTelp, jenisKelamin, cleanAsal, statusPenghuni, cleanInst, cleanWali, cleanHpWali);
        if (errDiri != null) {
            return errDiri;
        }
        if (userDAO.emailExists(cleanEmail)) {
            return "Email sudah terdaftar. Silakan masuk.";
        }

        Pencari pencari = new Pencari(
                0, cleanNama, cleanEmail, cleanSandi, cleanTelp,
                jenisKelamin, cleanAsal, statusPenghuni,
                cleanInst.isEmpty() ? null : cleanInst,
                cleanWali, cleanHpWali
        );
        if (userDAO.register(pencari)) {
            sessionManager.setCurrentUser(pencari);
            return null;
        }
        return "Terjadi kesalahan sistem saat menyimpan akun.";
    }

    public String updateDataDiri(Pengguna current, String telp, String jenisKelamin,
                                 String asalDaerah, String statusPenghuni,
                                 String instansi, String namaWali, String noHpWali) {
        if (current == null) return "Sesi login berakhir.";
        String jkFinal = (current.getJenisKelamin() != null && !current.getJenisKelamin().isEmpty())
                ? current.getJenisKelamin() : jenisKelamin;
        String cleanTelp = bersihkanNomorHp(telp);
        String cleanHpWali = bersihkanNomorHp(noHpWali);
        String cleanAsal = asalDaerah != null ? asalDaerah.trim().replaceAll("\\s+", " ") : "";
        String cleanInst = instansi != null ? instansi.trim().replaceAll("\\s+", " ") : "";
        String cleanWali = namaWali != null ? namaWali.trim().replaceAll("\\s+", " ") : "";

        String err = validasiDataDiri(cleanTelp, jkFinal, cleanAsal, statusPenghuni, cleanInst, cleanWali, cleanHpWali);
        if (err != null) return err;

        current.setNoTelepon(cleanTelp);
        current.setJenisKelamin(jkFinal);
        current.setAsalDaerah(cleanAsal);
        current.setStatusPenghuni(statusPenghuni);
        current.setInstansi(cleanInst.isEmpty() ? null : cleanInst);
        current.setNamaWali(cleanWali);
        current.setNoHpWali(cleanHpWali);

        if (userDAO.updateDataDiri(current)) {
            sessionManager.setCurrentUser(current);
            return null;
        }
        return "Gagal menyimpan data diri.";
    }

    public String ubahPassword(Pengguna current, String sandiLama, String sandiBaru, String sandiUlang) {
        if (current == null) return "Sesi login berakhir.";
        Pengguna fresh = userDAO.findById(current.getIdPengguna());
        if (fresh == null || !fresh.getPassword().equals(sandiLama != null ? sandiLama.trim() : "")) {
            return "Password lama tidak sesuai.";
        }
        String baru = sandiBaru != null ? sandiBaru.trim() : "";
        String ulang = sandiUlang != null ? sandiUlang.trim() : "";
        if (baru.length() < 6) {
            return "Password baru minimal 6 karakter.";
        }
        if (baru.equals(fresh.getPassword())) {
            return "Password baru harus berbeda dari password lama.";
        }
        if (!baru.equals(ulang)) {
            return "Konfirmasi password baru belum sama.";
        }
        if (userDAO.updatePassword(current.getIdPengguna(), baru)) {
            current.setPassword(baru);
            return null;
        }
        return "Gagal memperbarui password.";
    }

    public Pengguna refreshCurrentUser() {
        Pengguna current = sessionManager.getCurrentUser();
        if (current == null) return null;
        Pengguna fresh = userDAO.findById(current.getIdPengguna());
        if (fresh != null) {
            sessionManager.updateCurrentUserSilently(fresh);
            return fresh;
        }
        return current;
    }

    public void logout() {
        sessionManager.logout();
    }

    public Pengguna getCurrentUser() {
        return sessionManager.getCurrentUser();
    }

    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    public void addSessionListener(SessionManager.SessionListener listener) {
        sessionManager.addSessionListener(listener);
    }
}
