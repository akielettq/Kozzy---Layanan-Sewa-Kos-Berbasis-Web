package com.kozzy.controllers;

import com.kozzy.dao.impl.KamarDAOImpl;
import com.kozzy.dao.interfaces.IKamarDAO;
import com.kozzy.models.Fasilitas;
import com.kozzy.models.Kamar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * KamarController: Mengelola pengambilan, filter tipe/status, pencarian, dan pengurutan 40 kamar.
 */
public class KamarController {
    private final IKamarDAO kamarDAO;

    public KamarController() {
        this.kamarDAO = new KamarDAOImpl();
    }

    public List<Kamar> getAllKamar() {
        return kamarDAO.getAllKamar("semua");
    }

    public List<Fasilitas> getAllFasilitas() {
        return kamarDAO.getAllFasilitas();
    }

    public List<Kamar> filterAndSortKamar(List<Kamar> source, String tipeFilter,
                                          boolean hanyaTersedia, String urut, String keyword) {
        List<Kamar> result = new ArrayList<>();
        if (source == null) return result;

        String tipe = tipeFilter != null ? tipeFilter.trim().toLowerCase() : "semua";
        String kw = keyword != null ? keyword.trim().toLowerCase() : "";

        for (Kamar k : source) {
            if (!"semua".equals(tipe) && (k.getTipe() == null || !k.getTipe().equalsIgnoreCase(tipe))) {
                continue;
            }
            if (hanyaTersedia && !k.isTersedia()) {
                continue;
            }
            if (!kw.isEmpty()) {
                String kode = k.getKodeKamar() != null ? k.getKodeKamar().toLowerCase() : "";
                String desk = k.getDeskripsi() != null ? k.getDeskripsi().toLowerCase() : "";
                String fas = k.getFasilitasText().toLowerCase();
                String tingkat = k.getTingkat().toLowerCase();
                if (!kode.contains(kw) && !desk.contains(kw) && !fas.contains(kw) && !tingkat.contains(kw)) {
                    continue;
                }
            }
            result.add(k);
        }

        String sortMode = urut != null ? urut.trim().toLowerCase() : "kode";
        result.sort(Comparator.comparingInt(this::statusRank).thenComparing((a, b) -> {
            if ("termurah".equals(sortMode)) {
                int cmp = Integer.compare(a.getHarga(), b.getHarga());
                if (cmp != 0) return cmp;
            } else if ("termahal".equals(sortMode)) {
                int cmp = Integer.compare(b.getHarga(), a.getHarga());
                if (cmp != 0) return cmp;
            }
            return a.getKodeKamar().compareToIgnoreCase(b.getKodeKamar());
        }));

        return result;
    }

    private int statusRank(Kamar k) {
        if ("terisi".equalsIgnoreCase(k.getStatus())) return 3;
        if ("pemeliharaan".equalsIgnoreCase(k.getStatus())) return 2;
        if (k.isAdaPending()) return 1;
        return 0;
    }

    public Kamar getByKode(String kodeKamar) {
        if (kodeKamar == null || kodeKamar.trim().isEmpty()) {
            return null;
        }
        return kamarDAO.getByKode(kodeKamar.trim());
    }
}
