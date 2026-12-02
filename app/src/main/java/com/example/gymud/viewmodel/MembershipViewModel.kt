package com.example.gymud.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymud.data.model.MembershipPaymentHistory
import com.example.gymud.data.model.MembershipPlan
import com.example.gymud.data.repository.MembershipRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class MembershipViewModel(
    private val repository: MembershipRepository = MembershipRepository()
) : ViewModel() {

    private val _paymentHistory = MutableStateFlow<List<MembershipPaymentHistory>>(emptyList())
    val paymentHistory: StateFlow<List<MembershipPaymentHistory>> = _paymentHistory

    private val _activePlanInfo = MutableStateFlow(Pair("Sin membresía activa", "---"))
    val activePlanInfo: StateFlow<Pair<String, String>> = _activePlanInfo

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    fun loadUserData(userId: String) {
        if (userId.isBlank()) return

        repository.getPaymentHistoryStream(userId)
            .onEach { list ->
                _paymentHistory.value = list
            }
            .launchIn(viewModelScope)

        repository.getActiveMembershipStream(userId)
            .onEach { info ->
                _activePlanInfo.value = info
            }
            .launchIn(viewModelScope)
    }

    fun purchasePlan(
        plan: MembershipPlan,
        paymentMethod: String,
        userId: String,
        userName: String,
        onSuccess: () -> Unit = {}
    ) {
        _isProcessing.value = true
        viewModelScope.launch {
            repository.purchaseOrRenewMembership(plan, paymentMethod, userId, userName).fold(
                onSuccess = {
                    _isProcessing.value = false
                    _message.value = "¡Membresía ${plan.name} activada con éxito!"
                    onSuccess()
                },
                onFailure = { error ->
                    _isProcessing.value = false
                    _message.value = "Error al procesar el pago: ${error.localizedMessage}"
                }
            )
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
