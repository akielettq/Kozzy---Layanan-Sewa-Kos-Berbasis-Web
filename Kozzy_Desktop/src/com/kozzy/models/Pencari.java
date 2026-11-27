package com.kozzy.models;

/**
 * Subclass Pencari: mewarisi Pengguna dengan hak akses pemesanan kamar kos dan laporan keluhan.
 */
public class Pencari extends Pengguna {

    public Pencari() {
        super(0, "", "", "", "", "pencari");
    }

    public Pencari(int idPengguna, String nama, String email, String password, String noTelepon) {
        super(idPengguna, nama, email, password, noTelepon, "pencari");
    }

    public Pencari(int idPengguna, String nama, String email, String password, String noTelepon,
                   String jenisKelamin, String asalDaerah, String statusPenghuni,
                   String instansi, String namaWali, String noHpWali) {
        super(idPengguna, nama, email, password, noTelepon, "pencari");
        setJenisKelamin(jenisKelamin);
        setAsalDaerah(asalDaerah);
        setStatusPenghuni(statusPenghuni);
        setInstansi(instansi);
        setNamaWali(namaWali);
        setNoHpWali(noHpWali);
    }

    @Override
    public boolean bisaBooking() {
        return true;
    }

    @Override
    public String getRoleDisplayName() {
        return "Pencari Kos";
    }
}
