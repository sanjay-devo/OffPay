// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 OffPay

package com.offpay.icc.ui.home

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.offpay.icc.R
import com.offpay.icc.TestConfigurationActivity
import com.offpay.icc.ui.theme.OffPayInk
import com.offpay.icc.ui.theme.OffPayTextLightGray
import com.offpay.icc.ui.theme.OffPayYellow

/**
 * *99# shortcut codes (NPCI NUUP menu): 1 Send money (1 mobile, 3 UPI ID,
 * 5 IFSC + account), 3 Check balance, 7 UPI PIN (set / change).
 */
object UssdShortcuts {
    const val TO_BANK_ACCOUNT = "*99*1*5#"
    const val CHECK_BALANCE = "*99*3#"
    const val UPI_PIN = "*99*7#"
}

/** Dials a *99# shortcut directly; falls back to the dialer when CALL_PHONE is not granted. */
fun dialUssdShortcut(context: Context, code: String) {
    val uri = Uri.parse("tel:" + code.replace("#", Uri.encode("#")))
    val canCall = ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
        PackageManager.PERMISSION_GRANTED
    val intent = Intent(if (canCall) Intent.ACTION_CALL else Intent.ACTION_DIAL, uri)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.quick_dial_failed, Toast.LENGTH_SHORT).show()
    } catch (e: SecurityException) {
        Toast.makeText(context, R.string.quick_dial_failed, Toast.LENGTH_SHORT).show()
    }
}

/**
 * PhonePe-style single row of money actions: Scan & Pay, To Mobile,
 * To Bank A/c, Check Balance, UPI PIN. USSD actions stay locked until the
 * *99# setup test has passed; tapping a locked one opens that test.
 */
@Composable
fun HomeQuickActions(
    onScanClick: () -> Unit,
    onMobileClick: () -> Unit,
    isUssdReady: Boolean,
    isUpi123Ready: Boolean,
    isScanning: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ussd: (String) -> Unit = { code ->
        if (isUssdReady) {
            dialUssdShortcut(context, code)
        } else {
            context.startActivity(Intent(context, TestConfigurationActivity::class.java))
        }
    }
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(6.dp, RoundedCornerShape(20.dp), clip = false,
                ambientColor = OffPayInk.copy(alpha = 0.08f), spotColor = OffPayInk.copy(alpha = 0.08f))
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(horizontal = 8.dp, vertical = 16.dp)
    ) {
        Text(
            text = stringResource(R.string.quick_title),
            color = OffPayInk,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp, bottom = 14.dp)
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Top
        ) {
            val mod = Modifier.weight(1f)
            QuickAction(
                label = stringResource(if (isScanning) R.string.home_scan_opening else R.string.quick_scan),
                icon = Icons.Outlined.QrCodeScanner,
                locked = !isUssdReady,
                tag = "quick-scan",
                modifier = mod,
                onClick = { if (!isScanning) onScanClick() }
            )
            QuickAction(
                label = stringResource(R.string.quick_mobile),
                icon = Icons.Outlined.PhoneAndroid,
                locked = !isUpi123Ready,
                tag = "quick-mobile",
                modifier = mod,
                onClick = onMobileClick
            )
            QuickAction(
                label = stringResource(R.string.quick_bank),
                icon = Icons.Outlined.AccountBalance,
                locked = !isUssdReady,
                tag = "quick-bank",
                modifier = mod,
                onClick = {
                    if (isUssdReady) {
                        context.startActivity(Intent(context, com.offpay.icc.ui.activities.PayToBankActivity::class.java))
                    } else {
                        context.startActivity(Intent(context, TestConfigurationActivity::class.java))
                    }
                }
            )
            QuickAction(
                label = stringResource(R.string.quick_balance),
                icon = Icons.Outlined.AccountBalanceWallet,
                locked = !isUssdReady,
                tag = "quick-balance",
                modifier = mod,
                onClick = { ussd(UssdShortcuts.CHECK_BALANCE) }
            )
            QuickAction(
                label = stringResource(R.string.quick_pin),
                icon = Icons.Outlined.Password,
                locked = !isUssdReady,
                tag = "quick-pin",
                modifier = mod,
                onClick = { ussd(UssdShortcuts.UPI_PIN) }
            )
        }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: ImageVector,
    locked: Boolean,
    tag: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (locked) OffPayYellow.copy(alpha = 0.35f) else OffPayYellow)
                .border(1.dp, OffPayInk.copy(alpha = 0.08f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (locked) Icons.Outlined.Lock else icon,
                contentDescription = null,
                tint = if (locked) OffPayInk.copy(alpha = 0.55f) else OffPayInk,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            color = if (locked) OffPayTextLightGray else OffPayInk,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}
