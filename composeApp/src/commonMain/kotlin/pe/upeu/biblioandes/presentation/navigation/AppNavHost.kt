package pe.upeu.biblioandes.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import org.koin.compose.viewmodel.koinViewModel
import pe.upeu.biblioandes.presentation.catalogo.CatalogoScreen
import pe.upeu.biblioandes.presentation.catalogo.CatalogoViewModel
import pe.upeu.biblioandes.presentation.detalle.DetalleLibroScreen
import pe.upeu.biblioandes.presentation.detalle.DetalleLibroViewModel
import pe.upeu.biblioandes.presentation.inicio.InicioScreen
import pe.upeu.biblioandes.presentation.inicio.InicioViewModel
import pe.upeu.biblioandes.presentation.perfil.PerfilScreen
import pe.upeu.biblioandes.presentation.prestamos.PrestamosScreen
import pe.upeu.biblioandes.presentation.prestamos.PrestamosViewModel

/**
 * Host de navegación principal de BiblioAndes.
 *
 * Configura los destinos y la inyección de ViewModels vía Koin.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    modoOscuro: Boolean,
    onToggleModo: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Destinos.Inicio.ruta,
        modifier = modifier
    ) {
        // RF-01: Inicio
        composable(Destinos.Inicio.ruta) {
            val vm: InicioViewModel = koinViewModel()
            InicioScreen(
                vm = vm,
                onNavegarDetalle = { libroId ->
                    navController.navigate(Destinos.DetalleLibro.crearRuta(libroId))
                },
                onNavegarCatalogo = {
                    navController.navigate(Destinos.Catalogo.ruta) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // RF-02, RF-03: Catálogo
        composable(Destinos.Catalogo.ruta) {
            val vm: CatalogoViewModel = koinViewModel()
            CatalogoScreen(
                vm = vm,
                onLibroClick = { libroId ->
                    navController.navigate(Destinos.DetalleLibro.crearRuta(libroId))
                }
            )
        }

        // RF-04: Detalle del libro
        composable(
            route = Destinos.DetalleLibro.ruta,
            arguments = listOf(
                navArgument(Destinos.DetalleLibro.ARG_LIBRO_ID) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val libroId = backStackEntry.arguments?.getInt(Destinos.DetalleLibro.ARG_LIBRO_ID) ?: 0
            val vm: DetalleLibroViewModel = koinViewModel()
            DetalleLibroScreen(
                libroId = libroId,
                vm = vm,
                onAtras = { navController.popBackStack() }
            )
        }

        // RF-05: Mis Préstamos
        composable(Destinos.Prestamos.ruta) {
            val vm: PrestamosViewModel = koinViewModel()
            PrestamosScreen(vm = vm)
        }

        // RF-06: Perfil y configuración de tema
        composable(Destinos.Perfil.ruta) {
            PerfilScreen(
                modoOscuro = modoOscuro,
                onToggleModo = onToggleModo
            )
        }
    }
}
