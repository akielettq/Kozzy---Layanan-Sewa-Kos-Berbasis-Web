package com.kozzy.dao.interfaces;

import com.kozzy.models.Booking;
import java.util.List;

public interface IBookingDAO {
    boolean createBooking(Booking booking, String proofFilePath);
    List<Booking> getByPengguna(int idPengguna);
    List<Booking> getAllBookings(String filterStatus);
    boolean approveBooking(String idBooking, int idAdmin);
    boolean approveBooking(String idBooking, String catatan, int idAdmin);
    boolean rejectBooking(String idBooking, String alasan, int idAdmin);
    boolean cancelBooking(String idBooking, int idPengguna);
    int expireOldPendingBookings();
    boolean hasActiveBooking(int idPengguna);
    boolean hasPendingBookingForRoom(String kodeKamar);
    Booking getSewaBerjalan(int idPengguna);
    Booking getById(String idBooking);
    boolean idBookingExists(String idBooking);
}
