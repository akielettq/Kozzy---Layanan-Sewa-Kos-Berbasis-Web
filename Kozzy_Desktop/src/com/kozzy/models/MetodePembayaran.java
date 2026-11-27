package com.kozzy.models;

/**
 * Model Enkapsulasi untuk Entitas Metode Pembayaran.
 */
public class MetodePembayaran {
    private int idMetode;
    private String namaMetode;
    private String nomorTujuan;
    private String kategori; // "bank", "ewallet", "qris"

    public MetodePembayaran() {}

    public MetodePembayaran(int idMetode, String namaMetode, String nomorTujuan) {
        this(idMetode, namaMetode, nomorTujuan, tebakKategori(namaMetode));
    }

    public MetodePembayaran(int idMetode, String namaMetode, String nomorTujuan, String kategori) {
        this.idMetode = idMetode;
        this.namaMetode = namaMetode;
        this.nomorTujuan = nomorTujuan;
        this.kategori = (kategori != null && !kategori.trim().isEmpty()) ? kategori.trim().toLowerCase() : tebakKategori(namaMetode);
    }

    private static String tebakKategori(String nama) {
        if (nama == null) return "bank";
        String low = nama.toLowerCase();
        if (low.contains("qris")) return "qris";
        if (low.contains("gopay") || low.contains("dana") || low.contains("ovo") || low.contains("e-wallet") || low.contains("shopee")) {
            return "ewallet";
        }
        return "bank";
    }

    public String getNamaPendek() {
        if (namaMetode == null) return "-";
        String pendek = namaMetode.replaceFirst("(?i)^(Transfer( Bank)?|E-Wallet)\\s+", "").trim();
        return pendek.isEmpty() ? namaMetode : pendek;
    }

    public int getIdMetode() { return idMetode; }
    public void setIdMetode(int idMetode) { this.idMetode = idMetode; }

    public String getNamaMetode() { return namaMetode; }
    public void setNamaMetode(String namaMetode) { this.namaMetode = namaMetode; }

    public String getNomorTujuan() { return nomorTujuan; }
    public void setNomorTujuan(String nomorTujuan) { this.nomorTujuan = nomorTujuan; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    @Override
    public String toString() {
        return getNamaPendek() + " — " + nomorTujuan;
    }
}
