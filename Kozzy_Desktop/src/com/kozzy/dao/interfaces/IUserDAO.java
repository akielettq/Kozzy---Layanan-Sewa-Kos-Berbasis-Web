package com.kozzy.dao.interfaces;

import com.kozzy.models.Pengguna;
import java.util.List;

public interface IUserDAO {
    Pengguna findByEmail(String email);
    Pengguna findById(int idPengguna);
    boolean register(Pengguna user);
    boolean emailExists(String email);
    boolean updateDataDiri(Pengguna user);
    boolean updatePassword(int idPengguna, String newPassword);
    List<Pengguna> getAllPencari();
}
