package app.repository;

import app.model.User;

import java.io.IOException;

/**
 * Abstraksi media penyimpanan.
 *
 * Implementasi utama aplikasi adalah MySQL/MariaDB ({@link MySqlDataRepository}).
 * CSV tetap dipertahankan untuk migrasi data lama dan ekspor.
 */
public interface DataRepository {
    void save(User user) throws IOException;

    User load() throws IOException;

    /**
     * Lokasi/identitas media penyimpanan yang aman ditampilkan ke pengguna
     * (tanpa password).
     */
    default String getLokasiData() {
        return "-";
    }
}
