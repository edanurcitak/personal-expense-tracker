package com.turkcell.app.domain.model

/**
 * Harcama kategorileri.
 *
 * [displayName] kullanıcıya gösterilen Türkçe etikettir. İlk sürümde yalnızca
 * Türkçe desteklendiği için etiket domain katmanında tutulmaktadır.
 */
enum class ExpenseCategory(val displayName: String) {
    FOOD("Yemek"),
    TRANSPORT("Ulaşım"),
    BILLS("Fatura"),
    SHOPPING("Alışveriş"),
    ENTERTAINMENT("Eğlence"),
    HEALTH("Sağlık"),
    OTHER("Diğer"),
}
