package app.repository;

import app.model.User;

import java.io.IOException;

/**
 * Abstraksi media penyimpanan. Implementasi saat ini adalah CSV,
 * tetapi antarmuka ini memungkinkan penggantian ke database di masa depan.
 */
public interface DataRepository {
    void save(User user) throws IOException;

    User load() throws IOException;
}
