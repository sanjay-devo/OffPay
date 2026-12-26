// SPDX-License-Identifier: Apache-2.0
package com.offpay.icc.ui.home

import android.content.Context
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HomeAppearanceTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @After fun cleanup() { context.getSharedPreferences("OffPayPrefs", Context.MODE_PRIVATE).edit().clear().commit() }

    @Test fun homeIsAlwaysClassicWithTheOffPayPalette() {
        assertEquals(HomeAppearance(classic = true, monochrome = false), HomeAppearance.read(context))
    }

    @Test fun oldStoredChoicesNoLongerChangeTheHome() {
        context.getSharedPreferences("OffPayPrefs", Context.MODE_PRIVATE).edit()
            .putBoolean("home_classic", false).putBoolean("home_monochrome", true)
            .putBoolean("home_blood_red", true).commit()
        assertEquals(HomeAppearance.FIXED, HomeAppearance.read(context))
    }

    @Test fun savingAppearanceDoesNotGrantPaymentSetup() {
        HomeAppearance(classic = true).save(context)
        assertNull(com.offpay.icc.data.TestResultsManager(context).getTestResults())
        assertFalse(
            context.getSharedPreferences("OffPayPrefs", Context.MODE_PRIVATE).getBoolean("setup_completed", false)
        )
    }
}
