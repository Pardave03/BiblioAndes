package pe.upeu.biblioandes.data.repository

import kotlinx.coroutines.delay
import pe.upeu.biblioandes.data.local.DatosSimulados
import pe.upeu.biblioandes.domain.model.EstadoPrestamo
import pe.upeu.biblioandes.domain.model.Estudiante
import pe.upeu.biblioandes.domain.model.Libro
import pe.upeu.biblioandes.domain.model.Prestamo
import pe.upeu.biblioandes.domain.repository.BibliotecaRepository

/**
 * Implementación falsa del repositorio que opera en memoria.
 *
 * Simula latencia de red mediante [delay] de 800 ms en las operaciones
 * de lectura pesadas (catálogo y préstamos), lo que permite a los ViewModels
 * mostrar estados de **Carga → Contenido / Vacío / Error** de forma realista.
 *
 * El estado mutable (lista de préstamos y ejemplares disponibles) se inicializa
 * a partir de [DatosSimulados] y se modifica en memoria cuando el estudiante
 * solicita un nuevo préstamo.
 */
class BibliotecaRepositoryFake : BibliotecaRepository {

    // Estado mutable en memoria
    private val libros: MutableList<Libro> =
        DatosSimulados.libros.toMutableList()

    private val prestamos: MutableList<Prestamo> =
        DatosSimulados.prestamos.toMutableList()

    private val estudiante: Estudiante =
        DatosSimulados.estudiante

    private var nextPrestamoId: Int =
        DatosSimulados.prestamos.size + 1

    // ─── BibliotecaRepository ─────────────────────────────────────────────────

    override suspend fun obtenerCatalogo(): List<Libro> {
        delay(800)                          // Simula latencia de red
        return libros.toList()
    }

    override suspend fun obtenerPrestamos(): List<Prestamo> {
        delay(800)
        return prestamos.toList()
    }

    override suspend fun obtenerEstudiante(): Estudiante {
        delay(200)
        return estudiante
    }

    /**
     * Registra un nuevo préstamo siguiendo RN-03 (duración de 7 días).
     *
     * Reduce en 1 el contador de `ejemplaresDisponibles` del libro.
     * Se asume que [SolicitarPrestamoUseCase] ya verificó todas las RN
     * antes de llegar aquí.
     */
    override suspend fun solicitarPrestamo(libroId: Int): Result<Prestamo> {
        val indice = libros.indexOfFirst { it.id == libroId }
        if (indice == -1) {
            return Result.failure(Exception("Libro con id=$libroId no encontrado."))
        }

        val libro = libros[indice]

        // RN-03: El préstamo dura 7 días — fechas hardcodeadas en demo
        val fechaPrestamo = "2026-09-23"
        val fechaLimite   = "2026-09-30"

        val nuevoPrestamo = Prestamo(
            id = nextPrestamoId++,
            libro = libro,
            fechaPrestamo = fechaPrestamo,
            fechaLimite = fechaLimite,
            estado = EstadoPrestamo.Activo(diasRestantes = 7)
        )

        // Actualizar ejemplares en memoria
        libros[indice] = libro.copy(ejemplaresDisponibles = libro.ejemplaresDisponibles - 1)

        // Registrar el préstamo
        prestamos.add(nuevoPrestamo)

        delay(300)
        return Result.success(nuevoPrestamo)
    }
}
