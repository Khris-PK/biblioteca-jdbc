
package com.dam.ad.app;

import com.dam.ad.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class PrepararBaseDatos {

    public static void main(String[] args) {

        try (Connection conexion = Db.getConnection()) {

            // Crear la tabla autor
            String crearAutor = """
                    CREATE TABLE IF NOT EXISTS autor (
                        id SERIAL PRIMARY KEY,
                        nombre VARCHAR(100) NOT NULL UNIQUE
                    )
                    """;

            try (Statement statement = conexion.createStatement()) {
                statement.executeUpdate(crearAutor);
            }

            System.out.println("Tabla autor preparada correctamente.");

            // Añadir la columna autor_id a libro
            String agregarColumna = """
                    ALTER TABLE libro
                    ADD COLUMN IF NOT EXISTS autor_id INTEGER
                    """;

            try (Statement statement = conexion.createStatement()) {
                statement.executeUpdate(agregarColumna);
            }

            // Crear la clave foránea
            String claveForanea = """
                    DO $$
                    BEGIN
                        IF NOT EXISTS (
                            SELECT 1
                            FROM information_schema.table_constraints
                            WHERE constraint_name = 'fk_libro_autor'
                              AND table_name = 'libro'
                        ) THEN
                            ALTER TABLE libro
                            ADD CONSTRAINT fk_libro_autor
                            FOREIGN KEY (autor_id) REFERENCES autor(id);
                        END IF;
                    END
                    $$
                    """;

            try (Statement statement = conexion.createStatement()) {
                statement.execute(claveForanea);
            }

            System.out.println("Columna autor_id y clave foranea preparadas correctamente.");

            // Insertar los autores iniciales
            insertarAutor(conexion, "J. R. R. Tolkien");
            insertarAutor(conexion, "J. K. Rowling");
            insertarAutor(conexion, "Ken Follett");

            System.out.println("Autores iniciales comprobados correctamente.");

            // Asignar los autores a sus libros mediante el ISBN
            actualizarAutor(conexion, "J. R. R. Tolkien", "9780201633610",
                    "El Hobbit");

            actualizarAutor(conexion, "J. K. Rowling", "9780132350884",
                    "Harry Potter y la Piedra Filosofal");

            actualizarAutor(conexion, "Ken Follett", "9780134685991",
                    "Los Pilares de la Tierra");

            System.out.println("--------------------------------");
            System.out.println("Preparacion de la base de datos terminada.");

        } catch (SQLException e) {
            System.err.println("Error al preparar la base de datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Insertar autores sin duplicarlos
    private static void insertarAutor(Connection conexion, String nombre)
            throws SQLException {

        String sql = """
                INSERT INTO autor (nombre)
                VALUES (?)
                ON CONFLICT (nombre) DO NOTHING
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
        }
    }

    // Asignar un autor a un libro utilizando su ISBN
    private static void actualizarAutor(Connection conexion,
                                        String nombreAutor,
                                        String isbn,
                                        String titulo) throws SQLException {

        String sql = """
                UPDATE libro
                SET autor_id = (
                    SELECT id FROM autor WHERE nombre = ?
                )
                WHERE isbn = ?
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombreAutor);
            ps.setString(2, isbn);

            int filas = ps.executeUpdate();

            System.out.println(titulo + ": " + filas + " fila(s) actualizada(s).");

            if (filas == 0) {
                System.out.println("AVISO: No se encontro el libro con ese ISBN.");
            }
        }
    }
}
