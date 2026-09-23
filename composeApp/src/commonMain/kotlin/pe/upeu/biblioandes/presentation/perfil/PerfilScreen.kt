package pe.upeu.biblioandes.presentation.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import pe.upeu.biblioandes.domain.model.Estudiante
import pe.upeu.biblioandes.domain.repository.BibliotecaRepository

/**
 * Pantalla de Perfil del estudiante (RF-06).
 *
 * - Avatar con iniciales del estudiante.
 * - Información del perfil cargada desde el repositorio vía [koinInject].
 * - Conmutador Modo Oscuro / Claro para cambiar el tema de la app.
 * - Sección "Acerca de" con info de la aplicación.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    modoOscuro: Boolean,
    onToggleModo: () -> Unit
) {
    val repository: BibliotecaRepository = koinInject()
    var estudiante by remember { mutableStateOf<Estudiante?>(null) }

    LaunchedEffect(Unit) {
        estudiante = repository.obtenerEstudiante()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Tarjeta de perfil ──────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (estudiante == null) {
                        CircularProgressIndicator(modifier = Modifier.size(56.dp))
                    } else {
                        val est = estudiante!!
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            val iniciales = est.nombre
                                .split(" ")
                                .take(2)
                                .mapNotNull { it.firstOrNull() }
                                .joinToString("")
                            Text(
                                iniciales,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            est.nombre,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            est.codigo,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            est.carrera,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Email, null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                est.correo,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // ── Configuración ──────────────────────────────────────────────
            Text(
                "⚙️  Configuración",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    // Conmutador modo oscuro / claro (RF-06)
                    ListItem(
                        headlineContent = {
                            Text(if (modoOscuro) "Modo Oscuro" else "Modo Claro",
                                fontWeight = FontWeight.Medium)
                        },
                        supportingContent = {
                            Text(if (modoOscuro) "Activado" else "Desactivado",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        leadingContent = {
                            Icon(
                                if (modoOscuro) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingContent = {
                            Switch(
                                checked = modoOscuro,
                                onCheckedChange = { onToggleModo() }
                            )
                        }
                    )
                }
            }

            // ── Reglas de negocio (informativo) ───────────────────────────
            Text(
                "📋  Reglas de préstamo",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReglaItem("RN-01", "Máximo 3 préstamos activos simultáneos.")
                    HorizontalDivider()
                    ReglaItem("RN-02", "No se puede solicitar un libro sin ejemplares.")
                    HorizontalDivider()
                    ReglaItem("RN-03", "Todo préstamo dura 7 días naturales.")
                    HorizontalDivider()
                    ReglaItem("RN-04", "Un préstamo vencido bloquea nuevas solicitudes.")
                }
            }

            // ── Acerca de ──────────────────────────────────────────────────
            Text(
                "ℹ️  Acerca de",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text("BiblioAndes") },
                        supportingContent = { Text("Versión 1.0.0") },
                        leadingContent = {
                            Icon(Icons.Filled.MenuBook, null,
                                tint = MaterialTheme.colorScheme.primary)
                        }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Universidad Peruana Unión") },
                        supportingContent = { Text("Examen Parcial U1 — Versión B") },
                        leadingContent = {
                            Icon(Icons.Filled.School, null,
                                tint = MaterialTheme.colorScheme.secondary)
                        }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Tecnologías") },
                        supportingContent = { Text("Kotlin Multiplatform · Compose · Koin · Material 3") },
                        leadingContent = {
                            Icon(Icons.Filled.Code, null,
                                tint = MaterialTheme.colorScheme.tertiary)
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ReglaItem(codigo: String, descripcion: String) {
    Row(verticalAlignment = Alignment.Top) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                codigo,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(descripcion,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface)
    }
}
