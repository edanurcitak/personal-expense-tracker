package com.turkcell.app.domain.model

/**
 * Harcama listesinin sıralama seçenekleri.
 */
enum class SortOption(val displayName: String) {
    DATE_DESC("Tarih (yeni önce)"),
    DATE_ASC("Tarih (eski önce)"),
    AMOUNT_DESC("Tutar (yüksek önce)"),
    AMOUNT_ASC("Tutar (düşük önce)"),
    ;

    companion object {
        val Default: SortOption = DATE_DESC
    }
}

/**
 * Listeyi seçilen seçeneğe göre sıralar. Eşit değerlerde ikincil anahtar
 * olarak oluşturulma zamanı kullanılır; böylece sıralama deterministik olur.
 */
fun List<Expense>.sortedByOption(option: SortOption): List<Expense> = when (option) {
    SortOption.DATE_DESC -> sortedByDescending { it.createdAtMillis }
    SortOption.DATE_ASC -> sortedBy { it.createdAtMillis }
    SortOption.AMOUNT_DESC -> sortedWith(
        compareByDescending<Expense> { it.amountInKurus }.thenByDescending { it.createdAtMillis }
    )
    SortOption.AMOUNT_ASC -> sortedWith(
        compareBy<Expense> { it.amountInKurus }.thenByDescending { it.createdAtMillis }
    )
}
