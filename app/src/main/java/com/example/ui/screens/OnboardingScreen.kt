package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.NexusCard
import com.example.ui.theme.LocalNexusColors
import com.example.util.Formatters

@Composable
fun OnboardingScreen(
    onComplete: (
        familyName: String,
        city: String,
        currencyCode: String,
        pin: String,
        lockFinance: Boolean,
        firstMemberName: String,
        firstMemberRole: String,
        childName: String,
        childBirthMillis: Long?,
        childGender: String
    ) -> Unit
) {
    var familyName by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Jakarta") }
    var currency by remember { mutableStateOf("IDR") }
    var pin by remember { mutableStateOf("") }
    var lockFinance by remember { mutableStateOf(true) }
    var firstMemberName by remember { mutableStateOf("") }
    var firstMemberRole by remember { mutableStateOf("Ayah") }
    var addChild by remember { mutableStateOf(false) }
    var childName by remember { mutableStateOf("") }
    var childBirthStr by remember { mutableStateOf("2024-01-15") }
    var childGender by remember { mutableStateOf("L") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        val isWide = maxWidth >= 820.dp
        val scroll = rememberScrollState()

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OnboardingHeroPane(modifier = Modifier.weight(0.95f))
                OnboardingFormPane(
                    familyName = familyName, onFamilyName = { familyName = it; errorMsg = null },
                    city = city, onCity = { city = it },
                    currency = currency, onCurrency = { currency = it },
                    pin = pin, onPin = { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
                    lockFinance = lockFinance, onLockFinance = { lockFinance = it },
                    firstMemberName = firstMemberName, onFirstMemberName = { firstMemberName = it },
                    firstMemberRole = firstMemberRole, onFirstMemberRole = { firstMemberRole = it },
                    addChild = addChild, onAddChild = { addChild = it },
                    childName = childName, onChildName = { childName = it },
                    childBirthStr = childBirthStr, onChildBirthStr = { childBirthStr = it },
                    childGender = childGender, onChildGender = { childGender = it },
                    errorMsg = errorMsg,
                    onSubmit = {
                        if (familyName.isBlank()) {
                            errorMsg = "Mohon isi nama keluarga terlebih dahulu."
                        } else if (pin.isNotEmpty() && pin.length < 4) {
                            errorMsg = "PIN minimal 4 digit angka (atau kosongkan jika tanpa PIN)."
                        } else {
                            val birthMillis = if (addChild && childName.isNotBlank()) {
                                Formatters.parseDateInput(childBirthStr) ?: System.currentTimeMillis()
                            } else null
                            onComplete(
                                familyName, city, currency, pin, lockFinance,
                                firstMemberName, firstMemberRole, childName, birthMillis, childGender
                            )
                        }
                    },
                    modifier = Modifier.weight(1.15f).verticalScroll(scroll)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                OnboardingHeroPane(modifier = Modifier.fillMaxWidth())
                OnboardingFormPane(
                    familyName = familyName, onFamilyName = { familyName = it; errorMsg = null },
                    city = city, onCity = { city = it },
                    currency = currency, onCurrency = { currency = it },
                    pin = pin, onPin = { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
                    lockFinance = lockFinance, onLockFinance = { lockFinance = it },
                    firstMemberName = firstMemberName, onFirstMemberName = { firstMemberName = it },
                    firstMemberRole = firstMemberRole, onFirstMemberRole = { firstMemberRole = it },
                    addChild = addChild, onAddChild = { addChild = it },
                    childName = childName, onChildName = { childName = it },
                    childBirthStr = childBirthStr, onChildBirthStr = { childBirthStr = it },
                    childGender = childGender, onChildGender = { childGender = it },
                    errorMsg = errorMsg,
                    onSubmit = {
                        if (familyName.isBlank()) {
                            errorMsg = "Mohon isi nama keluarga terlebih dahulu."
                        } else if (pin.isNotEmpty() && pin.length < 4) {
                            errorMsg = "PIN minimal 4 digit angka (atau kosongkan jika tanpa PIN)."
                        } else {
                            val birthMillis = if (addChild && childName.isNotBlank()) {
                                Formatters.parseDateInput(childBirthStr) ?: System.currentTimeMillis()
                            } else null
                            onComplete(
                                familyName, city, currency, pin, lockFinance,
                                firstMemberName, firstMemberRole, childName, birthMillis, childGender
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun OnboardingHeroPane(modifier: Modifier = Modifier) {
    val nexusColors = LocalNexusColors.current
    NexusCard(
        modifier = modifier,
        containerColor = nexusColors.sidebarBg,
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_home),
                contentDescription = "Ilustrasi Home Nexus",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Text(
                "HOME NEXUS",
                style = MaterialTheme.typography.displayMedium,
                color = nexusColors.sidebarText
            )
            Text(
                "ONE HOME. ONE FAMILY. ONE CONNECTED LIFE.",
                style = MaterialTheme.typography.labelLarge,
                color = nexusColors.sidebarActiveAccent
            )
            Text(
                "Pusat kendali rumah tangga modern yang menyimpan seluruh jadwal, keuangan, tabungan, cicilan, tumbuh kembang anak, dan kenangan keluarga secara aman dan offline di perangkat Anda.",
                style = MaterialTheme.typography.bodyLarge,
                color = nexusColors.sidebarText.copy(alpha = 0.85f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = nexusColors.success)
                Text(
                    "100% SQLite Lokal • Privasi Terjaga • Tanpa Cloud Pihak Ketiga",
                    style = MaterialTheme.typography.labelMedium,
                    color = nexusColors.sidebarText
                )
            }
        }
    }
}

@Composable
private fun OnboardingFormPane(
    familyName: String, onFamilyName: (String) -> Unit,
    city: String, onCity: (String) -> Unit,
    currency: String, onCurrency: (String) -> Unit,
    pin: String, onPin: (String) -> Unit,
    lockFinance: Boolean, onLockFinance: (Boolean) -> Unit,
    firstMemberName: String, onFirstMemberName: (String) -> Unit,
    firstMemberRole: String, onFirstMemberRole: (String) -> Unit,
    addChild: Boolean, onAddChild: (Boolean) -> Unit,
    childName: String, onChildName: (String) -> Unit,
    childBirthStr: String, onChildBirthStr: (String) -> Unit,
    childGender: String, onChildGender: (String) -> Unit,
    errorMsg: String?,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    NexusCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Atur Profil Keluarga Anda", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Lengkapi data awal agar Home Nexus siap digunakan sesuai kondisi keluarga Anda.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = familyName,
                onValueChange = onFamilyName,
                label = { Text("Nama Keluarga (mis. Pratama)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("onboarding_family_name")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = city,
                    onValueChange = onCity,
                    label = { Text("Kota (untuk cuaca)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mata Uang", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("IDR", "USD", "SGD").forEach { code ->
                            FilterChip(
                                selected = currency == code,
                                onClick = { onCurrency(code) },
                                label = { Text(code) }
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = firstMemberName,
                    onValueChange = onFirstMemberName,
                    label = { Text("Nama Anda / Anggota Utama") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("Peran", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Ayah", "Ibu").forEach { r ->
                            FilterChip(
                                selected = firstMemberRole == r,
                                onClick = { onFirstMemberRole(r) },
                                label = { Text(r) }
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tambahkan Profil Anak Sekarang?", style = MaterialTheme.typography.titleSmall)
                Switch(checked = addChild, onCheckedChange = onAddChild)
            }

            if (addChild) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = childName,
                        onValueChange = onChildName,
                        label = { Text("Nama Anak") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = childBirthStr,
                        onValueChange = onChildBirthStr,
                        label = { Text("Tgl Lahir (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = childGender == "L",
                        onClick = { onChildGender("L") },
                        label = { Text("Laki-laki") }
                    )
                    FilterChip(
                        selected = childGender == "P",
                        onClick = { onChildGender("P") },
                        label = { Text("Perempuan") }
                    )
                }
            }

            OutlinedTextField(
                value = pin,
                onValueChange = onPin,
                label = { Text("PIN Keamanan (4-6 digit, opsional)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (pin.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Kunci Halaman Keuangan dengan PIN", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = lockFinance, onCheckedChange = onLockFinance)
                }
            }

            if (errorMsg != null) {
                Text(errorMsg, color = LocalNexusColors.current.danger, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = onSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboarding_submit_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Mulai Gunakan Home Nexus", fontWeight = FontWeight.Bold)
            }
        }
    }
}
