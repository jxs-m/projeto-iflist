package com.murilo.appcompras.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.murilo.appcompras.domain.model.ChatMessage
import com.murilo.appcompras.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _currentListId = MutableStateFlow("list_1")

    val messages: StateFlow<List<ChatMessage>> = _currentListId.flatMapLatest { listId ->
        chatRepository.getMessagesForList(listId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setListId(listId: String) {
        _currentListId.value = listId
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            chatRepository.sendMessage(_currentListId.value, text)
        }
    }
}
