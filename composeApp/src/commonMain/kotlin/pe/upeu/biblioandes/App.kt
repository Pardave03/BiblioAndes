package pe.upeu.biblioandes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.koin.compose.KoinApplication
import pe.upeu.biblioandes.di.appModule
import pe.upeu.biblioandes.presentation.navigation.AppNavHost
import pe.upeu.biblioandes.presentation.navigation.Destinos
import pe.upeu.biblioandes.presentation.theme.BiblioAndesTheme

private data class ItemNavegacion(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector
)

private val itemsNavegacion = listOf(
    ItemNavegacion(Destinos.Inicio.ruta, "Inicio", Icons.Filled.Home),
    ItemNavegacion(Destinos.Catalogo.ruta, "Catálogo", Icons.Filled.MenuBook),
    ItemNavegacion(Destinos.Prestamos.ruta, "Préstamos", Icons.Filled.Bookmark),
    ItemNavegacion(Destinos.Perfil.ruta, "Perfil", Icons.Filled.Person)
)

/**
 * Raíz de la interfaz de BiblioAndes en Compose Multiplatform.
 *
 * Configura:
 * - KoinApplication con [appModule].
 * - Tema Material 3 ([BiblioAndesTheme]) con soporte de modo claro/oscuro dinámico.
 * - Scaffold con barra de navegación inferior ([NavigationBar]) y navegación ([AppNavHost]).
 */
@Composable
fun App() {
    var modoOscuro by rememberSaveable { mutableStateOf(false) }

    KoinApplication(application = {
        modules(appModule)
    }) {
        BiblioAndesTheme(darkTheme = modoOscuro) {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val mostrarBottomBar = currentRoute?.startsWith("detalle") != true

            Scaffold(
                bottomBar = {
                    AnimatedVisibility(
                        visible = mostrarBottomBar,
                        enter = slideInVertically(initialOffsetY = { it }),
                        exit = slideOutVertically(targetOffsetY = { it })
                    ) {
                        NavigationBar {
                            itemsNavegacion.forEach { item ->
                                val seleccionado = currentRoute == item.ruta
                                NavigationBarItem(
                                    selected = seleccionado,
                                    onClick = {
                                        if (currentRoute != item.ruta) {
                                            navController.navigate(item.ruta) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = item.icono,
                                            contentDescription = item.titulo
                                        )
                                    },
                                    label = { Text(item.titulo) }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                AppNavHost(
                    navController = navController,
                    modoOscuro = modoOscuro,
                    onToggleModo = { modoOscuro = !modoOscuro },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}
