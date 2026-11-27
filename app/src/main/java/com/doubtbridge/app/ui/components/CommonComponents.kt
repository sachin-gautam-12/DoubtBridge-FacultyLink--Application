package com.doubtbridge.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.doubtbridge.app.data.local.entity.DoubtStatus
import com.doubtbridge.app.data.local.entity.QueryPriority
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.PriorityHighColor
import com.doubtbridge.app.ui.theme.PriorityLowColor
import com.doubtbridge.app.ui.theme.PriorityMediumColor
import com.doubtbridge.app.ui.theme.StatusInfo
import com.doubtbridge.app.ui.theme.StatusSuccess
import com.doubtbridge.app.ui.theme.StatusWarning
import kotlin.math.abs

/* ------------------------------------------------------------------ */
/*  Small reusable building blocks shared by every screen             */
/* ------------------------------------------------------------------ */

/** "Prof. Manish Kumar" -> "PM" */
fun String.toInitials(): String = trim()
    .split(" ")
    .filter { it.isNotBlank() }
    .take(2)
    .joinToString("") { it.first().uppercase() }
    .ifBlank { "U" }

fun QueryPriority.badgeColor(): Color = when (this) {
    QueryPriority.HIGH -> PriorityHighColor
    QueryPriority.MEDIUM -> PriorityMediumColor
    QueryPriority.LOW -> PriorityLowColor
}

fun DoubtStatus.pillColor(): Color = when (this) {
    DoubtStatus.OPEN -> StatusWarning
    DoubtStatus.IN_PROGRESS -> StatusInfo
    DoubtStatus.RESOLVED -> StatusSuccess
    DoubtStatus.CLOSED -> Color(0xFF7A7A88)
}

/** Circular avatar: profile picture when available, otherwise the user's initials. */
@Composable
fun InitialsAvatar(
    name: String,
    modifier: Modifier = Modifier,
    imageUri: String? = null,
    size: Dp = 44.dp
) {
    val safeName = name.ifBlank { "DoubtBridge user" }
    val initials = remember(safeName) { safeName.toInitials() }
    val gradient = remember(safeName) {
        avatarGradients[abs(safeName.hashCode()) % avatarGradients.size]
    }
    var imageFailed by remember(imageUri) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(gradient)),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUri.isNullOrBlank() && !imageFailed) {
            AsyncImage(
                model = imageUri,
                contentDescription = safeName,
                contentScale = ContentScale.Crop,
                onError = { imageFailed = true },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Initials placeholder - always visible when there is no (working) photo.
            Text(
                text = initials,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp
            )
        }
    }
}

/** Stable, name-derived gradients so every user keeps the same avatar colour. */
private val avatarGradients: List<List<Color>> = listOf(
    listOf(Color(0xFFF26E21), Color(0xFFD95A12)),
    listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)),
    listOf(Color(0xFF2ECC71), Color(0xFF059669)),
    listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
    listOf(Color(0xFFF5B301), Color(0xFFD97706))
)

/** High / Medium / Low tag (yellow for medium, as requested). */
@Composable
fun PriorityBadge(priority: QueryPriority, modifier: Modifier = Modifier) {
    val color = priority.badgeColor()
    Surface(
        color = color.copy(alpha = 0.18f),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = priority.displayName,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

/** Pending / In Progress / Resolved tag. */
@Composable
fun StatusPill(status: DoubtStatus, modifier: Modifier = Modifier) {
    val color = status.pillColor()
    Surface(
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = status.displayName,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

/** The standard DoubtBridge container: dark surface, rounded, optional click. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoubtBridgeCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    val shape = MaterialTheme.shapes.medium

    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, colors = colors) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Card(modifier = modifier, shape = shape, colors = colors) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

/** Section title with an optional trailing action ("See all"). */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(text = actionLabel, color = OrangePrimary)
            }
        }
    }
}

/** Label / value pair used across the profile, dashboard and directory screens. */
@Composable
fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "—" },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

/** Friendly placeholder for empty lists. */
@Composable
fun EmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                color = OrangePrimary,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.clickable(onClick = onAction)
            ) {
                Text(
                    text = actionLabel,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Previews                                                          */
/* ------------------------------------------------------------------ */

@Preview(showBackground = true, backgroundColor = 0xFF14151A, widthDp = 320)
@Composable
private fun ComponentsPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsAvatar(name = "Manish Kumar", size = 52.dp)
                Spacer(modifier = Modifier.size(12.dp))
                Column {
                    Text("Prof. Manish Kumar", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Block 32 - Room 210",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PriorityBadge(QueryPriority.HIGH)
                PriorityBadge(QueryPriority.MEDIUM)
                PriorityBadge(QueryPriority.LOW)
                StatusPill(DoubtStatus.OPEN)
            }
            Spacer(modifier = Modifier.height(16.dp))
            DoubtBridgeCard {
                SectionTitle(text = "User details")
                DetailRow(label = "Department", value = "Computer Science & Engineering")
                DetailRow(label = "Year", value = "3rd Year")
            }
        }
    }
}
