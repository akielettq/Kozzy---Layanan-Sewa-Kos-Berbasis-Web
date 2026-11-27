package com.kozzy.dao.interfaces;

import com.kozzy.models.Keluhan;
import java.util.List;

public interface IKeluhanDAO {
    List<Keluhan> getByPengguna(int idPengguna);
    int countAktifByPengguna(int idPengguna);
    boolean createKeluhan(Keluhan keluhan, String fotoSourcePath);
    List<Keluhan> getAllKeluhan(String statusFilter);
    int countKeluhanBaru();
    boolean updateStatusKeluhan(int idKeluhan, String statusBaru, String catatanAdmin);
}
