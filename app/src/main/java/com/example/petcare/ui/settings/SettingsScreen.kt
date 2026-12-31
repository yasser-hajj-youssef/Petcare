package com.example.petcare.ui.settings

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.petcare.data.ThemeMode
import com.example.petcare.notify.canPostNotifications
import com.example.petcare.ui.theme.PetCareCardShape
import com.example.petcare.ui.theme.PetCareButtonShape
import com.example.petcare.work.WorkScheduler


// ==========================================
// SETTINGS ROUTE
// ==========================================

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory
    )
) {

    val state by viewModel.uiState
        .collectAsStateWithLifecycle()

    SettingsScreen(
        state = state,
        onBack = onBack,
        onSetRemindersEnabled = viewModel::setRemindersEnabled,
        onPermissionResult = viewModel::onPermissionResult,
        onThemeChange = viewModel::setThemeMode
    )
}


// ==========================================
// SETTINGS SCREEN
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onSetRemindersEnabled: (Boolean) -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onThemeChange: (ThemeMode) -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val context = LocalContext.current

    val lifecycleOwner = LocalLifecycleOwner.current


    // ==========================================
    // NOTIFICATION PERMISSION LOGIC
    // ==========================================

    var notificationsAllowed by remember {

        mutableStateOf(
            NotificationManagerCompat
                .from(context)
                .areNotificationsEnabled()
        )
    }

    DisposableEffect(lifecycleOwner, context) {

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_RESUME) {

                notificationsAllowed =
                    NotificationManagerCompat
                        .from(context)
                        .areNotificationsEnabled()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->

        notificationsAllowed =
            NotificationManagerCompat
                .from(context)
                .areNotificationsEnabled()

        onPermissionResult(
            granted && notificationsAllowed
        )
    }


    // ==========================================
    // MAIN SCREEN
    // ==========================================

    Scaffold(
        containerColor = colors.background,

        topBar = {

            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {

                    IconButton(onClick = onBack) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    navigationIconContentColor = colors.primary,
                    titleContentColor = colors.onBackground
                )
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 20.dp,
                    vertical = 12.dp
                ),

            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // ==========================================
            // SETTINGS HEADER
            // ==========================================

            SettingsHeader()


            // ==========================================
            // NOTIFICATIONS
            // ==========================================

            SettingsSectionTitle(
                title = "Notifications",
                subtitle = "Stay on top of your pet's care"
            )

            NotificationSettingsCard(
                remindersEnabled = state.remindersEnabled,
                notificationsAllowed = notificationsAllowed,
                permissionDenied = state.permissionDenied,

                onToggle = { enabled ->

                    if (!enabled) {

                        onSetRemindersEnabled(false)

                    } else if (
                        Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.TIRAMISU &&
                        !canPostNotifications(context)
                    ) {

                        launcher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )

                    } else if (!notificationsAllowed) {

                        onPermissionResult(false)

                    } else {

                        onSetRemindersEnabled(true)
                    }
                },

                onOpenSettings = {

                    val intent = Intent(
                        Settings.ACTION_APP_NOTIFICATION_SETTINGS
                    ).apply {

                        putExtra(
                            Settings.EXTRA_APP_PACKAGE,
                            context.packageName
                        )
                    }

                    context.startActivity(intent)
                }
            )


            // ==========================================
            // CHECK REMINDERS NOW (NEW)
            // ==========================================

            OutlinedButton(
                onClick = {

                    WorkScheduler.checkRemindersNow(context)

                    Toast.makeText(
                        context,
                        "Checking reminders...",
                        Toast.LENGTH_SHORT
                    ).show()
                },

                enabled = state.remindersEnabled &&
                        notificationsAllowed,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),

                shape = PetCareButtonShape

            ) {

                Icon(
                    Icons.Default.Notifications,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text("Check reminders now")
            }


            // ==========================================
            // APPEARANCE
            // ==========================================

            SettingsSectionTitle(
                title = "Appearance",
                subtitle = "Customize the way PetCare looks"
            )

            ThemeSelectionCard(
                selectedTheme = state.themeMode,
                onThemeChange = onThemeChange
            )


            // ==========================================
            // PETCARE BRANDING
            // ==========================================

            SettingsFooter()

            Spacer(Modifier.height(12.dp))
        }
    }
}


// ==========================================
// SETTINGS HEADER
// ==========================================

@Composable
private fun SettingsHeader() {

    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.primary,
        contentColor = colors.onPrimary
    ) {

        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.onPrimary.copy(alpha = 0.15f),
                contentColor = colors.onPrimary
            ) {

                Box(
                    modifier = Modifier.size(52.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        Icons.Default.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Text(
                text = "Make it yours.",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Personalize your PetCare experience.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimary.copy(alpha = 0.9f)
            )
        }
    }
}


// ==========================================
// REUSABLE SECTION TITLE
// ==========================================

@Composable
private fun SettingsSectionTitle(
    title: String,
    subtitle: String
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


// ==========================================
// NOTIFICATION SETTINGS CARD
// ==========================================

@Composable
private fun NotificationSettingsCard(
    remindersEnabled: Boolean,
    notificationsAllowed: Boolean,
    permissionDenied: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpenSettings: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val showWarning =
        !notificationsAllowed || permissionDenied

    SettingsCard {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            SettingsIcon(
                imageVector = Icons.Default.Notifications
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {

                Text(
                    text = "Care reminders",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Never miss an important care routine.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            Switch(
                checked = remindersEnabled,
                onCheckedChange = onToggle
            )
        }

        HorizontalDivider(
            color = colors.outlineVariant
        )


        // ==========================================
        // NOTIFICATION PERMISSION STATUS
        // ==========================================

        if (showWarning) {

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.errorContainer,
                contentColor = colors.onErrorContainer
            ) {

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {

                            Text(
                                text = "Notifications disabled",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Allow notifications in your " +
                                        "phone settings to receive reminders.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.fillMaxWidth(),
                        shape = PetCareButtonShape,

                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colors.onErrorContainer
                        ),

                        border = BorderStroke(
                            1.dp,
                            colors.onErrorContainer.copy(alpha = 0.5f)
                        )
                    ) {

                        Text("Open notification settings")
                    }
                }
            }

        } else {

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer
            ) {

                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )

                    Text(
                        text = "Notifications allowed",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )

            Text(
                text = "Reminders may arrive a few minutes " +
                        "after their scheduled time.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}


// ==========================================
// THEME SELECTION CARD
// ==========================================

@Composable
fun ThemeSelectionCard(
    selectedTheme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit
) {

    val colors = MaterialTheme.colorScheme

    SettingsCard {

        Text(
            text = "App theme",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Choose the appearance that suits you.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )

        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            ThemeOption(
                title = "System default",
                description = "Follow your device appearance",
                selected = selectedTheme == ThemeMode.SYSTEM,
                onClick = {
                    onThemeChange(ThemeMode.SYSTEM)
                }
            )

            ThemeOption(
                title = "Light mode",
                description = "Clean, bright and refreshing",
                selected = selectedTheme == ThemeMode.LIGHT,
                onClick = {
                    onThemeChange(ThemeMode.LIGHT)
                }
            )

            ThemeOption(
                title = "Dark mode",
                description = "Comfortable in low light",
                selected = selectedTheme == ThemeMode.DARK,
                onClick = {
                    onThemeChange(ThemeMode.DARK)
                }
            )
        }
    }
}


// ==========================================
// THEME OPTION
// ==========================================

@Composable
fun ThemeOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val symbol = when (title) {
        "Light mode" -> "☀"
        "Dark mode" -> "☾"
        else -> "◐"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),

        color = if (selected)
            colors.primaryContainer
        else
            colors.surface,

        contentColor = if (selected)
            colors.onPrimaryContainer
        else
            colors.onSurface,

        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected)
                colors.primary
            else
                colors.outlineVariant
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    role = Role.RadioButton
                )
                .padding(12.dp),

            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Surface(
                shape = RoundedCornerShape(12.dp),

                color = if (selected)
                    colors.primary
                else
                    colors.surfaceVariant,

                contentColor = if (selected)
                    colors.onPrimary
                else
                    colors.onSurfaceVariant
            ) {

                Box(
                    modifier = Modifier.size(42.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = symbol,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,

                    color = if (selected)
                        colors.onPrimaryContainer
                    else
                        colors.onSurfaceVariant
                )
            }

            RadioButton(
                selected = selected,
                onClick = null
            )
        }
    }
}


// ==========================================
// REUSABLE SETTINGS CARD
// ==========================================

@Composable
private fun SettingsCard(
    content: @Composable ColumnScope.() -> Unit
) {

    val colors = MaterialTheme.colorScheme

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = PetCareCardShape,

        colors = CardDefaults.outlinedCardColors(
            containerColor = colors.surface
        ),

        border = BorderStroke(
            1.dp,
            colors.outlineVariant
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            content()
        }
    }
}


// ==========================================
// REUSABLE SETTINGS ICON
// ==========================================

@Composable
private fun SettingsIcon(
    imageVector: ImageVector
) {

    val colors = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer
    ) {

        Box(
            modifier = Modifier.size(46.dp),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = imageVector,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}


// ==========================================
// PETCARE BRANDING FOOTER
// ==========================================

@Composable
private fun SettingsFooter() {

    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Icon(
            Icons.Default.Favorite,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(30.dp)
        )

        Text(
            text = "petcare.",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.primary
        )

        Text(
            text = "Care for what you love.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
    }
}