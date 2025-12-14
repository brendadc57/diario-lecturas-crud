package com.example.diario_lecturas_crud.viewmodels

sealed class Event {

    data class SetBookTitle(val value: String) : Event()
    data class SetAuthorName(val value: String) : Event()
    data class SetRating(val value: Int) : Event()
    data class SetText(val value: String) : Event()
    object OpenDialog : Event()
    object CloseDialog : Event()
    object SaveEntry : Event()
    data class ReadEntry(val id: Int) : Event()
    data class EditEntry(val entryId: Int) : Event()
    data class DeleteEntry(val entryId: Int) : Event()
}

sealed class UiEvent {
    data class ShowSnackbar(val message: String) : UiEvent()
}

