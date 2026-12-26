// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 OffPay

package com.offpay.icc

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.offpay.icc.ui.theme.BlueAccentTheme
import com.offpay.icc.ui.theme.LocalOffPayAccentTheme
import com.offpay.icc.ui.theme.OffPayGreenWash
import com.offpay.icc.ui.theme.OffPayInk
import com.offpay.icc.ui.theme.OffPayLeafGreen
import com.offpay.icc.ui.theme.OffPayOnboardingSecondary
import com.offpay.icc.ui.theme.OffPayOnboardingSurface
import com.offpay.icc.ui.theme.OffPayStatusError
import com.offpay.icc.ui.theme.OffPayTheme

/**
 * Onboarding step between bank/SIM setup and the carrier checks. Every permission is
 * explained and requested one at a time, and nothing advances until the user taps Next.
 */
class PermissionsActivity : ComponentActivity() {
    private val refresh = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(R.style.Theme_OffPay)
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            CompositionLocalProvider(LocalOffPayAccentTheme provides BlueAccentTheme) {
                OffPayTheme {
                    PermissionsScreen(
                        refresh = refresh,
                        onBack = { goBackToSetup() },
                        onNext = { openCarrierChecks() }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Returning from system settings: re-read every permission.
        refresh.intValue++
    }

    private fun openCarrierChecks() {
        startActivity(Intent(this, TestConfigurationActivity::class.java), setupTransitionOptions(this))
        finish()
    }

    private fun goBackToSetup() {
        startActivity(
            Intent(this, SetupActivity::class.java).putExtra(SetupActivity.EXTRA_REVIEW_SETUP, true),
            setupTransitionOptions(this, backwards = true)
        )
        finish()
    }
}

internal enum class PermissionItem(
    val title: Int,
    val body: Int,
    val icon: ImageVector,
    val required: Boolean,
    val tag: String
) {
    Phone(R.string.permissions_phone_title, R.string.permissions_phone_body, Icons.Outlined.Phone, true, "perm-phone"),
    Overlay(
        R.string.permissions_overlay_title,
        R.string.permissions_overlay_body,
        Icons.Outlined.Layers,
        true,
        "perm-overlay"
    ),
    Camera(R.string.permissions_camera_title, R.string.permissions_camera_body, Icons.Outlined.CameraAlt, true, "perm-camera"),
    Sms(R.string.permissions_sms_title, R.string.permissions_sms_body, Icons.Outlined.Sms, false, "perm-sms"),
    Contacts(
        R.string.permissions_contacts_title,
        R.string.permissions_contacts_body,
        Icons.Outlined.Contacts,
        false,
        "perm-contacts"
    ),
    Notifications(
        R.string.permissions_notifications_title,
        R.string.permissions_notifications_body,
        Icons.Outlined.Notifications,
        false,
        "perm-notifications"
    );

    /** Runtime permissions behind this item; empty for the overlay, which lives in system settings. */
    fun runtimePermissions(): Array<String> = when (this) {
        Phone -> arrayOf(
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.ANSWER_PHONE_CALLS
        )
        Overlay -> emptyArray()
        Camera -> arrayOf(Manifest.permission.CAMERA)
        Sms -> arrayOf(Manifest.permission.RECEIVE_SMS)
        Contacts -> arrayOf(Manifest.permission.READ_CONTACTS)
        Notifications -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyArray()
        }
    }

    fun applies(): Boolean = this != Notifications || Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    fun isGranted(context: Context): Boolean = when (this) {
        Overlay -> Settings.canDrawOverlays(context)
        else -> runtimePermissions().all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }
}

private const val ASKED_PREFIX = "permission_asked_"

/** True when Android will no longer show the dialog, so only app settings can grant it. */
private fun isBlocked(activity: Activity?, item: PermissionItem): Boolean {
    if (activity == null || item == PermissionItem.Overlay || item.isGranted(activity)) return false
    val asked = activity.getSharedPreferences("OffPayPrefs", Context.MODE_PRIVATE)
        .getBoolean(ASKED_PREFIX + item.name, false)
    return asked && item.runtimePermissions().none {
        ActivityCompat.shouldShowRequestPermissionRationale(activity, it)
    }
}

internal fun requiredPermissionsGranted(context: Context): Boolean =
    PermissionItem.entries.filter { it.required && it.applies() }.all { it.isGranted(context) }

@Composable
private fun PermissionsScreen(refresh: MutableIntState, onBack: () -> Unit, onNext: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    val tick by refresh
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        refresh.intValue++
    }
    val settingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        refresh.intValue++
    }
    val items = remember { PermissionItem.entries.filter { it.applies() } }
    // Reading tick keeps every status current after a dialog or a settings round trip.
    val granted = remember(tick) { items.associateWith { it.isGranted(context) } }
    val blocked = remember(tick) { items.associateWith { isBlocked(activity, it) } }
    val canContinue = items.filter { it.required }.all { granted[it] == true }
    BackHandler { onBack() }

    fun request(item: PermissionItem) {
        when {
            item == PermissionItem.Overlay -> settingsLauncher.launch(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
            )
            blocked[item] == true -> settingsLauncher.launch(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
            )
            else -> {
                context.getSharedPreferences("OffPayPrefs", Context.MODE_PRIVATE).edit()
                    .putBoolean(ASKED_PREFIX + item.name, true).apply()
                launcher.launch(item.runtimePermissions())
            }
        }
    }

    OnboardingPage(
        viewportTag = "permissions-content",
        stackTag = "permissions-stack",
        bottomBar = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!canContinue) {
                    Text(
                        stringResource(R.string.permissions_required_hint),
                        color = OffPayOnboardingSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                OnboardingNextButton(
                    text = stringResource(R.string.onboarding_next),
                    enabled = canContinue,
                    tag = "permissions-next",
                    onClick = onNext
                )
            }
        }
    ) {
        Icon(
            Icons.Outlined.Security,
            contentDescription = null,
            tint = OffPayLeafGreen,
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.permissions_title),
            color = OffPayInk,
            fontSize = 31.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.permissions_subtitle),
            color = OffPayOnboardingSecondary,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(OffPayOnboardingSurface)
        ) {
            items.forEachIndexed { index, item ->
                PermissionRow(
                    item = item,
                    granted = granted[item] == true,
                    blocked = blocked[item] == true,
                    onAllow = { request(item) }
                )
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 64.dp),
                        thickness = 0.5.dp,
                        color = OffPayInk.copy(alpha = 0.08f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(item: PermissionItem, granted: Boolean, blocked: Boolean, onAllow: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(horizontal = 16.dp, vertical = 12.dp).testTag(item.tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(OffPayGreenWash),
            contentAlignment = Alignment.Center
        ) {
            Icon(item.icon, contentDescription = null, tint = OffPayLeafGreen, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(item.title), color = OffPayInk, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(if (item.required) R.string.permissions_required else R.string.permissions_optional),
                    color = if (item.required) OffPayStatusError else OffPayOnboardingSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(stringResource(item.body), color = OffPayOnboardingSecondary, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Spacer(Modifier.width(8.dp))
        if (granted) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = OffPayLeafGreen, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.permissions_granted), color = OffPayLeafGreen, fontSize = 13.sp)
            }
        } else {
            TextButton(
                onClick = onAllow,
                colors = ButtonDefaults.textButtonColors(contentColor = OffPayLeafGreen)
            ) {
                Text(
                    stringResource(
                        if (blocked || item == PermissionItem.Overlay) {
                            R.string.permissions_open_settings
                        } else {
                            R.string.permissions_allow
                        }
                    ),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
