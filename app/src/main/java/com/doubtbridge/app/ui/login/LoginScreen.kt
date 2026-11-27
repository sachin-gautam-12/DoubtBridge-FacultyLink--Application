package com.doubtbridge.app.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.DoubtBridgeWatermark
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.OrangePrimaryVariant
import com.doubtbridge.app.viewmodel.LoginFormState

/**
 * Login / Signup screen.
 *
 * Required fields: Name, Role, Department, Email (@lpu.com / @gmail.com / @outlook.in),
 * Registration ID and Year. The Login button stays disabled until [LoginFormState.canLogin].
 * The root uses [imePadding] + verticalScroll so no field is hidden behind the keyboard,
 * including on 360dp-wide phones.
 */
@Composable
fun LoginScreen(
    form: LoginFormState,
    isLoggingIn: Boolean,
    errorMessage: String?,
    onNameChange: (String) -> Unit,
    onRoleChange: (UserRole) -> Unit,
    onDepartmentChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onSectionChange: (String) -> Unit,
    onRollNumberChange: (String) -> Unit,
    onLogin: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emailError = form.emailValidationError()

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Large, low-opacity brand mark behind the form.
        DoubtBridgeWatermark(modifier = Modifier.align(Alignment.Center))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(OrangePrimary, OrangePrimaryVariant))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "DB",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "DoubtBridge",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "FacultyLink · clear every doubt",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            DoubtBridgeCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = OrangePrimary.copy(alpha = 0.30f),
                        spotColor = OrangePrimary.copy(alpha = 0.24f)
                    )
                    .border(
                        width = 1.dp,
                        color = OrangePrimary.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Text(
                    text = "Sign in",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "All fields are required. Data stays on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = form.name,
                    onValueChange = onNameChange,
                    label = { Text("Full name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                RoleDropdown(selectedRole = form.role, onRoleChange = onRoleChange)

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = form.department,
                    onValueChange = onDepartmentChange,
                    label = { Text("Department") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = form.email,
                    onValueChange = onEmailChange,
                    label = { Text("Email") },
                    placeholder = { Text("name@lpu.com") },
                    singleLine = true,
                    isError = emailError != null,
                    supportingText = if (emailError != null) {
                        { Text(text = emailError, color = MaterialTheme.colorScheme.error) }
                    } else {
                        {
                            Text(
                                text = "Allowed: @lpu.com · @gmail.com · @outlook.in",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = form.rollNumber,
                    onValueChange = onRollNumberChange,
                    label = { Text("Registration ID") },
                    placeholder = { Text("e.g. 12118043-2026") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                YearDropdown(selectedYear = form.year, onYearChange = onYearChange)

                if (form.isStudent) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = form.section,
                        onValueChange = onSectionChange,
                        label = { Text("Class / section (optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Dismiss",
                            color = OrangePrimary,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.clickable(onClick = onDismissError).padding(4.dp)
                        )
                    }
                }

                if (!form.canLogin && errorMessage == null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = form.validationError().orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = OrangePrimary
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onLogin,
                    enabled = form.canLogin && !isLoggingIn,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangePrimary,
                        contentColor = Color.White,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (isLoggingIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (form.canLogin) "Login" else "Complete all fields",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Roles: Student · Faculty · HOD · HOS. " +
                    "Sign in as Faculty to see the priority dashboard.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

/** Role picker (Material 3 exposed dropdown). */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun RoleDropdown(
    selectedRole: UserRole,
    onRoleChange: (UserRole) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedRole.displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Role") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            UserRole.entries.forEach { role ->
                DropdownMenuItem(
                    text = { Text(role.displayName) },
                    onClick = { onRoleChange(role); expanded = false }
                )
            }
        }
    }
}

/** Year picker: 1st, 2nd, 3rd and 4th Year. */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun YearDropdown(
    selectedYear: String,
    onYearChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedYear,
            onValueChange = {},
            readOnly = true,
            label = { Text("Year") },
            placeholder = { Text("Select year") },
            isError = selectedYear.isBlank(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            LoginFormState.YEARS.forEach { year ->
                DropdownMenuItem(
                    text = { Text(year) },
                    onClick = { onYearChange(year); expanded = false }
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Previews                                                          */
/* ------------------------------------------------------------------ */

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 900, widthDp = 360)
@Composable
private fun LoginScreenEmptyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        LoginScreen(
            form = LoginFormState(),
            isLoggingIn = false,
            errorMessage = null,
            onNameChange = {}, onRoleChange = {}, onDepartmentChange = {}, onEmailChange = {},
            onYearChange = {}, onSectionChange = {}, onRollNumberChange = {},
            onLogin = {}, onDismissError = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 900, widthDp = 360)
@Composable
private fun LoginScreenValidPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        LoginScreen(
            form = LoginFormState(
                name = "Aarav Singh",
                role = UserRole.STUDENT,
                department = "Computer Science & Engineering",
                email = "aarav@lpu.com",
                rollNumber = "12118043-2026",
                year = "3rd Year",
                section = "CSE-3A"
            ),
            isLoggingIn = false,
            errorMessage = null,
            onNameChange = {}, onRoleChange = {}, onDepartmentChange = {}, onEmailChange = {},
            onYearChange = {}, onSectionChange = {}, onRollNumberChange = {},
            onLogin = {}, onDismissError = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 900, widthDp = 360)
@Composable
private fun LoginScreenInvalidEmailPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        LoginScreen(
            form = LoginFormState(
                name = "Aarav Singh",
                department = "CSE",
                email = "aarav@random.com",
                rollNumber = "12118043",
                year = "2nd Year"
            ),
            isLoggingIn = false,
            errorMessage = null,
            onNameChange = {}, onRoleChange = {}, onDepartmentChange = {}, onEmailChange = {},
            onYearChange = {}, onSectionChange = {}, onRollNumberChange = {},
            onLogin = {}, onDismissError = {}
        )
    }
}
