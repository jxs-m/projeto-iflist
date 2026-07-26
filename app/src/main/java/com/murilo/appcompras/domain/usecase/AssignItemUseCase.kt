package com.murilo.appcompras.domain.usecase

import com.murilo.appcompras.domain.model.ListItem
import com.murilo.appcompras.domain.model.ShoppingList
import com.murilo.appcompras.domain.model.User

sealed class AssignResult {
    data class Success(val updatedItem: ListItem, val triggerAlertMessage: String? = null) : AssignResult()
    data class Error(val message: String) : AssignResult()
}

class AssignItemUseCase {

    /**
     * Executa a atribuição ("Eu levo") ou desmarcação de responsabilidade de um item (RN01, RN04, RN09).
     */
    operator fun invoke(
        item: ListItem,
        list: ShoppingList,
        currentUser: User,
        isGroupAdmin: Boolean
    ): AssignResult {
        val isCurrentlyAssigned = item.assignedUserId != null

        // Atribuindo o item ("Eu levo")
        if (!isCurrentlyAssigned) {
            val updated = item.copy(
                assignedUserId = currentUser.id,
                assignedUserName = currentUser.name,
                lastModifiedTimestamp = System.currentTimeMillis()
            )
            return AssignResult.Success(updatedItem = updated)
        }

        // RN01: Se o item já pertence a outro usuário e não é desatribuição pelo mesmo nem admin
        if (item.assignedUserId != currentUser.id && !isGroupAdmin) {
            return AssignResult.Error("Este item já foi assumido por ${item.assignedUserName} (RN01).")
        }

        // RN04: Desmarcando o próprio item (ou via Admin)
        var alertMessage: String? = null

        // RN09: Se faltar menos de 24 horas para o evento, dispara alerta
        list.eventDateTimestamp?.let { eventTimestamp ->
            val now = System.currentTimeMillis()
            val hoursDiff = (eventTimestamp - now) / (1000 * 60 * 60)
            if (hoursDiff in 0..24) {
                alertMessage = "⚠️ ATENÇÃO: ${currentUser.name} desistiu de levar o item '${item.name}' a menos de 24h do evento!"
            }
        }

        val unassigned = item.copy(
            assignedUserId = null,
            assignedUserName = null,
            lastModifiedTimestamp = System.currentTimeMillis()
        )

        return AssignResult.Success(updatedItem = unassigned, triggerAlertMessage = alertMessage)
    }
}
