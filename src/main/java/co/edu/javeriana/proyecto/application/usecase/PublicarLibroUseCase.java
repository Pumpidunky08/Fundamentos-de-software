package co.edu.javeriana.proyecto.application.usecase;

import co.edu.javeriana.proyecto.application.port.out.LibroGateway;
import co.edu.javeriana.proyecto.domain.Libro;

public class PublicarLibroUseCase {
    private final LibroGateway libroGateway;

    public PublicarLibroUseCase(LibroGateway libroGateway) {
        this.libroGateway = libroGateway;
    }

    public Libro ejecutar(String titulo, String autor, String categoria, double precio, String rutaPdf) {
        Libro libro = new Libro(
            null, // id
            titulo,
            autor,
            "", // isbn
            categoria,
            "", // etiquetas
            0, // clics
            precio,
            "/images/default_cover.png", // portada por defecto o podríamos pedirla
            0, // stock
            0.0, // calificacion
            "PENDING_APPROVAL" // estado
        );
        libroGateway.guardarLibro(libro);
        return libro;
    }
}
