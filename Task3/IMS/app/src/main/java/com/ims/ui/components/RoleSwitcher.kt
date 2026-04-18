package com.ims.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ims.data.model.UserRole
import com.ims.util.RoleManager

/**
 * Reusable component for quickly switching roles.
 */
@Composable
fun RoleSwitcher(modifier: Modifier = Modifier) {
    val currentRole by RoleManager.currentRole.collectAsState()
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.padding(16.dp)) {
        FloatingActionButton(
            onClick = { expanded = true }
        ) {
            Icon(Icons.Default.Person, contentDescription = "Switch Role")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            UserRole.values().forEach { role ->
                DropdownMenuItem(
                    text = { Text(role.name) },
                    onClick = {
                        RoleManager.setRole(role)
                        expanded = false
                    }
                )
            }
        }
    }
}
