// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 OffPay

package com.offpay.icc.ui.activities

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.offpay.icc.OnboardingNextButton
import com.offpay.icc.R
import com.offpay.icc.ui.components.OffPayPageHeader
import com.offpay.icc.ui.home.UssdShortcuts
import com.offpay.icc.ui.home.dialUssdShortcut
import com.offpay.icc.ui.theme.OffPayAccentProvider
import com.offpay.icc.ui.theme.OffPayCanvas
import com.offpay.icc.ui.theme.OffPayInk
import com.offpay.icc.ui.theme.OffPayLeafGreen
import com.offpay.icc.ui.theme.OffPayStatusError
import com.offpay.icc.ui.theme.OffPayTextLightGray
import com.offpay.icc.ui.theme.OffPayYellow

private val IFSC_PATTERN = Regex("^[A-Z]{4}0[A-Z0-9]{6}$")
private const val MIN_ACCOUNT_DIGITS = 9
private const val MAX_ACCOUNT_DIGITS = 18
private const val MAX_AMOUNT_DIGITS = 6

/**
 * Dedicated "To Bank Account" page. Collects IFSC, account and amount, checks
 * them, then opens *99# "Send money → IFSC & A/c" (*99*1*5#) with the IFSC
 * already on the clipboard. The steps stay on screen with copy buttons.
 */
class PayToBankActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(R.style.Theme_OffPay)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            OffPayAccentProvider {
                OffPaySettingsTheme {
                    PayToBankScreen(onBack = { finish() })
                }
            }
        }
    }
}

@Composable
@Suppress("LongMethod")
private fun PayToBankScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var account by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var ifsc by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var started by rememberSaveable { mutableStateOf(false) }

    val accountOk = account.length in MIN_ACCOUNT_DIGITS..MAX_ACCOUNT_DIGITS
    val confirmMismatch = confirm.isNotEmpty() && confirm != account
    val ifscOk = IFSC_PATTERN.matches(ifsc)
    val ifscError = ifsc.length == 11 && !ifscOk
    val amountOk = (amount.toLongOrNull() ?: 0L) > 0
    val ready = accountOk && confirm == account && ifscOk && amountOk

    Column(
        Modifier
            .fillMaxSize()
            .background(OffPayCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        OffPayPageHeader(
            title = "To Bank Account",
            subtitle = "*99# · works without internet",
            onBack = onBack
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PageHero(Icons.Outlined.AccountBalance, "Send money to any bank account", "Enter the account number and IFSC.")
            PageCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BankField("Account holder name (optional)", name, { name = it.take(40) }, tag = "bank-name")
                    BankField(
                        "Account number", account,
                        { v -> if (v.all(Char::isDigit) && v.length <= MAX_ACCOUNT_DIGITS) account = v },
                        keyboard = KeyboardType.NumberPassword, secret = true, tag = "bank-account"
                    )
                    BankField(
                        "Confirm account number", confirm,
                        { v -> if (v.all(Char::isDigit) && v.length <= MAX_ACCOUNT_DIGITS) confirm = v },
                        keyboard = KeyboardType.Number,
                        error = if (confirmMismatch) "Account numbers don't match" else null,
                        tag = "bank-confirm"
                    )
                    BankField(
                        "IFSC code", ifsc,
                        { v -> ifsc = v.uppercase().filter { it.isLetterOrDigit() }.take(11) },
                        caps = true,
                        error = if (ifscError) "Check the IFSC, e.g. SBIN0001234" else null,
                        tag = "bank-ifsc"
                    )
                    BankField(
                        "Amount (₹)", amount,
                        { v -> if (v.all(Char::isDigit) && v.length <= MAX_AMOUNT_DIGITS) amount = v.trimStart('0') },
                        keyboard = KeyboardType.Number, tag = "bank-amount"
                    )
                }
            }
            if (started || ready) {
                PageCard {
                    Column {
                        Text("On the *99# screen", color = OffPayInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        StepRow(1, "Paste IFSC", ifsc) { copySensitive(context, "IFSC", ifsc) }
                        StepRow(2, "Enter account number", maskAccount(account)) { copySensitive(context, "Account", account) }
                        StepRow(3, "Enter amount", if (amount.isEmpty()) "" else "₹$amount") { copySensitive(context, "Amount", amount) }
                        StepRow(4, "Enter your UPI PIN", "Only on the *99# screen", copy = null)
                    }
                }
            }
            PageNote(
                "OffPay copies the IFSC before opening *99#, so you can paste it straight in. " +
                    "Never share your UPI PIN with anyone."
            )
        }
        Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            OnboardingNextButton(
                text = if (amountOk) "Pay ₹$amount via *99#" else "Pay via *99#",
                enabled = ready,
                tag = "pay-bank-confirm"
            ) {
                copySensitive(context, "IFSC", ifsc, toast = false)
                started = true
                dialUssdShortcut(context, UssdShortcuts.TO_BANK_ACCOUNT)
            }
        }
    }
}

@Composable
private fun BankField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    keyboard: KeyboardType = KeyboardType.Text,
    caps: Boolean = false,
    secret: Boolean = false,
    error: String? = null,
    tag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, color = OffPayTextLightGray) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it, color = OffPayStatusError, fontSize = 12.sp) } },
        visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboard,
            capitalization = if (caps) KeyboardCapitalization.Characters else KeyboardCapitalization.None
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = OffPayInk,
            unfocusedTextColor = OffPayInk,
            cursorColor = OffPayLeafGreen,
            focusedBorderColor = OffPayLeafGreen,
            unfocusedBorderColor = OffPayInk.copy(alpha = 0.2f),
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent
        ),
        modifier = Modifier.fillMaxWidth().testTag(tag)
    )
}

@Composable
private fun StepRow(number: Int, title: String, value: String, copy: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(26.dp).clip(CircleShape).background(OffPayYellow),
            contentAlignment = Alignment.Center
        ) {
            Text("$number", color = OffPayInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = OffPayInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            if (value.isNotEmpty()) Text(value, color = OffPayTextLightGray, fontSize = 13.sp)
        }
        if (copy != null && value.isNotEmpty()) {
            IconButton(onClick = copy) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = OffPayLeafGreen, modifier = Modifier.size(20.dp))
            }
        }
    }
    if (number < 4) HorizontalDivider(color = OffPayInk.copy(alpha = 0.06f))
}

private fun maskAccount(account: String): String =
    if (account.length <= 4) account else "•".repeat(account.length - 4) + account.takeLast(4)

private fun copySensitive(context: Context, label: String, value: String, toast: Boolean = true) {
    if (value.isEmpty()) return
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    val clip = ClipData.newPlainText(label, value)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
    }
    try {
        clipboard.setPrimaryClip(clip)
        if (toast && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
        }
    } catch (e: SecurityException) {
        Toast.makeText(context, "Couldn't copy $label", Toast.LENGTH_SHORT).show()
    }
}
