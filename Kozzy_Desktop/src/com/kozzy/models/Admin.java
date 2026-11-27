package com.kozzy.models;

/**
 * Subclass Admin: mewarisi Pengguna dengan hak akses kelola kamar, keluhan, dan verifikasi booking.
 */
public class Admin extends Pengguna {

    public Admin() {
        super(0, "", "", "", "", "admin");
    }

    public Admin(int idPengguna, String nama, String email, String password, String noTelepon) {
        super(idPengguna, nama, email, password, noTelepon, "admin");
    }

    @Override
    public boolean bisaBooking() {
        return false;
    }

    @Override
    public String getRoleDisplayName() {
        return "Administrator";
    }
}
