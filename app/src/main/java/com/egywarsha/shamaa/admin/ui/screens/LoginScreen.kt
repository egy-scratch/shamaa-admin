package com.egywarsha.shamaa.admin.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.egywarsha.shamaa.admin.R
import com.egywarsha.shamaa.admin.ui.components.PrimaryButton
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors

@Composable
fun LoginScreen(
    signingIn: Boolean,
    error: String?,
    onSignIn: (String, String) -> Unit,
) {
    val c = LocalShamaaColors.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var reveal by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(if (c.night) Color(0xFF1A130B) else c.base, c.base, c.base),
                ),
            ),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(56.dp))
            Box(
                Modifier
                    .size(116.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                c.gold.copy(alpha = if (c.night) 0.22f else 0.30f),
                                c.gold.copy(alpha = if (c.night) 0.06f else 0.14f),
                                Color.Transparent,
                            ),
                        ),
                    )
                    .border(1.dp, c.gold.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.mipmap.ic_launcher),
                    contentDescription = null,
                    modifier = Modifier.size(84.dp).clip(CircleShape),
                )
            }
            Spacer(Modifier.height(18.dp))
            Text("شمعة", style = MaterialTheme.typography.displayLarge, color = c.text)
            Spacer(Modifier.height(2.dp))
            Text(
                "لوحة الإدارة",
                style = MaterialTheme.typography.titleMedium,
                color = c.gold,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "كل اللي بيحصل في شمعة، من مكان واحد.",
                style = MaterialTheme.typography.bodyMedium,
                color = c.text3,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(30.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(c.card)
                    .border(1.dp, c.line, RoundedCornerShape(22.dp))
                    .padding(18.dp),
            ) {
                Text("دخول المالك", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    "بإيميل وكلمة سر حساب المالك على شمعة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.text3,
                )
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.trim() },
                    label = { Text("الإيميل") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Mail, null, tint = c.text3) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("كلمة السر") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = c.text3) },
                    trailingIcon = {
                        IconButton(onClick = { reveal = !reveal }) {
                            Icon(
                                if (reveal) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (reveal) "إخفاء" else "إظهار",
                                tint = c.text3,
                            )
                        }
                    },
                    visualTransformation = if (reveal) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (!signingIn && email.isNotBlank() && password.isNotBlank()) onSignIn(email, password)
                    }),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyLarge,
                )

                if (error != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.dangerWash)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            error,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.danger,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                val enabled = !signingIn && email.isNotBlank() && password.isNotBlank()
                Box(Modifier.fillMaxWidth()) {
                    if (signingIn) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.raised),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                color = c.gold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("بندخل…", style = MaterialTheme.typography.labelLarge, color = c.text2)
                        }
                    } else {
                        PrimaryButton("دخول", {
                            onSignIn(email, password)
                        }, enabled = enabled, fillWidth = true)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.wash)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Shield, null, tint = c.gold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "الدخول للمالك بس. أي حساب تاني بيتقفل على طول، ومفيش أي مفتاح سيرفر جوه التطبيق.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.text2,
                    fontWeight = FontWeight.Normal,
                )
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LocalShamaaColors.current.gold,
    unfocusedBorderColor = LocalShamaaColors.current.lineStrong,
    focusedContainerColor = LocalShamaaColors.current.raised,
    unfocusedContainerColor = LocalShamaaColors.current.raised,
    focusedLabelColor = LocalShamaaColors.current.gold,
    unfocusedLabelColor = LocalShamaaColors.current.text3,
    cursorColor = LocalShamaaColors.current.gold,
)
