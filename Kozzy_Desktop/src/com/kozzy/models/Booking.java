package com.kozzy.models;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Model Enkapsulasi untuk Entitas Booking dengan relasi bisnis lengkap Kozzy_PHP.
 */
public class Booking {
    private String idBooking;
    private Date tanggalMulai;
    private int durasi; // dalam bulan (1..24)
    private String status; // "pending", "approved", "rejected", "cancelled", "expired"
    private String alasan;
    private int idPengguna;
    private String kodeKamar;
    private int idMetode;
    private Timestamp createdAt;

    // Relasi tambahan untuk tampilan View
    private String namaPengguna;
    private String emailPengguna;
    private String noTeleponPengguna;
    private String jenisKelaminPengguna;
    private String asalDaerahPengguna;
    private String statusPenghuniPengguna;
    private String instansiPengguna;
    private String namaWaliPengguna;
    private String noHpWaliPengguna;

    private String tipeKamar;
    private int hargaKamar;
    private String statusKamar;
    private Date terisiHinggaKamar;
    private String namaMetode;
    private String nomorTujuan;
    private String fileBukti;
    private long sisaMenitVerifikasi;

    public Booking() {}

    public Booking(String idBooking, Date tanggalMulai, int durasi, String status, String alasan,
                   int idPengguna, String kodeKamar, int idMetode, Timestamp createdAt) {
        this.idBooking = idBooking;
        this.tanggalMulai = tanggalMulai;
        this.durasi = durasi;
        this.status = status;
        this.alasan = alasan;
        this.idPengguna = idPengguna;
        this.kodeKamar = kodeKamar;
        this.idMetode = idMetode;
        this.createdAt = createdAt;
    }

    public int hitungTotalBiaya() {
        return hargaKamar * durasi;
    }

    public String formatTotalBiaya() {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        return nf.format(hitungTotalBiaya()).replace(",00", "");
    }

    public Date hitungTanggalSelesai() {
        if (tanggalMulai == null) return null;
        LocalDate local = tanggalMulai.toLocalDate().plusMonths(durasi);
        return Date.valueOf(local);
    }

    public boolean isSedangBerjalan() {
        if (!"approved".equalsIgnoreCase(status)) return false;
        if (statusKamar != null && !"terisi".equalsIgnoreCase(statusKamar)) return false;
        if (tanggalMulai == null) return false;
        LocalDate today = LocalDate.now();
        LocalDate start = tanggalMulai.toLocalDate();
        LocalDate end = start.plusMonths(durasi);
        return !today.isBefore(start) && !today.isAfter(end);
    }

    public String getLabelStatus() {
        if (status == null) return "-";
        switch (status.toLowerCase()) {
            case "pending": return "Menunggu Verifikasi";
            case "approved": return "Disetujui";
            case "rejected": return "Ditolak";
            case "cancelled": return "Dibatalkan";
            case "expired": return "Kedaluwarsa";
            default: return status;
        }
    }

    public String getIdBooking() { return idBooking; }
    public void setIdBooking(String idBooking) { this.idBooking = idBooking; }

    public Date getTanggalMulai() { return tanggalMulai; }
    public void setTanggalMulai(Date tanggalMulai) { this.tanggalMulai = tanggalMulai; }

    public int getDurasi() { return durasi; }
    public void setDurasi(int durasi) { this.durasi = durasi; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAlasan() { return alasan; }
    public void setAlasan(String alasan) { this.alasan = alasan; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public String getKodeKamar() { return kodeKamar; }
    public void setKodeKamar(String kodeKamar) { this.kodeKamar = kodeKamar; }

    public int getIdMetode() { return idMetode; }
    public void setIdMetode(int idMetode) { this.idMetode = idMetode; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getNamaPengguna() { return namaPengguna; }
    public void setNamaPengguna(String namaPengguna) { this.namaPengguna = namaPengguna; }

    public String getEmailPengguna() { return emailPengguna; }
    public void setEmailPengguna(String emailPengguna) { this.emailPengguna = emailPengguna; }

    public String getNoTeleponPengguna() { return noTeleponPengguna; }
    public void setNoTeleponPengguna(String noTeleponPengguna) { this.noTeleponPengguna = noTeleponPengguna; }

    public String getJenisKelaminPengguna() { return jenisKelaminPengguna; }
    public void setJenisKelaminPengguna(String jenisKelaminPengguna) { this.jenisKelaminPengguna = jenisKelaminPengguna; }

    public String getAsalDaerahPengguna() { return asalDaerahPengguna; }
    public void setAsalDaerahPengguna(String asalDaerahPengguna) { this.asalDaerahPengguna = asalDaerahPengguna; }

    public String getStatusPenghuniPengguna() { return statusPenghuniPengguna; }
    public void setStatusPenghuniPengguna(String statusPenghuniPengguna) { this.statusPenghuniPengguna = statusPenghuniPengguna; }

    public String getInstansiPengguna() { return instansiPengguna; }
    public void setInstansiPengguna(String instansiPengguna) { this.instansiPengguna = instansiPengguna; }

    public String getNamaWaliPengguna() { return namaWaliPengguna; }
    public void setNamaWaliPengguna(String namaWaliPengguna) { this.namaWaliPengguna = namaWaliPengguna; }

    public String getNoHpWaliPengguna() { return noHpWaliPengguna; }
    public void setNoHpWaliPengguna(String noHpWaliPengguna) { this.noHpWaliPengguna = noHpWaliPengguna; }

    public String getTipeKamar() { return tipeKamar; }
    public void setTipeKamar(String tipeKamar) { this.tipeKamar = tipeKamar; }

    public int getHargaKamar() { return hargaKamar; }
    public void setHargaKamar(int hargaKamar) { this.hargaKamar = hargaKamar; }

    public String getStatusKamar() { return statusKamar; }
    public void setStatusKamar(String statusKamar) { this.statusKamar = statusKamar; }

    public Date getTerisiHinggaKamar() { return terisiHinggaKamar; }
    public void setTerisiHinggaKamar(Date terisiHinggaKamar) { this.terisiHinggaKamar = terisiHinggaKamar; }

    public String getNamaMetode() { return namaMetode; }
    public void setNamaMetode(String namaMetode) { this.namaMetode = namaMetode; }

    public String getNomorTujuan() { return nomorTujuan; }
    public void setNomorTujuan(String nomorTujuan) { this.nomorTujuan = nomorTujuan; }

    public String getFileBukti() { return fileBukti; }
    public void setFileBukti(String fileBukti) { this.fileBukti = fileBukti; }

    public long getSisaMenitVerifikasi() { return sisaMenitVerifikasi; }
    public void setSisaMenitVerifikasi(long sisaMenitVerifikasi) { this.sisaMenitVerifikasi = sisaMenitVerifikasi; }
}
