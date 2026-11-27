package com.kozzy.models;

/**
 * Superclass abstrak Pengguna: menerapkan Enkapsulasi, Pewarisan, dan Polimorfisme PBO.
 */
public abstract class Pengguna {
    private int idPengguna;
    private String nama;
    private String email;
    private String password;
    private String noTelepon;
    private String peran; // "admin" atau "pencari"

    // Data diri & wali (sesuai skema kozzy_db.sql / Kozzy_PHP)
    private String jenisKelamin;    // "L" atau "P"
    private String asalDaerah;
    private String statusPenghuni;  // "mahasiswa", "pekerja", "lainnya"
    private String instansi;
    private String namaWali;
    private String noHpWali;

    public Pengguna() {}

    public Pengguna(int idPengguna, String nama, String email, String password, String noTelepon, String peran) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.email = email;
        this.password = password;
        this.noTelepon = noTelepon;
        this.peran = peran;
    }

    public abstract boolean bisaBooking();
    public abstract String getRoleDisplayName();

    public boolean isDataDiriLengkap() {
        return jenisKelamin != null && !jenisKelamin.trim().isEmpty()
                && asalDaerah != null && !asalDaerah.trim().isEmpty()
                && noHpWali != null && !noHpWali.trim().isEmpty();
    }

    public String getTipeKosSesuai() {
        if ("L".equalsIgnoreCase(jenisKelamin)) return "putra";
        if ("P".equalsIgnoreCase(jenisKelamin)) return "putri";
        return null;
    }

    public String getLabelJenisKelamin() {
        if ("L".equalsIgnoreCase(jenisKelamin)) return "Laki-laki";
        if ("P".equalsIgnoreCase(jenisKelamin)) return "Perempuan";
        return "—";
    }

    public String getLabelStatusPenghuni() {
        if ("mahasiswa".equalsIgnoreCase(statusPenghuni)) return "Mahasiswa";
        if ("pekerja".equalsIgnoreCase(statusPenghuni)) return "Pekerja";
        if ("lainnya".equalsIgnoreCase(statusPenghuni)) return "Lainnya";
        return "—";
    }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }

    public String getPeran() { return peran; }
    public void setPeran(String peran) { this.peran = peran; }

    public String getJenisKelamin() { return jenisKelamin; }
    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }

    public String getAsalDaerah() { return asalDaerah; }
    public void setAsalDaerah(String asalDaerah) { this.asalDaerah = asalDaerah; }

    public String getStatusPenghuni() { return statusPenghuni; }
    public void setStatusPenghuni(String statusPenghuni) { this.statusPenghuni = statusPenghuni; }

    public String getInstansi() { return instansi; }
    public void setInstansi(String instansi) { this.instansi = instansi; }

    public String getNamaWali() { return namaWali; }
    public void setNamaWali(String namaWali) { this.namaWali = namaWali; }

    public String getNoHpWali() { return noHpWali; }
    public void setNoHpWali(String noHpWali) { this.noHpWali = noHpWali; }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(this.peran);
    }
}
