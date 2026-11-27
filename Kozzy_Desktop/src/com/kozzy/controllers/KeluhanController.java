package com.kozzy.controllers;

import com.kozzy.dao.impl.KeluhanDAOImpl;
import com.kozzy.dao.interfaces.IKeluhanDAO;
import com.kozzy.models.Keluhan;
import com.kozzy.utils.ImageHelper;

import java.util.List;

/**
 * KeluhanController: Mengelola laporan keluhan/kerusakan oleh penghuni dan penanganannya oleh admin.
 */
public class KeluhanController {
    public static final int MAKS_KELUHAN_AKTIF = 3;
    public static final int MIN_KARAKTER = 10;
    public static final int MAKS_KARAKTER = 500;

    private final IKeluhanDAO keluhanDAO;

    public KeluhanController() {
        this.keluhanDAO = new KeluhanDAOImpl();
    }

    public List<Keluhan> getKeluhanPenghuni(int idPengguna) {
        return keluhanDAO.getByPengguna(idPengguna);
    }

    public int countAktifPenghuni(int idPengguna) {
        return keluhanDAO.countAktifByPengguna(idPengguna);
    }

    public String kirimKeluhan(int idPengguna, String kodeKamar, String kategori, String deskripsi, String fotoPath) {
        if (kodeKamar == null || kodeKamar.trim().isEmpty()) {
            return "Laporan hanya dapat dibuat oleh penghuni dengan sewa yang sedang berjalan.";
        }
        int aktif = keluhanDAO.countAktifByPengguna(idPengguna);
        if (aktif >= MAKS_KELUHAN_AKTIF) {
            return "Kamu masih memiliki " + aktif + " laporan yang belum selesai. Tunggu ditangani sebelum membuat laporan baru.";
        }
        if (kategori == null || !Keluhan.opsiKategori().containsKey(kategori.trim().toLowerCase())) {
            return "Pilih kategori keluhan terlebih dahulu.";
        }
        String descClean = deskripsi != null ? deskripsi.replace("\r\n", "\n").replaceAll("[ \\t]+", " ").trim() : "";
        if (descClean.length() < MIN_KARAKTER) {
            return "Jelaskan keluhanmu minimal " + MIN_KARAKTER + " karakter agar mudah ditangani.";
        }
        if (descClean.length() > MAKS_KARAKTER) {
            return "Deskripsi keluhan maksimal " + MAKS_KARAKTER + " karakter.";
        }

        if (fotoPath != null && !fotoPath.trim().isEmpty()) {
            String errFoto = ImageHelper.validateUploadImage(fotoPath);
            if (errFoto != null) {
                return errFoto;
            }
        }

        Keluhan kl = new Keluhan();
        kl.setIdPengguna(idPengguna);
        kl.setKodeKamar(kodeKamar);
        kl.setKategori(kategori.trim().toLowerCase());
        kl.setDeskripsi(descClean);
        return keluhanDAO.createKeluhan(kl, fotoPath) ? null : "Gagal mengirim laporan keluhan.";
    }

    public List<Keluhan> getAllKeluhan(String statusFilter) {
        return keluhanDAO.getAllKeluhan(statusFilter);
    }

    public int countKeluhanBaru() {
        return keluhanDAO.countKeluhanBaru();
    }

    public String updateStatusKeluhan(int idKeluhan, String statusBaru, String catatanAdmin) {
        if (statusBaru == null || (!"baru".equals(statusBaru) && !"diproses".equals(statusBaru) && !"selesai".equals(statusBaru))) {
            return "Status keluhan tidak valid.";
        }
        String cat = catatanAdmin != null ? catatanAdmin.trim() : "";
        if (cat.length() > MAKS_KARAKTER) {
            return "Catatan admin maksimal " + MAKS_KARAKTER + " karakter.";
        }
        return keluhanDAO.updateStatusKeluhan(idKeluhan, statusBaru, cat)
                ? null : "Gagal memperbarui status keluhan.";
    }
}
