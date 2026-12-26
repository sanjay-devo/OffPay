// SPDX-License-Identifier: Apache-2.0
package com.offpay.icc.helpers

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import com.offpay.icc.MainActivity
import com.offpay.icc.data.TestResults
import com.offpay.icc.data.TestResultsManager
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE, application = Application::class)
class OnboardingFlowTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val preferences = context.getSharedPreferences("OffPayPrefs", Context.MODE_PRIVATE)
    private val resultPreferences = context.getSharedPreferences("offpay_test_results", Context.MODE_PRIVATE)

    @Before
    fun reset() {
        preferences.edit().clear().commit()
        resultPreferences.edit().clear().commit()
    }

    @After
    fun cleanup() = reset()

    @Test
    fun appearanceIntroductionNeverRuns() {
        for (chosen in listOf(false, true)) {
            for (welcomed in listOf(false, true)) {
                preferences.edit().putBoolean(OnboardingFlow.APPEARANCE_COMPLETED, chosen)
                    .putBoolean(OnboardingFlow.WELCOME_COMPLETED, welcomed).commit()
                assertFalse(OnboardingFlow.needsAppearance(context))
            }
        }
    }

    @Test
    fun finishingWelcomeDoesNotGrantPaymentSetup() {
        OnboardingFlow.completeWelcome(context)
        assertFalse(preferences.getBoolean("setup_completed", false))
        assertFalse(preferences.getBoolean("test_configuration_completed", false))
        assertNull(TestResultsManager(context).getTestResults())
    }

    @Test
    fun paymentCompletionGoesStraightHomeAndFinishesItsOrigin() {
        val ready = TestResults(ussdEnabled = true, upi123Enabled = true, timestamp = 123L)
        TestResultsManager(context).saveTestResults(ready)
        val controller = Robolectric.buildActivity(Activity::class.java).setup()
        val activity = controller.get()

        OnboardingFlow.afterPayments(activity)

        val destination = shadowOf(activity).nextStartedActivity
        assertEquals(MainActivity::class.java.name, destination.component?.className)
        assertTrue(destination.flags and Intent.FLAG_ACTIVITY_CLEAR_TOP != 0)
        assertTrue(activity.isFinishing)
        assertNull(shadowOf(activity).nextStartedActivity)
        assertEquals(ready, TestResultsManager(context).getTestResults())
        controller.pause().stop().destroy()
    }
}
