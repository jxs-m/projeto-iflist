package com.murilo.appcompras.domain.usecase

import com.murilo.appcompras.domain.model.ListItem
import com.murilo.appcompras.domain.model.User
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateDebtSplitUseCaseTest {

    private val useCase = CalculateDebtSplitUseCase()
    private val recipient = User("user_1", "Murilo", "murilo@iflist.app", "123.456.789-00")
    private val debtor1 = User("user_2", "Ana", "ana@iflist.app")
    private val debtor2 = User("user_3", "Carlos", "carlos@iflist.app")

    @Test
    fun `test exact split among 3 participants`() {
        val items = listOf(
            ListItem("1", "list_1", "Carne", 1.0, 90.00, isPurchased = true)
        )
        val split = useCase(
            listId = "list_1",
            items = items,
            recipientUser = recipient,
            participatingMembers = listOf(recipient, debtor1, debtor2)
        )

        assertEquals(90.00, split.totalAmount, 0.001)
        assertEquals(2, split.memberShares.size)
        assertEquals(30.00, split.memberShares[0].amount, 0.001)
        assertEquals(30.00, split.memberShares[1].amount, 0.001)
    }

    @Test
    fun `test split with remainder cents assigned correctly to first debtors (RN08)`() {
        // Total R$ 10.00 dividido entre 3 pessoas = 3.3333...
        // 3.33 x 3 = 9.99 (Sobra 0.01) -> Deve ir para o primeiro devedor (3.34 e 3.33)
        val items = listOf(
            ListItem("1", "list_1", "Item", 1.0, 10.00, isPurchased = true)
        )
        val split = useCase(
            listId = "list_1",
            items = items,
            recipientUser = recipient,
            participatingMembers = listOf(recipient, debtor1, debtor2)
        )

        assertEquals(10.00, split.totalAmount, 0.001)
        assertEquals(3.34, split.memberShares[0].amount, 0.001)
        assertEquals(3.33, split.memberShares[1].amount, 0.001)
    }

    @Test
    fun `test non-purchased items are excluded from calculation (RN03)`() {
        val items = listOf(
            ListItem("1", "list_1", "Carne", 1.0, 100.00, isPurchased = true),
            ListItem("2", "list_1", "Cerveja", 1.0, 50.00, isPurchased = false) // Não comprado
        )
        val split = useCase(
            listId = "list_1",
            items = items,
            recipientUser = recipient,
            participatingMembers = listOf(recipient, debtor1)
        )

        assertEquals(100.00, split.totalAmount, 0.001)
        assertEquals(50.00, split.memberShares[0].amount, 0.001)
    }
}
