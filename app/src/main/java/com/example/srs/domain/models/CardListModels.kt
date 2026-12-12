package com.example.srs.domain.models

enum class NoteFilter(
    val label: String,
) {
    ALL("Все"),
    NEW("Новые"),
    DUE("Повторяемые"),
}

/** По какому полю сортировать список */
enum class CardSortField(
    val label: String,
) {
    TEXT("По тексту"),
    CREATED("По времени создания"),
    DUE("По времени следующего повторения"),
}

data class CardSort(
    val field: CardSortField = CardSortField.TEXT,
    val ascending: Boolean = true,
)

class CardItem(
    val note: Note,
    val card: Card,
    val cardsInNote: Int,
)

data class CardList(
    val items: List<CardItem> = emptyList(),
    val notes: Int = 0,
    val cards: Int = 0,
)
