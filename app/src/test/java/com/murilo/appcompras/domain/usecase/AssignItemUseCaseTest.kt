package com.murilo.appcompras.domain.usecase

import com.murilo.appcompras.domain.model.ListItem
import com.murilo.appcompras.domain.model.ListMode
import com.murilo.appcompras.domain.model.ShoppingList
import com.murilo.appcompras.domain.model.User
import org.junit.Assert.*
import org.junit.Test

class AssignItemUseCaseTest {

    private val useCase = AssignItemUseCase()
    private val user1 = User("user_1", "Murilo", "murilo@iflist.app")
    private val user2 = User("user_2", "Ana", "ana@iflist.app")

    private val shoppingList = ShoppingList(
        id = "list_2",
        groupId = "group_1",
        title = "Churrasco",
        mode = ListMode.MESA_PARTILHADA,
        createdByUserId = "user_1",
        eventDateTimestamp = System.currentTimeMillis() + (12 * 60 * 60 * 1000) // Em 12 horas
    )

    @Test
    fun `test assign unassigned item successfully`() {
        val item = ListItem("1", "list_2", "Picanha")
        val result = useCase(item, shoppingList, user1, isGroupAdmin = false)

        assertTrue(result is AssignResult.Success)
        val success = result as AssignResult.Success
        assertEquals("user_1", success.updatedItem.assignedUserId)
        assertEquals("Murilo", success.updatedItem.assignedUserName)
    }

    @Test
    fun `test cannot assign item already taken by another user (RN01)`() {
        val item = ListItem("1", "list_2", "Picanha", assignedUserId = "user_2", assignedUserName = "Ana")
        val result = useCase(item, shoppingList, user1, isGroupAdmin = false)

        assertTrue(result is AssignResult.Error)
        val error = result as AssignResult.Error
        assertTrue(error.message.contains("RN01"))
    }

    @Test
    fun `test unassigning item less than 24h triggers alert message (RN09)`() {
        val item = ListItem("1", "list_2", "Picanha", assignedUserId = "user_1", assignedUserName = "Murilo")
        val result = useCase(item, shoppingList, user1, isGroupAdmin = false)

        assertTrue(result is AssignResult.Success)
        val success = result as AssignResult.Success
        assertNull(success.updatedItem.assignedUserId)
        assertNotNull(success.triggerAlertMessage)
        assertTrue(success.triggerAlertMessage!!.contains("desistiu"))
    }
}
