package pe.upeu.biblioandes.presentation.navigation

/**
 * Define todas las rutas de navegación de la aplicación.
 *
 * Uso:
 * - Para rutas simples → `Destinos.Inicio.ruta`
 * - Para rutas con parámetros → `Destinos.DetalleLibro.crearRuta(libroId)`
 */
sealed class Destinos(val ruta: String) {

    /** Pantalla de bienvenida con tarjeta destacada (RF-01). */
    data object Inicio : Destinos("inicio")

    /** Catálogo de libros filtrable (RF-02, RF-03). */
    data object Catalogo : Destinos("catalogo")

    /** Detalle de un libro con solicitud de préstamo (RF-04). */
    data object DetalleLibro : Destinos("detalle/{libroId}") {
        const val ARG_LIBRO_ID = "libroId"
        fun crearRuta(libroId: Int) = "detalle/$libroId"
    }

    /** Lista de préstamos del estudiante (RF-05). */
    data object Prestamos : Destinos("prestamos")

    /** Perfil del estudiante con modo oscuro/claro (RF-06). */
    data object Perfil : Destinos("perfil")
}
