package pl.twojanazwa.fittracker.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.twojanazwa.fittracker.R
import pl.twojanazwa.fittracker.data.AuthPreferences
import pl.twojanazwa.fittracker.ui.theme.DarkSurfaceVariant
import pl.twojanazwa.fittracker.ui.theme.PrimaryTeal
import pl.twojanazwa.fittracker.util.userInitials

val LocalOnLogout = compositionLocalOf<() -> Unit> { { } }

@Composable
fun UserAvatar(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val (name, email) = remember {
        runCatching {
            val prefs = AuthPreferences(context)
            Pair(prefs.savedName, prefs.currentUserId ?: "")
        }.getOrDefault(Pair("", ""))
    }

    val initials = userInitials(name, email)
    val onLogout = LocalOnLogout.current
    var expanded by remember { mutableStateOf(false) }
    val openProfileDesc = stringResource(R.string.profile_open)

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(DarkSurfaceVariant)
                .border(2.dp, PrimaryTeal, CircleShape)
                .clickable(
                    role = Role.Button,
                    onClickLabel = openProfileDesc
                ) { expanded = true }
                .minimumInteractiveComponentSize()
                .testTag("btn_profile")
                .semantics { contentDescription = openProfileDesc },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryTeal
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            if (name.isNotBlank()) {
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            if (email.isNotBlank()) {
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
            }
            if (name.isNotBlank() || email.isNotBlank()) {
                HorizontalDivider()
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.logout)) },
                onClick = {
                    expanded = false
                    onLogout()
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null
                    )
                },
                modifier = Modifier.testTag("btn_logout")
            )
        }
    }
}
