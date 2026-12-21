package com.dam.ad.service;

import com.dam.ad.dao.LibroDao;
import com.dam.ad.db.Db;
import com.dam.ad.model.Libro;

import java.sql.Connection;
import java.sql.SQLException;

/** Casos de uso transaccionales de la biblioteca. */
public class TxLibroService {

    private final LibroDao libroDao;

    public TxLibroService(LibroDao libroDao) {
        this.libroDao = libroDao;
    }

    /** Actualiza la disponibilidad y fuerza un error para demostrar rollback. */
    public void marcarNoDisponiblePeroFallar(int idLibro) {
        try (Connection con = Db.getConnection()) {
            con.setAutoCommit(false);

            try {
                marcarNoDisponible(con, idLibro);
                throw new RuntimeException("Fallo forzado para demostrar rollback");
            } catch (SQLException | RuntimeException ex) {
                rollback(con, ex);
                try {
                    con.setAutoCommit(true);
                } catch (SQLException restoreError) {
                    ex.addSuppressed(restoreError);
                }
                throw new RuntimeException("La operación falló; se ejecutó rollback.", ex);
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo completar la transacción de rollback.", e);
        }
    }

    /** Actualiza la disponibilidad y confirma la transacción con commit. */
    public void marcarNoDisponible(int idLibro) {
        try (Connection con = Db.getConnection()) {
            con.setAutoCommit(false);

            try {
                marcarNoDisponible(con, idLibro);
                con.commit();
            } catch (SQLException | RuntimeException ex) {
                rollback(con, ex);
                throw new RuntimeException("No se pudo actualizar el libro; se ejecutó rollback.", ex);
            }

            con.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo completar la transacción de commit.", e);
        }
    }

    private void marcarNoDisponible(Connection con, int idLibro) throws SQLException {
        Libro libro = libroDao.findByIdOrNull(con, idLibro);
        if (libro == null) {
            throw new IllegalArgumentException("No existe el libro con ID " + idLibro);
        }

        libro.setDisponible(false);
        if (!libroDao.update(con, libro)) {
            throw new SQLException("No se actualizó el libro con ID " + idLibro);
        }
    }

    private void rollback(Connection con, Exception original) {
        try {
            con.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }
}
