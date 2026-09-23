package pe.upeu.biblioandes.data.local

import pe.upeu.biblioandes.domain.model.EstadoPrestamo
import pe.upeu.biblioandes.domain.model.Estudiante
import pe.upeu.biblioandes.domain.model.Libro
import pe.upeu.biblioandes.domain.model.Prestamo

/**
 * Fuente de datos en memoria para BiblioAndes.
 *
 * Proporciona los datos semilla requeridos por el enunciado del examen:
 * - 1 estudiante (Diego Huamán Ccama, E-2291)
 * - 12 libros distribuidos en 5 categorías (al menos 2 con 0 ejemplares: ids 3 y 7)
 * - 5 préstamos: 2 Activos, 2 Devueltos, 1 Vencido
 *
 * ⚠️ Esta clase **no** debe modificarse desde fuera del paquete `data`.
 * La mutación del estado (préstamos nuevos, reducción de ejemplares) ocurre
 * únicamente en [pe.upeu.biblioandes.data.repository.BibliotecaRepositoryFake].
 */
object DatosSimulados {

    // ─── Estudiante ────────────────────────────────────────────────────────────

    val estudiante = Estudiante(
        codigo = "E-2291",
        nombre = "Diego Huamán Ccama",
        carrera = "Ingeniería de Sistemas",
        correo = "diego.huaman@upeu.edu.pe"
    )

    // ─── Catálogo (12 libros / 5 categorías) ──────────────────────────────────

    val libros: List<Libro> = listOf(
        // ── Programación (3) ──
        Libro(
            id = 1, titulo = "Clean Code",
            autor = "Robert C. Martin", anio = 2008,
            categoria = "Programación", sede = "Lima",
            ejemplaresDisponibles = 3
        ),
        Libro(
            id = 2, titulo = "The Pragmatic Programmer",
            autor = "David Thomas & Andrew Hunt", anio = 2019,
            categoria = "Programación", sede = "Juliaca",
            ejemplaresDisponibles = 2
        ),
        Libro(
            id = 3, titulo = "Kotlin in Action",
            autor = "Dmitry Jemerov & Svetlana Isakova", anio = 2017,
            categoria = "Programación", sede = "Lima",
            ejemplaresDisponibles = 0          // RN-02: Sin ejemplares
        ),

        // ── Matemática (2) ──
        Libro(
            id = 4, titulo = "Cálculo Diferencial e Integral",
            autor = "James Stewart", anio = 2016,
            categoria = "Matemática", sede = "Ñaña",
            ejemplaresDisponibles = 4
        ),
        Libro(
            id = 5, titulo = "Álgebra Lineal y sus Aplicaciones",
            autor = "Gilbert Strang", anio = 2009,
            categoria = "Matemática", sede = "Lima",
            ejemplaresDisponibles = 1
        ),

        // ── Redes (2) ──
        Libro(
            id = 6, titulo = "Computer Networking: A Top-Down Approach",
            autor = "James Kurose & Keith Ross", anio = 2021,
            categoria = "Redes", sede = "Juliaca",
            ejemplaresDisponibles = 2
        ),
        Libro(
            id = 7, titulo = "Redes de Computadoras",
            autor = "Andrew S. Tanenbaum", anio = 2012,
            categoria = "Redes", sede = "Lima",
            ejemplaresDisponibles = 0          // RN-02: Sin ejemplares
        ),

        // ── Gestión (3) ──
        Libro(
            id = 8, titulo = "Administración",
            autor = "Stephen P. Robbins", anio = 2018,
            categoria = "Gestión", sede = "Ñaña",
            ejemplaresDisponibles = 3
        ),
        Libro(
            id = 9, titulo = "El Gerente Efectivo",
            autor = "Peter F. Drucker", anio = 2005,
            categoria = "Gestión", sede = "Lima",
            ejemplaresDisponibles = 1
        ),
        Libro(
            id = 10, titulo = "Gestión de Proyectos con Scrum",
            autor = "Jeff Sutherland", anio = 2014,
            categoria = "Gestión", sede = "Juliaca",
            ejemplaresDisponibles = 2
        ),

        // ── Literatura (2) ──
        Libro(
            id = 11, titulo = "Cien Años de Soledad",
            autor = "Gabriel García Márquez", anio = 1967,
            categoria = "Literatura", sede = "Lima",
            ejemplaresDisponibles = 5          // Más disponible → libro destacado en InicioScreen
        ),
        Libro(
            id = 12, titulo = "El Señor de los Anillos",
            autor = "J.R.R. Tolkien", anio = 1954,
            categoria = "Literatura", sede = "Ñaña",
            ejemplaresDisponibles = 2
        )
    )

    // ─── Préstamos semilla (5: 2 Activos + 2 Devueltos + 1 Vencido) ───────────
    // Fecha de referencia del sistema: 2026-09-23

    val prestamos: List<Prestamo> = listOf(
        // Activo #1 — 2 días restantes
        Prestamo(
            id = 1,
            libro = libros[0],                                // Clean Code
            fechaPrestamo = "2026-09-16",
            fechaLimite = "2026-09-25",
            estado = EstadoPrestamo.Activo(diasRestantes = 2)
        ),
        // Activo #2 — 5 días restantes
        Prestamo(
            id = 2,
            libro = libros[3],                                // Cálculo Diferencial
            fechaPrestamo = "2026-09-21",
            fechaLimite = "2026-09-28",
            estado = EstadoPrestamo.Activo(diasRestantes = 5)
        ),
        // Devuelto #1
        Prestamo(
            id = 3,
            libro = libros[4],                                // Álgebra Lineal
            fechaPrestamo = "2026-08-15",
            fechaLimite = "2026-08-22",
            estado = EstadoPrestamo.Devuelto(fechaDevolucion = "2026-08-20")
        ),
        // Devuelto #2
        Prestamo(
            id = 4,
            libro = libros[5],                                // Computer Networking
            fechaPrestamo = "2026-09-01",
            fechaLimite = "2026-09-08",
            estado = EstadoPrestamo.Devuelto(fechaDevolucion = "2026-09-06")
        ),
        // Vencido #1 — activa RN-04
        Prestamo(
            id = 5,
            libro = libros[1],                                // The Pragmatic Programmer
            fechaPrestamo = "2026-09-05",
            fechaLimite = "2026-09-12",
            estado = EstadoPrestamo.Vencido(diasDeAtraso = 11)
        )
    )
}
