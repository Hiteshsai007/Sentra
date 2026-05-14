package com.sentra.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sentra.app.ui.theme.*
import com.sentra.app.ui.viewmodel.ContactsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    onBack: () -> Unit,
    viewModel: ContactsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var phoneInput by remember { mutableStateOf("") }
    var showOtpDialog by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    var pendingContactId by remember { mutableStateOf("") }
    var pendingOtp by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trusted Contacts", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SentraSurfaceDark
                )
            )
        },
        containerColor = SentraSurfaceDark
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            // Info card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SentraRed.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = SentraRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Trusted contacts receive SMS alerts with a tracking link when a theft event is detected.",
                        fontSize = 13.sp,
                        color = SentraTextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Add contact input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    placeholder = { Text("+91 98765 43210") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SentraRed,
                        unfocusedBorderColor = SentraBorder,
                        cursorColor = SentraRed
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        val cleanPhone = phoneInput.replace(Regex("[\\s\\-()]"), "")
                        viewModel.addContact(cleanPhone) { contactId, otp ->
                            pendingContactId = contactId
                            pendingOtp = otp
                            otpInput = otp  // Auto-fill in MVP mode
                            showOtpDialog = true
                            phoneInput = ""
                        }
                    },
                    enabled = phoneInput.length >= 10 && !uiState.isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SentraRed),
                    modifier = Modifier.height(56.dp)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Add")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Contact list
            if (uiState.contacts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.GroupAdd,
                            contentDescription = null,
                            tint = SentraTextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No trusted contacts yet",
                            color = SentraTextMuted,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.contacts) { contact ->
                        ContactCard(
                            phone = contact.phoneE164,
                            verified = contact.verified,
                            onRemove = { viewModel.removeContact(contact.contactId) }
                        )
                    }
                }
            }

            // Error
            if (uiState.error != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = StatusRed.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        uiState.error!!,
                        color = StatusRed,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }

    // OTP Verification Dialog
    if (showOtpDialog) {
        AlertDialog(
            onDismissRequest = { showOtpDialog = false },
            title = { Text("Verify Contact", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        "MVP Mode: The OTP is shown below (in production, this would be sent via SMS).",
                        fontSize = 13.sp,
                        color = SentraTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = StatusGreen.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "OTP: $pendingOtp",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusGreen,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { if (it.length <= 6) otpInput = it },
                        placeholder = { Text("000000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SentraRed,
                            cursorColor = SentraRed
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.verifyContact(pendingContactId, otpInput)
                        showOtpDialog = false
                        otpInput = ""
                    },
                    enabled = otpInput.length == 6,
                    colors = ButtonDefaults.buttonColors(containerColor = SentraRed)
                ) {
                    Text("Verify")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOtpDialog = false }) {
                    Text("Cancel", color = SentraTextSecondary)
                }
            },
            containerColor = SentraSurfaceCard
        )
    }
}

@Composable
private fun ContactCard(
    phone: String,
    verified: Boolean,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SentraSurfaceCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (verified) StatusGreen.copy(alpha = 0.12f)
                        else StatusYellow.copy(alpha = 0.12f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (verified) Icons.Default.VerifiedUser else Icons.Default.Pending,
                    contentDescription = null,
                    tint = if (verified) StatusGreen else StatusYellow,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(phone, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = SentraTextPrimary)
                Text(
                    if (verified) "Verified ✓" else "Pending verification",
                    fontSize = 12.sp,
                    color = if (verified) StatusGreen else StatusYellow
                )
            }

            IconButton(onClick = onRemove) {
                Icon(Icons.Default.RemoveCircleOutline, "Remove", tint = StatusRed.copy(alpha = 0.7f))
            }
        }
    }
}
