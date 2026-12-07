package com.example.core.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LanguageMenuButton
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.model.UserRole
import kotlinx.coroutines.launch
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard

data class PendingRegistration(
    val displayName: String,
    val role: UserRole,
    val gymName: String,
    val specialty: String,
    val coachCode: String
)

data class OfflineAccountCreateRequest(
    val username: String,
    val password: String,
    val displayName: String,
    val role: UserRole,
    val gymName: String,
    val specialty: String,
    val coachCode: String
)

private enum class AuthMode {
    LOGIN, REGISTER
}

@Composable
fun AuthScreen(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onPrepareRegistration: (PendingRegistration?) -> Unit,
    onAuthSuccess: () -> Unit,
    onOfflineSignIn: suspend (username: String, password: String) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    onOfflineRegister: suspend (OfflineAccountCreateRequest) -> Result<Unit> = { Result.success(Unit) }
) {
    val s = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var authMode by remember { mutableStateOf(AuthMode.LOGIN) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Offline SQLite login fields
    var offlineLoginUser by remember { mutableStateOf("") }
    var offlineLoginPass by remember { mutableStateOf("") }
    var showLoginPass by remember { mutableStateOf(false) }

    // Register form fields
    var regUsername by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var showRegPass by remember { mutableStateOf(false) }
    var regName by remember { mutableStateOf("") }
    var regRole by remember { mutableStateOf(UserRole.STUDENT) }
    var regGymName by remember { mutableStateOf("Barzin Studio") }
    var regSpecialty by remember { mutableStateOf("Strength & Hypertrophy") }
    var regCoachCode by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Language Switcher Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FitnessCenter,
                            contentDescription = s.appName,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = s.appName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                LanguageMenuButton(
                    selected = currentLanguage,
                    onSelect = onLanguageSelected,
                    buttonTestTag = "auth_language_menu_button"
                )
            }

            // Hero Artwork Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (authMode == AuthMode.LOGIN) 210.dp else 148.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_gym),
                    contentDescription = s.tagline,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.85f),
                                    ObsidianBg
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = s.appName.uppercase(),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = s.tagline,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Side-by-Side Login | Register Segmented Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SlateCard)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AuthModePill(
                    label = s.loginTab,
                    icon = Icons.AutoMirrored.Filled.Login,
                    selected = authMode == AuthMode.LOGIN,
                    onClick = {
                        authMode = AuthMode.LOGIN
                        errorMessage = null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_mode_login_tab")
                )
                AuthModePill(
                    label = s.registerTab,
                    icon = Icons.Filled.PersonAdd,
                    selected = authMode == AuthMode.REGISTER,
                    onClick = {
                        authMode = AuthMode.REGISTER
                        errorMessage = null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_mode_register_tab")
                )
            }

            AnimatedContent(
                targetState = authMode,
                label = "auth_mode_content"
            ) { mode ->
                if (mode == AuthMode.LOGIN) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            color = SlateCard,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Storage,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = ext.offlineAccountCardTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                OutlinedTextField(
                                    value = offlineLoginUser,
                                    onValueChange = { offlineLoginUser = it.take(40) },
                                    label = { Text(ext.offlineUsernameLabel) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("offline_login_username_input"),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                OutlinedTextField(
                                    value = offlineLoginPass,
                                    onValueChange = { offlineLoginPass = it.take(64) },
                                    label = { Text(ext.offlinePasswordLabel) },
                                    singleLine = true,
                                    visualTransformation = if (showLoginPass) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(onClick = { showLoginPass = !showLoginPass }) {
                                            Icon(
                                                imageVector = if (showLoginPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = null
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("offline_login_password_input"),
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                        }

                        AuthFeatureRow(
                            icon = Icons.Filled.CloudSync,
                            tint = MaterialTheme.colorScheme.primary,
                            label = s.cloudSyncFeature
                        )
                        AuthFeatureRow(
                            icon = Icons.Filled.OfflineBolt,
                            tint = MaterialTheme.colorScheme.secondary,
                            label = s.offlineReadyFeature
                        )
                        AuthFeatureRow(
                            icon = Icons.Filled.VerifiedUser,
                            tint = MaterialTheme.colorScheme.tertiary,
                            label = s.roleBasedFeature
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = regName,
                            onValueChange = { regName = it.take(60) },
                            label = { Text(s.displayNameLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_name_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = regUsername,
                            onValueChange = { regUsername = it.take(40) },
                            label = { Text(ext.offlineUsernameLabel) },
                            placeholder = { Text("athlete_01") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_username_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = regPassword,
                            onValueChange = { regPassword = it.take(64) },
                            label = { Text(ext.offlinePasswordLabel) },
                            singleLine = true,
                            visualTransformation = if (showRegPass) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showRegPass = !showRegPass }) {
                                    Icon(
                                        imageVector = if (showRegPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = null
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_password_input"),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RegisterRolePill(
                                title = s.roleStudentTitle,
                                icon = Icons.AutoMirrored.Filled.DirectionsRun,
                                selected = regRole == UserRole.STUDENT,
                                onClick = { regRole = UserRole.STUDENT },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("register_role_student")
                            )
                            RegisterRolePill(
                                title = s.roleCoachTitle,
                                icon = Icons.Filled.School,
                                selected = regRole == UserRole.COACH,
                                onClick = { regRole = UserRole.COACH },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("register_role_coach")
                            )
                        }

                        if (regRole == UserRole.COACH) {
                            OutlinedTextField(
                                value = regGymName,
                                onValueChange = { regGymName = it.take(60) },
                                label = { Text(s.gymNameLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_gym_input"),
                                shape = RoundedCornerShape(14.dp)
                            )
                            OutlinedTextField(
                                value = regSpecialty,
                                onValueChange = { regSpecialty = it.take(80) },
                                label = { Text(s.specialtyLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_specialty_input"),
                                shape = RoundedCornerShape(14.dp)
                            )
                        } else {
                            OutlinedTextField(
                                value = regCoachCode,
                                onValueChange = { regCoachCode = it.uppercase().take(32) },
                                label = { Text(s.coachCodeOptionalLabel) },
                                placeholder = { Text("COACH-XXXX") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_coach_code_input"),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }
                }
            }

            if (errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Primary Offline SQLite Action (Sign In Offline OR Create Offline Account)
            val isOfflineRegisterReady = regName.isNotBlank() && regUsername.trim().length >= 3 && regPassword.length >= 6
            val isOfflineLoginReady = offlineLoginUser.trim().length >= 3 && offlineLoginPass.isNotBlank()
            OutlinedButton(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    scope.launch {
                        val res = if (authMode == AuthMode.LOGIN) {
                            onOfflineSignIn(offlineLoginUser, offlineLoginPass)
                        } else {
                            onOfflineRegister(
                                OfflineAccountCreateRequest(
                                    username = regUsername,
                                    password = regPassword,
                                    displayName = regName,
                                    role = regRole,
                                    gymName = regGymName,
                                    specialty = regSpecialty,
                                    coachCode = regCoachCode
                                )
                            )
                        }
                        isLoading = false
                        res.onFailure { err ->
                            errorMessage = err.message ?: "Offline authentication failed"
                        }
                    }
                },
                enabled = !isLoading && if (authMode == AuthMode.LOGIN) isOfflineLoginReady else isOfflineRegisterReady,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag(if (authMode == AuthMode.LOGIN) "offline_sign_in_button" else "create_offline_account_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Storage,
                    contentDescription = if (authMode == AuthMode.LOGIN) ext.offlineSignInButton else ext.offlineCreateAccountButton,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (authMode == AuthMode.LOGIN) ext.offlineSignInButton else ext.offlineCreateAccountButton,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Secondary Cloud CTA (Login or Register with Google for Cloud Sync)
            val isRegisterReady = authMode == AuthMode.LOGIN || regName.isNotBlank()
            Button(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    if (authMode == AuthMode.REGISTER) {
                        onPrepareRegistration(
                            PendingRegistration(
                                displayName = regName.trim().ifBlank { "Barzin Athlete" },
                                role = regRole,
                                gymName = regGymName.trim(),
                                specialty = regSpecialty.trim(),
                                coachCode = regCoachCode.trim()
                            )
                        )
                    } else {
                        onPrepareRegistration(null)
                    }
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            onPrepareRegistration(null)
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                            onPrepareRegistration(null)
                        }
                    )
                },
                enabled = !isLoading && isRegisterReady,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag(if (authMode == AuthMode.LOGIN) "google_sign_in_button" else "google_register_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (authMode == AuthMode.LOGIN) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondary
                    },
                    contentColor = if (authMode == AuthMode.LOGIN) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSecondary
                    }
                ),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = s.signingIn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = if (authMode == AuthMode.LOGIN) s.signInWithGoogle else s.registerWithGoogle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = ext.offlineModeSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AuthModePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RegisterRolePill(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun AuthFeatureRow(
    icon: ImageVector,
    tint: Color,
    label: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
