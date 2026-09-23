package pe.upeu.biblioandes.presentation.detalle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.upeu.biblioandes.domain.model.Libro

/**
 * Pantalla de Detalle de Libro (RF-03, RF-04).
 *
 * - Cabecera con degradado que muestra título y autor.
 * - Información detallada del libro.
 * - Botón para solicitar préstamo (deshabilitado si sin stock).
 * - Diálogo de confirmación antes de registrar el préstamo.
 * - Snackbar con resultado (éxito o mensaje de regla de negocio RN-01..04).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleLibroScreen(
    libroId: Int,
    vm: DetalleLibroViewModel,
    onAtras: () -> Unit
) {
    // Cargar el libro al entrar a la pantalla
    LaunchedEffect(libroId) {
        vm.cargarLibro(libroId)
    }

    val uiState         by vm.uiState.collectAsStateWithLifecycle()
    val mostrarDialogo  by vm.mostrarDialogo.collectAsStateWithLifecycle()
    val mensajeResult   by vm.mensajeResultado.collectAsStateWithLifecycle()
    val solicitando     by vm.solicitando.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // Mostrar snackbar cuando hay un mensaje de resultado
    LaunchedEffect(mensajeResult) {
        mensajeResult?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val titulo = (uiState as? DetalleLibroUiState.Contenido)?.libro?.titulo ?: "Detalle"
                    Text(titulo, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                },
                navigationIcon = {
                    IconButton(onClick = onAtras) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is DetalleLibroUiState.Cargando -> {
                    CircularProgressIndicator()
                }
                is DetalleLibroUiState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(Icons.Filled.ErrorOutline, null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(state.mensaje, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { vm.cargarLibro(libroId) }) { Text("Reintentar") }
                    }
                }
                is DetalleLibroUiState.Contenido -> {
                    DetalleContenido(
                        libro = state.libro,
                        solicitando = solicitando,
                        onSolicitar = { vm.mostrarConfirmacion() }
                    )

                    // ── Diálogo de confirmación ──────────────────────────
                    if (mostrarDialogo) {
                        ConfirmacionPrestamoDialog(
                            libro = state.libro,
                            onConfirmar = { vm.solicitarPrestamo(state.libro.id) },
                            onCancelar  = { vm.ocultarConfirmacion() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetalleContenido(
    libro: Libro,
    solicitando: Boolean,
    onSolicitar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ── Cabecera con degradado ─────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                ),
            contentAlignment = Alignment.BottomStart
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                ) {
                    Text(
                        libro.categoria,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    libro.titulo,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    libro.autor,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        // ── Información del libro ──────────────────────────────────────────
        Column(modifier = Modifier.padding(20.dp)) {
            InfoFila(Icons.Filled.CalendarToday, "Año de publicación", libro.anio.toString())
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            InfoFila(Icons.Filled.Category, "Categoría", libro.categoria)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            InfoFila(Icons.Filled.LocationOn, "Sede disponible", libro.sede)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            InfoFila(
                icon = if (libro.ejemplaresDisponibles > 0) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                etiqueta = "Ejemplares disponibles",
                valor = if (libro.ejemplaresDisponibles > 0)
                    "${libro.ejemplaresDisponibles} ejemplar(es)"
                else
                    "Sin stock disponible",
                valorColor = if (libro.ejemplaresDisponibles > 0)
                    Color(0xFF2E7D32)
                else
                    MaterialTheme.colorScheme.error
            )

            Spacer(Modifier.height(24.dp))

            // ── Info de regla de negocio ───────────────────────────────────
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Info, null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Todo préstamo tiene una duración de 7 días naturales (RN-03).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Botón de solicitud ─────────────────────────────────────────
            Button(
                onClick = onSolicitar,
                enabled = libro.ejemplaresDisponibles > 0 && !solicitando,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                AnimatedVisibility(solicitando) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                }
                Icon(Icons.Filled.BookmarkAdd, null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (libro.ejemplaresDisponibles > 0) "Solicitar Préstamo"
                    else "Sin ejemplares disponibles",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun InfoFila(
    icon: ImageVector,
    etiqueta: String,
    valor: String,
    valorColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = valorColor)
        }
    }
}

@Composable
private fun ConfirmacionPrestamoDialog(
    libro: Libro,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = { Icon(Icons.Filled.BookmarkAdd, null) },
        title = { Text("Confirmar préstamo") },
        text = {
            Column {
                Text(
                    "¿Deseas solicitar el préstamo de:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "\"${libro.titulo}\"",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    libro.autor,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Duración: 7 días naturales (RN-03)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirmar) { Text("Confirmar") }
        },
        dismissButton = {
            OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
