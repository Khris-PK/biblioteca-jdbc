package com.dam.ad.app;

import com.dam.ad.dao.LibroDao;
import com.dam.ad.service.TxLibroService;

public class TxDemo {

    public static void main(String[] args) {
        int idLibro = args.length > 1 ? Integer.parseInt(args[1]) : 1;
        boolean probarCommit = args.length > 0 && "commit".equalsIgnoreCase(args[0]);

        LibroDao jdbcRepo = new LibroDao();
        TxLibroService service = new TxLibroService(jdbcRepo);

        if (probarCommit) {
            System.out.println("=== DEMO TRANSACCION (commit) ===");
            try {
                service.marcarNoDisponible(idLibro);
                System.out.println("Commit ejecutado correctamente para el libro " + idLibro + ".");
            } catch (RuntimeException e) {
                System.out.println("La transacción no se completó: " + e.getMessage());
                e.printStackTrace();
            }
            return;
        }

        System.out.println("=== DEMO TRANSACCION (rollback) ===");
        try {
            service.marcarNoDisponiblePeroFallar(idLibro);
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
            if (e.getCause() != null) {
                System.out.println("Error esperado: " + e.getCause().getMessage());
            }
            System.out.println("Se esperaba el fallo forzado; el rollback se ha ejecutado.");
            System.out.println("Comprueba en pgAdmin que el libro " + idLibro
                    + " conserva su disponibilidad original.");
        }
    }
}
