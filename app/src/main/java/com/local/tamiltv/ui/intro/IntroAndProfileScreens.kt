package com.local.tamiltv.ui.intro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.tamiltv.data.local.ProfileEntity
import com.local.tamiltv.theme.AlaguColors
import com.local.tamiltv.theme.AlaguSans
import com.local.tamiltv.ui.components.AlaguRibbonLogo
import com.local.tamiltv.ui.components.AlaguWordmark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BrandIntroScreen(onComplete: () -> Unit) {
    val scale = remember { Animatable(0.85f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { alpha.animateTo(1f, tween(700)) }
        scale.animateTo(1.05f, tween(1400, easing = FastOutSlowInEasing))
        delay(450)
        onComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AlaguColors.PureBlack),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
        ) {
            AlaguRibbonLogo(modifier = Modifier.size(96.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ALAGU",
                    fontFamily = AlaguSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    letterSpacing = (-0.03).sp,
                    color = Color.White
                )
                Text(
                    text = "CLOUD TV",
                    fontFamily = AlaguSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    letterSpacing = (-0.03).sp,
                    color = AlaguColors.Crimson
                )
            }
        }

        OutlinedButton(
            onClick = onComplete,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.dp, AlaguColors.BorderSubtle),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Text("SKIP", fontFamily = AlaguSans, fontSize = 11.sp, color = AlaguColors.TextSecondary)
        }
    }
}

private val AVATAR_HEXES = listOf("#E50914", "#1D4ED8", "#46D369", "#B45309", "#7C3AED", "#0D9488")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileGateScreen(
    profiles: List<ProfileEntity>,
    currentPin: String,
    onConsumePinHint: suspend () -> Boolean,
    onSelectProfile: (ProfileEntity) -> Unit,
    onAddProfile: (name: String, colorHex: String, isKids: Boolean, pinLocked: Boolean) -> Unit,
    onDeleteCustomProfile: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var pinTarget by remember { mutableStateOf<ProfileEntity?>(null) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf("") }
    var showHintInModal by remember { mutableStateOf(false) }

    var addOpen by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newColor by remember { mutableStateOf(AVATAR_HEXES[4]) }
    var newKids by remember { mutableStateOf(false) }
    var newPinLock by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AlaguColors.Obsidian)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            AlaguWordmark(logoSize = 32.dp, fontSizeSp = 20)

            Text(
                text = "Who's watching?",
                fontFamily = AlaguSans,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                letterSpacing = (-0.03).sp,
                color = Color.White
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                maxItemsInEachRow = 4
            ) {
                profiles.forEach { profile ->
                    var focused by remember { mutableStateOf(false) }
                    val bgColor = runCatching { Color(android.graphics.Color.parseColor(profile.avatarHex)) }
                        .getOrDefault(AlaguColors.Crimson)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(112.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(bgColor)
                                .border(
                                    BorderStroke(
                                        if (focused) 3.dp else 1.dp,
                                        if (focused) Color.White else Color.Transparent
                                    ),
                                    RoundedCornerShape(4.dp)
                                )
                                .onFocusChanged { focused = it.isFocused }
                                .clickable {
                                    if (!profile.pinProtected) {
                                        onSelectProfile(profile)
                                    } else {
                                        pinTarget = profile
                                        pinInput = ""
                                        pinError = ""
                                        scope.launch {
                                            showHintInModal = onConsumePinHint()
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.name.take(1).uppercase(),
                                fontFamily = AlaguSans,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 38.sp,
                                color = Color.White
                            )
                            if (profile.pinProtected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xB3000000))
                                        .padding(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            if (profile.isCustom) {
                                IconButton(
                                    onClick = { onDeleteCustomProfile(profile.id) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(28.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = profile.name,
                            fontFamily = AlaguSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = AlaguColors.TextSecondary
                        )
                    }
                }

                // + Add Profile card
                var addFocused by remember { mutableStateOf(false) }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(AlaguColors.SurfaceElevated)
                            .border(
                                BorderStroke(
                                    if (addFocused) 3.dp else 1.dp,
                                    if (addFocused) Color.White else AlaguColors.BorderSubtle
                                ),
                                RoundedCornerShape(4.dp)
                            )
                            .onFocusChanged { addFocused = it.isFocused }
                            .clickable { addOpen = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Profile",
                            tint = AlaguColors.TextSecondary,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                    Text(
                        text = "Add Profile",
                        fontFamily = AlaguSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = AlaguColors.TextMuted
                    )
                }
            }
        }
    }

    // PIN Dialog (hint shown max 1-2x/day only inside dialog)
    pinTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { pinTarget = null },
            containerColor = AlaguColors.SurfaceElevated,
            title = {
                Text("Enter PIN for ${target.name}", fontFamily = AlaguSans, fontWeight = FontWeight.Bold, color = Color.White)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 6) pinInput = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        placeholder = { Text("PIN", color = AlaguColors.TextMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError.isNotEmpty()) {
                        Text(pinError, color = AlaguColors.Crimson, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    } else if (showHintInModal) {
                        Text("Default PIN: 1234", color = AlaguColors.TextMuted, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput == currentPin) {
                            pinTarget = null
                            onSelectProfile(target)
                        } else {
                            pinError = "Incorrect PIN"
                            pinInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlaguColors.Crimson)
                ) {
                    Text("Unlock", fontFamily = AlaguSans, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pinTarget = null }) {
                    Text("Cancel", color = AlaguColors.TextSecondary)
                }
            }
        )
    }

    // Add Profile Dialog
    if (addOpen) {
        AlertDialog(
            onDismissRequest = { addOpen = false },
            containerColor = AlaguColors.SurfaceElevated,
            title = {
                Text("Add Profile", fontFamily = AlaguSans, fontWeight = FontWeight.Bold, color = Color.White)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { if (it.length <= 20) newName = it },
                        singleLine = true,
                        label = { Text("Profile Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AVATAR_HEXES.forEach { hex ->
                            val c = Color(android.graphics.Color.parseColor(hex))
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(c)
                                    .border(
                                        BorderStroke(2.dp, if (newColor == hex) Color.White else Color.Transparent),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .clickable { newColor = hex }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kids Mode", fontFamily = AlaguSans, color = Color.White)
                        Switch(checked = newKids, onCheckedChange = { newKids = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("PIN Lock", fontFamily = AlaguSans, color = Color.White)
                        Switch(checked = newPinLock, onCheckedChange = { newPinLock = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onAddProfile(newName, newColor, newKids, newPinLock)
                            newName = ""
                            newKids = false
                            newPinLock = false
                            addOpen = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlaguColors.Crimson)
                ) {
                    Text("Create", fontFamily = AlaguSans, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { addOpen = false }) {
                    Text("Cancel", color = AlaguColors.TextSecondary)
                }
            }
        )
    }
}
