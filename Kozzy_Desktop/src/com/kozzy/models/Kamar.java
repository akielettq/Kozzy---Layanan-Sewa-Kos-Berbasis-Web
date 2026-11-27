package com.kozzy.models;

import java.sql.Date;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Model Enkapsulasi untuk Entitas Kamar.
 */
public class Kamar {
    private String kodeKamar;
    private String tipe; // "putra" atau "putri"
    private int harga;
    private String status; // "tersedia", "terisi", "pemeliharaan"
    private Date terisiHingga;
    private String deskripsi;
    private List<String> fasilitas;
    private List<Integer> idFasilitasList;
    private boolean adaPending;
    private int pendingUserId;
    private int jmlBooking;

    public Kamar() {
        this.fasilitas = new ArrayList<>();
        this.idFasilitasList = new ArrayList<>();
    }

    public Kamar(String kodeKamar, String tipe, int harga, String status, Date terisiHingga, String deskripsi) {
        this.kodeKamar = kodeKamar;
        this.tipe = tipe;
        this.harga = harga;
        this.status = status;
        this.terisiHingga = terisiHingga;
        this.deskripsi = deskripsi;
        this.fasilitas = new ArrayList<>();
        this.idFasilitasList = new ArrayList<>();
    }

    public boolean isTersedia() {
        return "tersedia".equalsIgnoreCase(this.status) && !adaPending;
    }

    public String formatRupiah() {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        String formatted = nf.format(harga);
        return formatted.replace(",00", "") + " / bulan";
    }

    public String getFasilitasText() {
        if (fasilitas == null || fasilitas.isEmpty()) {
            return "Fasilitas standar";
        }
        return String.join(" • ", fasilitas);
    }

    /**
     * Tingkat kamar sesuai logika tingkatKamar() pada Kozzy_PHP/includes/helper.php.
     */
    public String getTingkat() {
        String f = getFasilitasText().toLowerCase();
        boolean kmDalam = f.contains("mandi dalam");
        boolean heater = f.contains("water heater");
        boolean balkon = f.contains("balkon");
        if (kmDalam && (heater || balkon)) return "VIP";
        if (kmDalam) return "Deluxe";
        if (f.contains("ac ") || f.equals("ac") || f.contains(" ac") || f.contains("pendingin ac")) return "Standar";
        return "Ekonomi";
    }

    public List<String> getTagFasilitas() {
        List<String> tags = new ArrayList<>();
        if (fasilitas == null) return tags;
        for (String nama : fasilitas) {
            if (nama == null) continue;
            String low = nama.toLowerCase();
            if ((low.contains("ac ") || low.startsWith("ac")) && !tags.contains("AC")) tags.add("AC");
            else if (low.contains("kipas") && !tags.contains("Kipas")) tags.add("Kipas");
            else if (low.contains("mandi dalam") && !tags.contains("KM Dalam")) tags.add("KM Dalam");
            else if (low.contains("water heater") && !tags.contains("Water Heater")) tags.add("Water Heater");
            else if (low.contains("balkon") && !tags.contains("Balkon")) tags.add("Balkon");
            else if (low.contains("meja belajar") && !tags.contains("Meja Belajar")) tags.add("Meja Belajar");
            else if (low.contains("dapur") && !tags.contains("Dapur")) tags.add("Dapur");
        }
        return tags;
    }

    public String getKodeKamar() { return kodeKamar; }
    public void setKodeKamar(String kodeKamar) { this.kodeKamar = kodeKamar; }

    public String getTipe() { return tipe; }
    public void setTipe(String tipe) { this.tipe = tipe; }

    public int getHarga() { return harga; }
    public void setHarga(int harga) { this.harga = harga; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getTerisiHingga() { return terisiHingga; }
    public void setTerisiHingga(Date terisiHingga) { this.terisiHingga = terisiHingga; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public List<String> getFasilitas() { return fasilitas; }
    public void setFasilitas(List<String> fasilitas) { this.fasilitas = fasilitas != null ? fasilitas : new ArrayList<>(); }

    public List<Integer> getIdFasilitasList() { return idFasilitasList; }
    public void setIdFasilitasList(List<Integer> idFasilitasList) {
        this.idFasilitasList = idFasilitasList != null ? idFasilitasList : new ArrayList<>();
    }

    public boolean isAdaPending() { return adaPending; }
    public void setAdaPending(boolean adaPending) { this.adaPending = adaPending; }

    public int getPendingUserId() { return pendingUserId; }
    public void setPendingUserId(int pendingUserId) { this.pendingUserId = pendingUserId; }

    public int getJmlBooking() { return jmlBooking; }
    public void setJmlBooking(int jmlBooking) { this.jmlBooking = jmlBooking; }

    @Override
    public String toString() {
        return "Kamar " + kodeKamar + " (" + (tipe != null ? tipe.toUpperCase() : "-") + ") - " + formatRupiah();
    }
}
