
package com.dam.ad.app;

import com.dam.ad.dao.AutorDao;
import com.dam.ad.dao.LibroDao;
import com.dam.ad.model.Autor;
import com.dam.ad.model.Libro;

import java.util.List;
import java.util.Scanner;

public class CrudDemo {

    private static final Scanner sc = new Scanner(System.in);

    private static final LibroDao libroDao = new LibroDao();
    private static final AutorDao autorDao = new AutorDao();

    public static void main(String[] args) {

        int opcion;

        do {
            System.out.println("\n========== BIBLIOTECA ==========");
            System.out.println("1. Listar todos los libros");
            System.out.println("2. Añadir un libro");
            System.out.println("3. Cambiar disponibilidad");
            System.out.println("4. Borrar un libro");
            System.out.println("5. Listar libros por autor");
            System.out.println("6. Salir");
            System.out.println("================================");

            opcion = leerEntero("Selecciona una opción: ");

            switch (opcion) {
                case 1 -> listarLibros();
                case 2 -> anadirLibro();
                case 3 -> cambiarDisponibilidad();
                case 4 -> borrarLibro();
                case 5 -> listarPorAutor();
                case 6 -> System.out.println("Saliendo del programa...");
                default -> System.out.println("Opción no válida.");
            }

        } while (opcion != 6);

        sc.close();
    }

    // Listar todos los libros
    private static void listarLibros() {
        System.out.println("\n=== LISTADO DE LIBROS ===");

        List<Libro> libros = libroDao.findAll();

        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
        } else {
            libros.forEach(System.out::println);
        }
    }

    // Añadir un libro
    private static void anadirLibro() {
        System.out.println("\n=== AÑADIR LIBRO ===");

        System.out.print("Título: ");
        String titulo = sc.nextLine();

        System.out.print("ISBN: ");
        String isbn = sc.nextLine();

        int anio = leerEntero("Año de publicación: ");

        System.out.println("\n=== AUTORES DISPONIBLES ===");

        List<Autor> autores = autorDao.findAll();

        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
            return;
        }

        autores.forEach(System.out::println);

        int autorId = leerEntero("Introduce el ID del autor: ");

        if (autorDao.findById(autorId).isEmpty()) {
            System.out.println("No existe ningún autor con ese ID.");
            return;
        }

        Libro libro = new Libro(titulo, isbn, anio, true, autorId);

        int id = libroDao.insert(libro);

        System.out.println("Libro añadido correctamente con ID: " + id);
    }

    // Cambiar la disponibilidad de un libro
    private static void cambiarDisponibilidad() {
        System.out.println("\n=== CAMBIAR DISPONIBILIDAD ===");

        int id = leerEntero("Introduce el ID del libro: ");

        var resultado = libroDao.findById(id);

        if (resultado.isEmpty()) {
            System.out.println("No se ha encontrado el libro.");
            return;
        }

        Libro libro = resultado.get();

        libro.setDisponible(!libro.isDisponible());

        boolean actualizado = libroDao.update(libro);

        if (actualizado) {
            System.out.println("Disponibilidad actualizada correctamente.");
            System.out.println(libro);
        }
    }

    // Borrar un libro
    private static void borrarLibro() {
        System.out.println("\n=== BORRAR LIBRO ===");

        int id = leerEntero("Introduce el ID del libro: ");

        boolean eliminado = libroDao.deleteById(id);

        if (eliminado) {
            System.out.println("Libro eliminado correctamente.");
        } else {
            System.out.println("No se ha encontrado ningún libro con ese ID.");
        }
    }

    // Listar libros de un autor
    private static void listarPorAutor() {
        System.out.println("\n=== LISTAR LIBROS POR AUTOR ===");

        List<Autor> autores = autorDao.findAll();

        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
            return;
        }

        autores.forEach(System.out::println);

        int autorId = leerEntero("Introduce el ID del autor: ");

        var autor = autorDao.findById(autorId);

        if (autor.isEmpty()) {
            System.out.println("No se ha encontrado el autor.");
            return;
        }

        System.out.println("\nLibros de " + autor.get().getNombre() + ":");

        List<Libro> libros = libroDao.findByAutorId(autorId);

        if (libros.isEmpty()) {
            System.out.println("Este autor todavía no tiene libros registrados.");
        } else {
            libros.forEach(System.out::println);
        }
    }

    // Leer números enteros
    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);

            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número válido.");
            }
        }
    }
}
