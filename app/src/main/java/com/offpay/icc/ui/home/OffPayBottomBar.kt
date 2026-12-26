// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 OffPay

package com.offpay.icc.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offpay.icc.R
import com.offpay.icc.ui.theme.OffPayDisabledGray
import com.offpay.icc.ui.theme.OffPayInk
import com.offpay.icc.ui.theme.OffPayYellow

enum class OffPayTab { Home, History }

private val BarHeight = 84.dp
private val ScanRaise = 34.dp

/**
 * Bottom navigation: Home, a raised QR Pay button in the middle, and History.
 * Uses the OffPay yellow for the active tab pill and the scan button, with ink on yellow.
 */
@Composable
fun OffPayBottomBar(
    selected: OffPayTab,
    onHome: () -> Unit,
    onScan: () -> Unit,
    onHistory: () -> Unit,
    modifier: Modifier = Modifier,
    scanEnabled: Boolean = true
) {
    Box(modifier.fillMaxWidth().testTag("bottom-bar")) {
        Box(
            Modifier
                .padding(top = ScanRaise)
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp), clip = false,
                    ambientColor = OffPayInk.copy(alpha = 0.10f), spotColor = OffPayInk.copy(alpha = 0.10f))
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(Color.White)
                .navigationBarsPadding()
        ) {
            Row(
                Modifier.fillMaxWidth().height(BarHeight),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BarTab(
                    label = stringResource(R.string.nav_home),
                    icon = if (selected == OffPayTab.Home) Icons.Filled.Home else Icons.Outlined.Home,
                    active = selected == OffPayTab.Home,
                    tag = "nav-home",
                    onClick = onHome,
                    modifier = Modifier.weight(1f)
                )
                Column(
                    Modifier.weight(1f).fillMaxHeight().padding(bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        stringResource(R.string.nav_qr_pay),
                        color = OffPayDisabledGray,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.6.sp
                    )
                }
                BarTab(
                    label = stringResource(R.string.nav_history),
                    icon = if (selected == OffPayTab.History) Icons.Filled.History else Icons.Outlined.History,
                    active = selected == OffPayTab.History,
                    tag = "nav-history",
                    onClick = onHistory,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        ScanButton(
            enabled = scanEnabled,
            onClick = onScan,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun ScanButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val description = stringResource(R.string.nav_qr_pay)
    Box(
        modifier
            .size(84.dp)
            .shadow(14.dp, RoundedCornerShape(28.dp), clip = false,
                ambientColor = OffPayYellow.copy(alpha = 0.45f), spotColor = OffPayYellow.copy(alpha = 0.45f))
            .clip(RoundedCornerShape(28.dp))
            .background(OffPayYellow.copy(alpha = 0.30f))
            .padding(6.dp)
            .clip(RoundedCornerShape(23.dp))
            .border(3.dp, Color.White, RoundedCornerShape(23.dp))
            .background(if (enabled) OffPayYellow else OffPayYellow.copy(alpha = 0.6f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .testTag("nav-scan"),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, tint = OffPayInk, modifier = Modifier.size(34.dp))
    }
}

@Composable
private fun BarTab(
    label: String,
    icon: ImageVector,
    active: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val tint = if (active) OffPayInk else OffPayDisabledGray
    Column(
        modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { selected = active }
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (active) OffPayYellow else Color.Transparent)
                .padding(horizontal = 18.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            color = tint,
            fontSize = 13.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            letterSpacing = 0.6.sp
        )
    }
}
