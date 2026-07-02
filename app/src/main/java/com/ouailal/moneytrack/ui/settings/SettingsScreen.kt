package com.ouailal.moneytrack.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.hilt.navigation.compose.hiltViewModel
import com.ouailal.moneytrack.domain.repository.AppTheme
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import android.widget.Toast
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigateToSubscriptions: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    var showThemeDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            viewModel.exportData(
                onSuccess = { jsonString ->
                    try {
                        context.contentResolver.openOutputStream(it)?.use { outputStream ->
                            OutputStreamWriter(outputStream).use { writer ->
                                writer.write(jsonString)
                            }
                        }
                        Toast.makeText(context, "Backup exported successfully", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error saving backup: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                },
                onError = { e ->
                    Toast.makeText(context, "Error exporting data: ${e.message}", Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            try {
                val jsonString = context.contentResolver.openInputStream(it)?.use { inputStream ->
                    BufferedReader(InputStreamReader(inputStream)).use { reader ->
                        reader.readText()
                    }
                }
                
                if (jsonString != null) {
                    viewModel.importData(
                        jsonString = jsonString,
                        onSuccess = {
                            Toast.makeText(context, "Backup imported successfully!", Toast.LENGTH_LONG).show()
                        },
                        onError = { e ->
                            Toast.makeText(context, "Error importing data: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    )
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error reading file: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        SettingsCard(
            icon = Icons.Filled.DarkMode,
            title = "Theme",
            description = when (uiState.theme) {
                AppTheme.LIGHT -> "Light Theme"
                AppTheme.DARK -> "Dark Theme"
                AppTheme.SYSTEM -> "Follows system theme"
            },
            onClick = { showThemeDialog = true }
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsCard(
            icon = Icons.Filled.ColorLens,
            title = "Currency",
            description = uiState.currency,
            onClick = { showCurrencyDialog = true }
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsCard(
            icon = androidx.compose.material.icons.Icons.Filled.Sync,
            title = "Recurring Subscriptions",
            description = "Manage automated monthly bills",
            onClick = onNavigateToSubscriptions
        )

        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            "Backup & Restore",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        SettingsCard(
            icon = Icons.Filled.CloudUpload,
            title = "Export Backup",
            description = "Save your data to a JSON file",
            onClick = { exportLauncher.launch("moneytrack_backup.json") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsCard(
            icon = Icons.Filled.CloudDownload,
            title = "Import Backup",
            description = "Restore your data from a JSON file (Overwrites existing data!)",
            onClick = { importLauncher.launch(arrayOf("application/json")) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        "  About tarwaici",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Version 1.0.0",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    "Personal Finance & Debt Tracker",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Text(
                    "Built with ❤ using Jetpack Compose & Material 3",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Choose Theme") },
            text = {
                Column {
                    ThemeOption(
                        label = "System Default",
                        selected = uiState.theme == AppTheme.SYSTEM,
                        onClick = {
                            viewModel.setTheme(AppTheme.SYSTEM)
                            showThemeDialog = false
                        }
                    )
                    ThemeOption(
                        label = "Light",
                        selected = uiState.theme == AppTheme.LIGHT,
                        onClick = {
                            viewModel.setTheme(AppTheme.LIGHT)
                            showThemeDialog = false
                        }
                    )
                    ThemeOption(
                        label = "Dark",
                        selected = uiState.theme == AppTheme.DARK,
                        onClick = {
                            viewModel.setTheme(AppTheme.DARK)
                            showThemeDialog = false
                        }
                    )
                }
            },
            confirmButton = {}
        )
    }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Choose Currency") },
            text = {
                Column {
                    val currencies = listOf("DH", "$", "€", "£")
                    currencies.forEach { currency ->
                        ThemeOption(
                            label = currency,
                            selected = uiState.currency == currency,
                            onClick = {
                                viewModel.setCurrency(currency)
                                showCurrencyDialog = false
                            }
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
fun ThemeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(modifier = Modifier.width(12.dp))
        Text(label)
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit = {}
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}
