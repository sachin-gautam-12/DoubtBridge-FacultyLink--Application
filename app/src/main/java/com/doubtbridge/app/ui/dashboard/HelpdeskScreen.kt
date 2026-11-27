package com.doubtbridge.app.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary

private data class HelpdeskContact(
    val title: String,
    val block: String,
    val phone: String,
    val email: String,
    val timings: String,
    val accent: Color
)

private val helpdeskContacts = listOf(
    HelpdeskContact(
        title = "Examination Cell",
        block = "Block 1 - Ground Floor",
        phone = "+91 1824 517 100",
        email = "examcell@lpu.co.in",
        timings = "09:00 AM - 05:00 PM",
        accent = OrangePrimary
    ),
    HelpdeskContact(
        title = "Fee & Accounts",
        block = "Block 2 - Room 104",
        phone = "+91 1824 517 120",
        email = "accounts@lpu.co.in",
        timings = "10:00 AM - 04:00 PM",
        accent = Color(0xFF3B82F6)
    ),
    HelpdeskContact(
        title = "Hostel Office",
        block = "Boys Hostel 7 - Office",
        phone = "+91 1824 517 145",
        email = "hostel@lpu.co.in",
        timings = "08:00 AM - 08:00 PM",
        accent = Color(0xFF2ECC71)
    ),
    HelpdeskContact(
        title = "IT Helpdesk (UMS / WiFi)",
        block = "Block 34 - Room 012",
        phone = "+91 1824 517 160",
        email = "ithelp@lpu.co.in",
        timings = "09:30 AM - 06:00 PM",
        accent = Color(0xFFF5B301)
    )
)

/**
 * Contact / Helpdesk: the blocks students usually need.
 */
@Composable
fun HelpdeskScreen(
    user: UserEntity?,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Campus helpdesk",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (user?.rollNumber.isNullOrBlank()) {
                        "Mention your registration number in the first message - it speeds up every request."
                    } else {
                        "Your registration number: ${user?.rollNumber}. Keep it handy when contacting any desk."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(items = helpdeskContacts, key = { it.title }) { contact ->
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = contact.accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = contact.accent,
                            modifier = Modifier.padding(10.dp).size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = contact.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = contact.block,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                ContactLine(icon = Icons.Filled.Call, text = contact.phone)
                ContactLine(icon = Icons.Filled.Email, text = contact.email)
                ContactLine(icon = Icons.Filled.LocationOn, text = contact.timings)
            }
        }
    }
}

@Composable
private fun ContactLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 860)
@Composable
private fun HelpdeskPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        HelpdeskScreen(
            user = UserEntity(
                id = "user-aarav",
                name = "Aarav Singh",
                role = UserRole.STUDENT,
                department = "Computer Science & Engineering",
                email = "aarav.singh@lpu.co.in",
                year = "3rd Year",
                section = "CSE-3A",
                rollNumber = "DB48213"
            )
        )
    }
}