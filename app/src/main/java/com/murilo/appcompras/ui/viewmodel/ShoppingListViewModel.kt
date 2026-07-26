package com.murilo.appcompras.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.murilo.appcompras.domain.model.*
import com.murilo.appcompras.domain.repository.AuthRepository
import com.murilo.appcompras.domain.repository.ChatRepository
import com.murilo.appcompras.domain.repository.GroupRepository
import com.murilo.appcompras.domain.repository.ShoppingListRepository
import com.murilo.appcompras.domain.usecase.AssignItemUseCase
import com.murilo.appcompras.domain.usecase.AssignResult
import com.murilo.appcompras.domain.usecase.CalculateDebtSplitUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    private val shoppingListRepository: ShoppingListRepository,
    private val groupRepository: GroupRepository,
    private val authRepository: AuthRepository,
    private val chatRepository: ChatRepository,
    private val calculateDebtSplitUseCase: CalculateDebtSplitUseCase,
    private val assignItemUseCase: AssignItemUseCase
) : ViewModel() {

    private val _selectedListId = MutableStateFlow("list_1")
    val selectedListId: StateFlow<String> = _selectedListId

    val currentList: StateFlow<ShoppingList?> = _selectedListId.flatMapLatest { id ->
        shoppingListRepository.getListById(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentItems: StateFlow<List<ListItem>> = _selectedListId.flatMapLatest { id ->
        shoppingListRepository.getListItems(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUser: StateFlow<User?> = authRepository.getCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _debtSplitState = MutableStateFlow<DebtSplit?>(null)
    val debtSplitState: StateFlow<DebtSplit?> = _debtSplitState

    private val _uiAlertMessage = MutableStateFlow<String?>(null)
    val uiAlertMessage: StateFlow<String?> = _uiAlertMessage

    val allLists: StateFlow<List<ShoppingList>> = shoppingListRepository.getAllLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    fun toggleOfflineMode() {
        _isOfflineMode.value = !_isOfflineMode.value
    }

    fun createNewList(groupId: String, title: String, mode: ListMode, eventDateTimestamp: Long?) {
        viewModelScope.launch {
            shoppingListRepository.createList(groupId, title, mode, eventDateTimestamp)
        }
    }

    fun selectList(listId: String) {
        _selectedListId.value = listId
        _debtSplitState.value = null
    }

    fun addItem(name: String, quantity: Double, notes: String?) {
        viewModelScope.launch {
            shoppingListRepository.addItem(_selectedListId.value, name, quantity, notes)
        }
    }

    fun toggleItemPurchased(item: ListItem, unitPrice: Double?) {
        viewModelScope.launch {
            val updated = item.copy(
                isPurchased = !item.isPurchased,
                unitPrice = unitPrice ?: item.unitPrice,
                lastModifiedTimestamp = System.currentTimeMillis()
            )
            shoppingListRepository.updateItem(updated)
        }
    }

    fun toggleAssignItem(item: ListItem) {
        val user = currentUser.value ?: return
        val list = currentList.value ?: return

        viewModelScope.launch {
            when (val result = assignItemUseCase(item, list, user, isGroupAdmin = true)) {
                is AssignResult.Success -> {
                    shoppingListRepository.updateItem(result.updatedItem)
                    result.triggerAlertMessage?.let { alertText ->
                        chatRepository.sendMessage(list.id, alertText, isSystemAlert = true)
                        _uiAlertMessage.value = alertText
                    }
                }
                is AssignResult.Error -> {
                    _uiAlertMessage.value = result.message
                }
            }
        }
    }

    fun calculateSplit(participatingMembers: List<User>) {
        val list = currentList.value ?: return
        val items = currentItems.value
        val recipient = currentUser.value ?: return

        val split = calculateDebtSplitUseCase(
            listId = list.id,
            items = items,
            recipientUser = recipient,
            participatingMembers = participatingMembers
        )
        _debtSplitState.value = split
    }

    fun clearAlert() {
        _uiAlertMessage.value = null
    }
}
