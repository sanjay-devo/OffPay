// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 OffPay

package com.offpay.icc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.offpay.icc.R
import com.offpay.icc.data.BankCatalog
import com.offpay.icc.ui.theme.OffPayInk
import com.offpay.icc.ui.theme.OffPayLeafGreen
import com.offpay.icc.ui.theme.OffPayTextLightGray

/** Full bank list with search, shared by Setup and Settings. Light card, ink text. */
@Composable
fun BankSearchDialog(
    selectedId: String,
    onSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query) { BankCatalog.search(query) }
    val maxHeight = LocalConfiguration.current.screenHeightDp.dp * 0.8f
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(top = 20.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
                .testTag("bank-search-dialog")
        ) {
            Text(
                stringResource(R.string.bank_search_title),
                color = OffPayInk,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 4.dp)
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.bank_search_hint), color = OffPayTextLightGray) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = OffPayTextLightGray) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = OffPayInk,
                    unfocusedTextColor = OffPayInk,
                    cursorColor = OffPayLeafGreen,
                    focusedBorderColor = OffPayLeafGreen,
                    unfocusedBorderColor = OffPayInk.copy(alpha = 0.2f),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth().testTag("bank-search-field")
            )
            Spacer(Modifier.height(8.dp))
            if (results.isEmpty()) {
                Text(
                    stringResource(R.string.bank_search_empty),
                    color = OffPayTextLightGray,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
            LazyColumn(Modifier.weight(1f, fill = false)) {
                items(results, key = { it.first }) { (id, name) ->
                    val chosen = id == selectedId
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) { onSelected(id) }
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 8.dp, vertical = 12.dp)
                            .testTag("bank-$id"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            name,
                            color = OffPayInk,
                            fontSize = 15.sp,
                            fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        if (chosen) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = OffPayLeafGreen, modifier = Modifier.size(20.dp))
                        }
                    }
                    HorizontalDivider(color = OffPayInk.copy(alpha = 0.06f))
                }
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.bank_search_cancel), color = OffPayLeafGreen, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
