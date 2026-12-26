// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 OffPay

package com.offpay.icc.ui.activities

import android.content.Intent
import android.os.Bundle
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.offpay.icc.ContactPickerFlow
import com.offpay.icc.MainActivity
import com.offpay.icc.OnboardingNextButton
import com.offpay.icc.PayContactFields
import com.offpay.icc.R
import com.offpay.icc.constants.AppConstants
import com.offpay.icc.rememberPayContactState
import com.offpay.icc.ui.components.OffPayPageHeader
import com.offpay.icc.ui.theme.OffPayAccentProvider
import com.offpay.icc.ui.theme.OffPayCanvas
import com.offpay.icc.ui.theme.OffPayInk
import com.offpay.icc.ui.theme.OffPayTextLightGray
import com.offpay.icc.ui.theme.OffPayYellow

/** Dedicated "To Mobile Number" page. Pays through the existing UPI 123PAY call flow on Home. */
class PayToMobileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(R.style.Theme_OffPay)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            OffPayAccentProvider {
                OffPaySettingsTheme {
                    PayToMobileScreen(onBack = { finish() }) { phone, amount, name ->
                        startActivity(
                            Intent(this, MainActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                                .putExtra(MainActivity.EXTRA_PAY_PHONE, phone)
                                .putExtra(MainActivity.EXTRA_PAY_AMOUNT, amount)
                                .putExtra(MainActivity.EXTRA_PAY_NAME, name)
                        )
                        finish()
                    }
                }
            }
        }
    }
}

@Composable
private fun PayToMobileScreen(onBack: () -> Unit, onPay: (String, String, String?) -> Unit) {
    val state = rememberPayContactState()
    val chooseContact = ContactPickerFlow(state)
    Column(
        Modifier
            .fillMaxSize()
            .background(OffPayCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        OffPayPageHeader(
            title = "To Mobile Number",
            subtitle = "UPI 123PAY · works without internet",
            onBack = onBack
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PageHero(Icons.Outlined.PhoneAndroid, "Send money to any UPI mobile number", "Pick a contact or type the 10-digit number.")
            PageCard { PayContactFields(state, chooseContact) }
            PageNote(
                "Limit ₹${AppConstants.UPI123PAY_MAX_AMOUNT.toLong()} per payment. " +
                    "You'll get a call; follow the voice steps and enter your UPI PIN on the keypad."
            )
        }
        Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            OnboardingNextButton(
                text = if (state.amount.isNotEmpty()) "Pay ₹${state.amount}" else "Pay",
                enabled = state.canTransfer,
                tag = "pay-mobile-confirm"
            ) { onPay(state.phoneNumber, state.amount, state.selectedContactName) }
        }
    }
}

@Composable
internal fun PageHero(icon: ImageVector, title: String, body: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(OffPayYellow),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = OffPayInk, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = OffPayInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp)
            Spacer(Modifier.height(2.dp))
            Text(body, color = OffPayTextLightGray, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
internal fun PageCard(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(16.dp)
    ) { content() }
}

@Composable
internal fun PageNote(text: String) {
    Text(
        text,
        color = OffPayTextLightGray,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}
