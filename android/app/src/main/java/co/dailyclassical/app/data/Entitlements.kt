package co.dailyclassical.app.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Premium on Android (iOS EntitlementStore): `premium = testPremium || accountPremium`.
 *
 * - [accountPremium]: Premium granted on the signed-in account (comp), the `premium` field of the
 *   backend's user payload (backend/src/routes/account.ts `userPayload`).
 * - [testPremium]: TEMPORARY. There is no Play Billing yet, so the paywall's button unlocks Premium
 *   on this device without payment (the founder's decision, 14 Dec), and Settings can turn it off
 *   again. Stored in SharedPreferences, off by default.
 *
 * This class is the one seam for entitlements: when Play Billing / RevenueCat lands, replace
 * [testPremium] and [unlockTestPremium] with the store's entitlement and purchase/restore calls;
 * the UI only reads [premium] and opens the paywall.
 */
class Entitlements(context: Context, session: Session) {
    private val sp = context.getSharedPreferences("entitlements", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _testPremium = MutableStateFlow(sp.getBoolean(KEY_TEST, false))
    /** Unlocked on this device from the temporary paywall (no payment). */
    val testPremium: StateFlow<Boolean> = _testPremium

    /** Granted on the signed-in account (comp Premium). */
    val accountPremium: StateFlow<Boolean> =
        session.user.map { it?.premium == true }.stateIn(scope, SharingStarted.Eagerly, session.user.value?.premium == true)

    /** Whether the reader has Premium; the UI recomposes when it changes. */
    val premium: StateFlow<Boolean> =
        combine(_testPremium, accountPremium) { test, account -> test || account }
            .stateIn(scope, SharingStarted.Eagerly, _testPremium.value || accountPremium.value)

    /** The paywall's button while there is no store: Premium on this device, without payment. */
    fun unlockTestPremium() = setTestPremium(true)

    /** Settings › Premium: turn test Premium off again, so testers can see both states. */
    fun setTestPremium(on: Boolean) {
        _testPremium.value = on
        sp.edit().putBoolean(KEY_TEST, on).apply()
    }

    private companion object {
        const val KEY_TEST = "testPremium"
    }
}
