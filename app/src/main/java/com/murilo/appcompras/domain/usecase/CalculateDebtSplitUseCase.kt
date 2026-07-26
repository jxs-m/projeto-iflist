package com.murilo.appcompras.domain.usecase

import com.murilo.appcompras.domain.model.DebtSplit
import com.murilo.appcompras.domain.model.ListItem
import com.murilo.appcompras.domain.model.MemberShare
import com.murilo.appcompras.domain.model.User
import java.math.BigDecimal
import java.math.RoundingMode

class CalculateDebtSplitUseCase {

    /**
     * Executa o cálculo de rateio financeiro para Compra Centralizada (RN03, RN05, RN08).
     *
     * @param listId ID da lista de compras
     * @param items Lista de itens da compra
     * @param recipientUser Usuário recebedor (comprador/admin)
     * @param participatingMembers Membros que farão parte do rateio
     */
    operator fun invoke(
        listId: String,
        items: List<ListItem>,
        recipientUser: User,
        participatingMembers: List<User>
    ): DebtSplit {
        // RN03: Apenas itens dados como comprados com preço válido entram no total
        val purchasedItems = items.filter { it.isPurchased && (it.unitPrice ?: 0.0) >= 0 }
        val rawTotal = purchasedItems.sumOf { (it.unitPrice ?: 0.0) * it.quantity }
        val totalBd = BigDecimal.valueOf(rawTotal).setScale(2, RoundingMode.HALF_UP)

        // Se não houver membros devedores além do recebedor, ou total zerado
        val debtors = participatingMembers.filter { it.id != recipientUser.id }
        if (debtors.isEmpty() || totalBd.toDouble() <= 0.0) {
            return DebtSplit(
                listId = listId,
                totalAmount = totalBd.toDouble(),
                totalPurchasedItems = purchasedItems.size,
                recipientUserId = recipientUser.id,
                recipientName = recipientUser.name,
                memberShares = emptyList()
            )
        }

        // RN05 & RN08: Divisão entre os membros ativos do rateio (incluindo o comprador no divisor)
        val totalParticipantsCount = participatingMembers.size
        val countBd = BigDecimal.valueOf(totalParticipantsCount.toLong())

        // Cota-parte base dividida por 2 casas decimais (truncada para baixo)
        val shareBaseBd = totalBd.divide(countBd, 2, RoundingMode.DOWN)
        val shareBaseVal = shareBaseBd.toDouble()

        // Soma das cotas calculadas
        val calculatedSumBd = shareBaseBd.multiply(countBd)

        // RN08: Diferença de centavos (dízima) atribuída ao criador/admin
        val remainderCentsBd = totalBd.subtract(calculatedSumBd)
        val remainderCents = remainderCentsBd.movePointRight(2).toInt()

        val shares = debtors.mapIndexed { index, debtor ->
            // Se houver centavos extras de dízima, adiciona R$0.01 aos primeiros N devedores
            val extraCent = if (index < remainderCents) 0.01 else 0.0
            val finalAmount = BigDecimal.valueOf(shareBaseVal + extraCent)
                .setScale(2, RoundingMode.HALF_UP)
                .toDouble()

            val pixPayload = generatePixPayload(
                key = recipientUser.pixKey ?: "contato@iflist.app",
                recipientName = recipientUser.name,
                amount = finalAmount
            )

            MemberShare(
                userId = debtor.id,
                userName = debtor.name,
                amount = finalAmount,
                pixCopiaECola = pixPayload,
                pixQrCodePayload = pixPayload
            )
        }

        return DebtSplit(
            listId = listId,
            totalAmount = totalBd.toDouble(),
            totalPurchasedItems = purchasedItems.size,
            recipientUserId = recipientUser.id,
            recipientName = recipientUser.name,
            memberShares = shares
        )
    }

    private fun generatePixPayload(key: String, recipientName: String, amount: Double): String {
        val formattedAmount = String.format(java.util.Locale.US, "%.2f", amount)
        val amountLen = formattedAmount.length.toString().padStart(2, '0')
        return "00020126360014BR.GOV.BCB.PIX0114${key}520400005303986540${amountLen}${formattedAmount}5802BR5915${recipientName}6009SAOPAULO62070503***6304"
    }
}
