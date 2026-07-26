package com.murilo.appcompras.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.murilo.appcompras.domain.model.Group
import com.murilo.appcompras.domain.repository.GroupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupViewModel @Inject constructor(
    private val groupRepository: GroupRepository
) : ViewModel() {

    val groups: StateFlow<List<Group>> = groupRepository.getGroups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createGroup(name: String, description: String) {
        viewModelScope.launch {
            groupRepository.createGroup(name, description)
        }
    }

    fun joinGroup(inviteCode: String) {
        viewModelScope.launch {
            groupRepository.joinGroup(inviteCode)
        }
    }
}
