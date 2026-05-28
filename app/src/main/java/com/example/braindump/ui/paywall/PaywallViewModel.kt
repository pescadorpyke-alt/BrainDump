package com.example.braindump.ui.paywall

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.billing.BillingManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val billingManager: BillingManager
) : ViewModel() {

    val isPro: StateFlow<Boolean> = billingManager.isPro

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _devProOverride = MutableStateFlow(false)
    val devProOverride: StateFlow<Boolean> = _devProOverride

    fun subscribe(activity: Activity) {
        viewModelScope.launch {
            _isLoading.value = true
            val details = billingManager.getSubscriptionDetails()
            if (details != null) {
                billingManager.launchBillingFlow(activity, details)
            }
            _isLoading.value = false
        }
    }

    /** DEBUG-only: toggle Pro state without a real subscription. */
    fun toggleDevPro() {
        val newValue = !_devProOverride.value
        _devProOverride.value = newValue
        billingManager.forceProState(newValue)
    }
}
