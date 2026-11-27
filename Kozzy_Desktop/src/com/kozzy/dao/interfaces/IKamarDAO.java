package com.kozzy.dao.interfaces;

import com.kozzy.models.Fasilitas;
import com.kozzy.models.Kamar;
import java.sql.Date;
import java.util.List;

public interface IKamarDAO {
    List<Kamar> getAllKamar(String filterTipe);
    Kamar getByKode(String kodeKamar);
    boolean updateStatus(String kodeKamar, String status, Date terisiHingga);
    boolean updateStatus(String kodeKamar, String status);
    void updateExpiredRooms();
    List<Fasilitas> getAllFasilitas();
    String tambahKamar(Kamar kamar, List<Integer> idFasilitasList);
    String ubahKamar(Kamar kamar, List<Integer> idFasilitasList);
    String hapusKamar(String kodeKamar);
}
