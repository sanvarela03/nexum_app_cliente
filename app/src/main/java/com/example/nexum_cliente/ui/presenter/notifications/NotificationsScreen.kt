package com.example.nexum_cliente.ui.presenter.notifications

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults.outlinedCardColors
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.nexum_cliente.data.notification.local.NotificationEntity
import com.example.nexum_cliente.ui.theme.Nexum_clienteTheme
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class NotificationSortOrder(val label: String) {
    NEWEST("Más recientes"),
    OLDEST("Más antiguas")
}

fun getNotificationCategory(type: String?): String {
    return when (type) {
        "NEW_JOB_APPLICATION" -> "Postulaciones"
        "MEETING_SCHEDULED", "MEETING_VERIFIED" -> "Citas"
        "INVOICE_ISSUED" -> "Facturas"
        "WORK_COMPLETED" -> "Trabajos"
        "CONTRACT_CREATED" -> "Contratos"
        "REVIEW_RECEIVED" -> "Calificaciones"
        null, "" -> "General"
        else -> type.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }
    }
}

fun parseNotificationDateToMillis(dateStr: String?): Long {
    if (dateStr.isNullOrBlank()) return 0L
    val cleanDate = dateStr.trim()
        .replace("p. m.", "PM")
        .replace("a. m.", "AM")
        .replace("p.m.", "PM")
        .replace("a.m.", "AM")

    val formatters = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a", Locale.US),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.US),
        DateTimeFormatter.ISO_OFFSET_DATE_TIME,
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,
        DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)
    )
    for (formatter in formatters) {
        try {
            return LocalDateTime.parse(cleanDate, formatter)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        } catch (_: Exception) {}
        try {
            return OffsetDateTime.parse(cleanDate, formatter)
                .toInstant()
                .toEpochMilli()
        } catch (_: Exception) {}
        try {
            return LocalDate.parse(cleanDate, formatter)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        } catch (_: Exception) {}
    }
    return 0L
}

@Composable
fun NotificationsScreen(
    notificationViewModel: NotificationViewModel = hiltViewModel(),
    onNavigateToApplications: (String) -> Unit = {}
) {
    val notifications =
        notificationViewModel.notifications.collectAsState(initial = emptyList()).value

    NotificationsScreenContent(
        notifications = notifications,
        onDelete = { notificationId ->
            notificationViewModel.onEvent(
                NotificationsEvent.DeleteBtnClick(
                    notificationId ?: -1
                )
            )
        },
        onClick = onNavigateToApplications
    )
}

@Composable
private fun NotificationsScreenContent(
    notifications: List<NotificationEntity>,
    onDelete: (Int) -> Unit = {},
    onClick: (String) -> Unit = {}
) {
    var selectedCategory by rememberSaveable { mutableStateOf("Todas") }
    var sortOrder by rememberSaveable { mutableStateOf(NotificationSortOrder.NEWEST) }

    // Calcular categorías disponibles dinámicamente según las notificaciones existentes
    val categoriesWithCounts = remember(notifications) {
        val counts = notifications
            .map { getNotificationCategory(it.type) }
            .groupingBy { it }
            .eachCount()

        val priorityOrder = listOf(
            "Postulaciones",
            "Citas",
            "Facturas",
            "Trabajos",
            "Contratos",
            "Calificaciones",
            "General"
        )
        val sortedKeys = counts.keys.sortedWith(
            compareBy(
                { priorityOrder.indexOf(it).takeIf { idx -> idx >= 0 } ?: 99 },
                { it }
            )
        )
        listOf("Todas" to notifications.size) + sortedKeys.map { it to (counts[it] ?: 0) }
    }

    // Si la categoría seleccionada ya no tiene elementos, volver a "Todas"
    LaunchedEffect(categoriesWithCounts) {
        if (selectedCategory != "Todas" && categoriesWithCounts.none { it.first == selectedCategory }) {
            selectedCategory = "Todas"
        }
    }

    // Filtrar y ordenar
    val sortedAndFilteredNotifications = remember(notifications, selectedCategory, sortOrder) {
        val filtered = if (selectedCategory == "Todas") {
            notifications
        } else {
            notifications.filter { getNotificationCategory(it.type) == selectedCategory }
        }

        when (sortOrder) {
            NotificationSortOrder.NEWEST -> {
                filtered.sortedWith(
                    compareByDescending<NotificationEntity> { parseNotificationDateToMillis(it.createdAt) }
                        .thenByDescending { it.id ?: 0 }
                )
            }
            NotificationSortOrder.OLDEST -> {
                filtered.sortedWith(
                    compareBy<NotificationEntity> { parseNotificationDateToMillis(it.createdAt) }
                        .thenBy { it.id ?: 0 }
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        // Barra Superior: Título/Contador + Control de Ordenamiento
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Notificaciones",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (notifications.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "${sortedAndFilteredNotifications.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Menú de Ordenamiento
            var sortMenuExpanded by remember { mutableStateOf(false) }
            Box {
                Surface(
                    onClick = { sortMenuExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.height(34.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Ordenar",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = sortOrder.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDownward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (sortOrder == NotificationSortOrder.NEWEST) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Más recientes",
                                    fontSize = 13.sp,
                                    fontWeight = if (sortOrder == NotificationSortOrder.NEWEST) FontWeight.Bold else FontWeight.Normal,
                                    color = if (sortOrder == NotificationSortOrder.NEWEST) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        },
                        onClick = {
                            sortOrder = NotificationSortOrder.NEWEST
                            sortMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ArrowUpward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (sortOrder == NotificationSortOrder.OLDEST) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Más antiguas",
                                    fontSize = 13.sp,
                                    fontWeight = if (sortOrder == NotificationSortOrder.OLDEST) FontWeight.Bold else FontWeight.Normal,
                                    color = if (sortOrder == NotificationSortOrder.OLDEST) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        },
                        onClick = {
                            sortOrder = NotificationSortOrder.OLDEST
                            sortMenuExpanded = false
                        }
                    )
                }
            }
        }

        // Filtros por Categoría (Chips)
        if (notifications.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categoriesWithCounts.forEach { (category, count) ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = "$category ($count)",
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Contenido / Lista de Notificaciones
        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.NotificationsNone,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No tienes notificaciones",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Te avisaremos cuando recibas nuevas postulaciones, facturas o avances en tus servicios.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else if (sortedAndFilteredNotifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No hay notificaciones de '$selectedCategory'",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { selectedCategory = "Todas" },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Ver todas")
                    }
                }
            }
        } else {
            LazyColumn {
                items(
                    items = sortedAndFilteredNotifications,
                    key = { it.id ?: it.hashCode() }
                ) { notification: NotificationEntity ->
                    NotificationItem(
                        notification = notification,
                        onDelete = onDelete,
                        onClick = onClick
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun NotificationItem(
    notification: NotificationEntity,
    onDelete: (Int) -> Unit,
    onClick: (String) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    if (notification.type == "NEW_JOB_APPLICATION") {
        val fallbackUrl = remember(notification.workerName) {
            val name = (notification.workerName ?: "W").trim().replace("\\s+".toRegex(), "+")
            "https://ui-avatars.com/api/?name=$name&background=random&format=png"
        }
        val validImgUrl = notification.workerImageUrl?.takeIf {
            it.isNotBlank() && it != "NaN" && it != "null" && it.startsWith("http") && !it.contains("localhost") && !it.contains("127.0.0.1")
        }

        OutlinedCard(
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    notification.jobOfferId?.let { onClick(it) }
                },
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    GlideImage(
                        model = validImgUrl ?: fallbackUrl,
                        contentDescription = "Avatar de ${notification.workerName}",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notification.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        notification.workerName?.takeIf { it.isNotBlank() }?.let {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Postulante: $it",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        notification.locationName?.takeIf { it.isNotBlank() }?.let {
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = it,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { onDelete(notification.id ?: -1) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Eliminar notificación",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = notification.body,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )

                if (notification.totalCost != null && notification.totalCost > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Presupuesto propuesto:",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$${String.format("%,.0f", notification.totalCost)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFF4ADE80) else Color(0xFF009963)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Light,
                        text = notification.createdAt,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    } else {
        // Notificación Estándar / Otro tipo de notificación
        OutlinedCard(
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Icono temático adaptativo según el tipo de notificación
                    val (icon, iconTint, iconBg) = when (notification.type) {
                        "MEETING_VERIFIED" -> Triple(
                            Icons.Filled.CheckCircle,
                            if (isDark) Color(0xFF4ADE80) else Color(0xFF16A34A),
                            if (isDark) Color(0xFF143520) else Color(0xFFDCFCE7)
                        )
                        "MEETING_SCHEDULED" -> Triple(
                            Icons.Filled.CalendarMonth,
                            if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
                            if (isDark) Color(0xFF3B290B) else Color(0xFFFEF3C7)
                        )
                        "INVOICE_ISSUED" -> Triple(
                            Icons.Filled.Receipt,
                            if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED),
                            if (isDark) Color(0xFF2D1E4F) else Color(0xFFEDE9FE)
                        )
                        "WORK_COMPLETED" -> Triple(
                            Icons.Filled.TaskAlt,
                            if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                            if (isDark) Color(0xFF0F2D40) else Color(0xFFE0F2FE)
                        )
                        "REVIEW_RECEIVED" -> Triple(
                            Icons.Filled.Star,
                            if (isDark) Color(0xFFFACC15) else Color(0xFFCA8A04),
                            if (isDark) Color(0xFF3A300B) else Color(0xFFFEF9C3)
                        )
                        "CONTRACT_CREATED" -> Triple(
                            Icons.AutoMirrored.Filled.Assignment,
                            if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                            if (isDark) Color(0xFF0F2D40) else Color(0xFFE0F2FE)
                        )
                        else -> Triple(
                            Icons.Filled.Notifications,
                            MaterialTheme.colorScheme.onPrimaryContainer,
                            MaterialTheme.colorScheme.primaryContainer
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = iconBg,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = iconTint
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notification.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = notification.body,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }

                    IconButton(
                        onClick = { onDelete(notification.id ?: -1) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Eliminar notificación",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Light,
                        text = notification.createdAt,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
@Preview(name = "Notifications - Light", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Notifications - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
fun NotificationsScreenContentPreview() {
    Nexum_clienteTheme {
        NotificationsScreenContent(
            notifications = listOf(
                NotificationEntity(
                    id = 1,
                    title = "Nueva postulación",
                    body = "Carlos Mendoza se ha postulado a tu oferta",
                    createdAt = "2026-10-05 05:30:00 PM",
                    type = "NEW_JOB_APPLICATION",
                    jobOfferId = "10",
                    jobOfferTitle = "Reparación de tubería",
                    workerName = "Carlos Mendoza",
                    totalCost = 65000.0,
                    locationName = "A 2.5 km"
                ),
                NotificationEntity(
                    id = 2,
                    title = "Encuentro presencial verificado",
                    body = "Usuario ha verificado su presencia mediante tu código. ¡Las labores han iniciado formalmente!",
                    createdAt = "2026-10-05 05:28:39 PM",
                    type = "MEETING_VERIFIED"
                ),
                NotificationEntity(
                    id = 3,
                    title = "Factura final emitida",
                    body = "Usuario ha emitido la factura de tu servicio por $76989.0 COP. Realiza el pago para iniciar labores.",
                    createdAt = "2026-10-05 05:28:59 PM",
                    type = "INVOICE_ISSUED"
                )
            )
        )
    }
}
