package com.turkcell.app.domain.model

/**
 * Tek bir harcama kaydı.
 *
 * @property id Benzersiz kimlik (UUID string).
 * @property name Harcama adı (kırpılmış, boş olmayan).
 * @property amountInKurus Tutar, kuruş cinsinden. Kayan nokta hatalarından
 * kaçınmak için Double yerine Long kullanılır (ör. 45,50 TL -> 4550).
 * @property category Harcama kategorisi.
 * @property createdAtMillis Oluşturulma zamanı (epoch millis). minSdk 24
 * desteği için java.time yerine Long tercih edilmiştir.
 */
data class Expense(
    val id: String,
    val name: String,
    val amountInKurus: Long,
    val category: ExpenseCategory,
    val createdAtMillis: Long,
)
