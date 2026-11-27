package com.kozzy.models;

import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Model Enkapsulasi untuk Entitas Keluhan / Laporan Kerusakan Penghuni.
 */
public class Keluhan {
    private int idKeluhan;
    private int idPengguna;
    private String kodeKamar;
    private String kategori;     // ac, listrik, air, wifi, furnitur, kebersihan, lainnya
    private String deskripsi;
    private String foto;
    private String status;       // baru, diproses, selesai
    private String catatanAdmin;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Relasi tampilan admin
    private String namaPenghuni;
    private String noTeleponPenghuni;
    private String tipeKamar;

    public Keluhan() {}

    public Keluhan(int idKeluhan, int idPengguna, String kodeKamar, String kategori,
                   String deskripsi, String foto, String status, String catatanAdmin,
                   Timestamp createdAt, Timestamp updatedAt) {
        this.idKeluhan = idKeluhan;
        this.idPengguna = idPengguna;
        this.kodeKamar = kodeKamar;
        this.kategori = kategori;
        this.deskripsi = deskripsi;
        this.foto = foto;
        this.status = status;
        this.catatanAdmin = catatanAdmin;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Map<String, String> opsiKategori() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("ac", "AC / pendingin");
        map.put("listrik", "Listrik & lampu");
        map.put("air", "Air & kamar mandi");
        map.put("wifi", "Wi-Fi");
        map.put("furnitur", "Furnitur (kasur, lemari, meja)");
        map.put("kebersihan", "Kebersihan");
        map.put("lainnya", "Lainnya");
        return map;
    }

    public String getLabelKategori() {
        return opsiKategori().getOrDefault(kategori != null ? kategori.toLowerCase() : "", kategori != null ? kategori : "-");
    }

    public String getLabelStatus() {
        if (status == null) return "-";
        switch (status.toLowerCase()) {
            case "baru": return "Baru";
            case "diproses": return "Diproses";
            case "selesai": return "Selesai";
            default: return status;
        }
    }

    public int getIdKeluhan() { return idKeluhan; }
    public void setIdKeluhan(int idKeluhan) { this.idKeluhan = idKeluhan; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public String getKodeKamar() { return kodeKamar; }
    public void setKodeKamar(String kodeKamar) { this.kodeKamar = kodeKamar; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCatatanAdmin() { return catatanAdmin; }
    public void setCatatanAdmin(String catatanAdmin) { this.catatanAdmin = catatanAdmin; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getNamaPenghuni() { return namaPenghuni; }
    public void setNamaPenghuni(String namaPenghuni) { this.namaPenghuni = namaPenghuni; }

    public String getNoTeleponPenghuni() { return noTeleponPenghuni; }
    public void setNoTeleponPenghuni(String noTeleponPenghuni) { this.noTeleponPenghuni = noTeleponPenghuni; }

    public String getTipeKamar() { return tipeKamar; }
    public void setTipeKamar(String tipeKamar) { this.tipeKamar = tipeKamar; }
}
