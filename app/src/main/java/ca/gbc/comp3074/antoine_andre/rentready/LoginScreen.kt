package ca.gbc.comp3074.antoine_andre.rentready

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Login is shown on the first launch. The same screen is reused for editing
// the profile, with the saved values filled in and a back button.
@Composable
fun LoginScreen(
    initialName: String,
    initialEmail: String,
    isEdit: Boolean,
    onBack: () -> Unit,
    onSubmit: (name: String, email: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }

    // Both fields are required, so the button stays disabled until they are filled.
    val canSubmit = name.trim().isNotEmpty() && email.trim().isNotEmpty()

    // Demo details that can be filled in with one tap.
    val sampleName = stringResource(R.string.sample_name)
    val sampleEmail = stringResource(R.string.sample_email)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        if (isEdit) {
            // Back button returns to the Profile screen without saving.
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = DarkText
                    )
                }
                Text(
                    stringResource(R.string.profile_title),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
            }
            Spacer(Modifier.height(12.dp))
        } else {
            Spacer(Modifier.height(40.dp))
        }

        Text(
            stringResource(if (isEdit) R.string.header_your_account else R.string.login_header),
            fontSize = 13.sp,
            color = MutedText,
            letterSpacing = 1.sp
        )
        Text(
            stringResource(if (isEdit) R.string.edit_profile_title else R.string.login_title),
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DarkText
        )

        Spacer(Modifier.height(8.dp))

        Text(
            stringResource(if (isEdit) R.string.edit_profile_subtitle else R.string.login_subtitle),
            fontSize = 15.sp,
            color = MutedText
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.name_label)) },
            singleLine = true,
            shape = RoundedCornerShape(6.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BorderDark,
                unfocusedBorderColor = BorderDark,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite
            )
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.email_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(6.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BorderDark,
                unfocusedBorderColor = BorderDark,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite
            )
        )

        Spacer(Modifier.height(24.dp))

        // Fills the form with the sample account for quick demos.
        if (!isEdit) {
            TextButton(
                onClick = {
                    name = sampleName
                    email = sampleEmail
                },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    stringResource(R.string.use_sample_account),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = { onSubmit(name.trim(), email.trim()) },
            enabled = canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkText,
                contentColor = Color.White,
                disabledContainerColor = AccentGray,
                disabledContentColor = MutedText
            )
        ) {
            Text(
                stringResource(if (isEdit) R.string.save_button else R.string.continue_button),
                fontSize = 18.sp,
                letterSpacing = 2.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            stringResource(R.string.login_local_note),
            fontSize = 13.sp,
            color = MutedText
        )
    }
}
