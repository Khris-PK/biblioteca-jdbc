
package com.dam.ad.app;

import com.dam.ad.dao.LibroDao;
import com.dam.ad.model.Libro;

public class PruebaClaveForanea {

    public static void main(String[] args) {

        LibroDao libroDao = new LibroDao();

        Libro libro = new Libro(
                "Libro de prueba",
                "9999999999999",
                2026,
                true,
                999999
        );

        try {
            libroDao.insert(libro);
            System.out.println("ERROR: Se ha permitido insertar un autor inexistente.");
        } catch (RuntimeException e) {
            System.out.println("PRUEBA CORRECTA: PostgreSQL ha rechazado el libro.");
            System.out.println("Motivo: " + e.getCause().getMessage());
        }
    }
}
