package com.example.core.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.FilterChip
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LanguageMenuButton
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.model.PrimaryGoal
import com.example.core.model.UserRole

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoleOnboardingScreen(
    initialName: String,
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    isSubmitting: Boolean,
    errorMessage: String?,
    onSubmit: (
        displayName: String,
        role: UserRole,
        gymName: String,
        specialty: String,
        coachCode: String
    ) -> Unit,
    onSignOut: () -> Unit,
    onGoalSelected: (PrimaryGoal) -> Unit = {}
) {
    val s = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    var displayName by remember { mutableStateOf(initialName) }
    var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
    var selectedGoal by remember { mutableStateOf(PrimaryGoal.GENERAL_FITNESS) }
    var gymName by remember { mutableStateOf("Barzin Studio") }
    var specialty by remember { mutableStateOf("Strength & Hypertrophy") }
    var coachCode by remember { mutableStateOf("") }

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
                .widthIn(max = 580.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageMenuButton(
                    selected = currentLanguage,
                    onSelect = onLanguageSelected,
                    buttonTestTag = "onboarding_language_menu_button"
                )
                TextButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("onboarding_sign_out_button")
                ) {
                    Text(s.signOut, color = MaterialTheme.colorScheme.error)
                }
            }

            Text(
                text = s.completeProfileTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = s.completeProfileSubtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(60) },
                label = { Text(s.displayNameLabel) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input"),
                shape = RoundedCornerShape(14.dp)
            )

            Text(
                text = s.selectRoleLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoleChoiceCard(
                    title = s.roleStudentTitle,
                    description = s.roleStudentDesc,
                    icon = Icons.AutoMirrored.Filled.DirectionsRun,
                    selected = selectedRole == UserRole.STUDENT,
                    onClick = { selectedRole = UserRole.STUDENT },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("role_student_card")
                )
                RoleChoiceCard(
                    title = s.roleCoachTitle,
                    description = s.roleCoachDesc,
                    icon = Icons.Filled.School,
                    selected = selectedRole == UserRole.COACH,
                    onClick = { selectedRole = UserRole.COACH },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("role_coach_card")
                )
            }

            if (selectedRole == UserRole.COACH) {
                OutlinedTextField(
                    value = gymName,
                    onValueChange = { gymName = it.take(60) },
                    label = { Text(s.gymNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_gym_input"),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = specialty,
                    onValueChange = { specialty = it.take(80) },
                    label = { Text(s.specialtyLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_specialty_input"),
                    shape = RoundedCornerShape(14.dp)
                )
            } else {
                OutlinedTextField(
                    value = coachCode,
                    onValueChange = { coachCode = it.uppercase().take(32) },
                    label = { Text(s.coachCodeOptionalLabel) },
                    placeholder = { Text("COACH-XXXX") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_coach_code_input"),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            Text(
                text = ext.primaryGoalLabel,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PrimaryGoal.entries.forEach { goal ->
                    FilterChip(
                        selected = selectedGoal == goal,
                        onClick = { selectedGoal = goal },
                        label = { Text(ext.goalLabel(goal, currentLanguage)) },
                        modifier = Modifier.testTag("onboarding_goal_${goal.name.lowercase()}")
                    )
                }
            }

            if (errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onGoalSelected(selectedGoal)
                    onSubmit(
                        displayName.ifBlank { "Barzin User" },
                        selectedRole,
                        gymName,
                        specialty,
                        coachCode
                    )
                },
                enabled = !isSubmitting && displayName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("finish_setup_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = s.finishSetup,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RoleChoiceCard(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant
    val iconTint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
