package com.example.diario_lecturas_crud.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.diario_lecturas_crud.db.models.Entry
import com.example.diario_lecturas_crud.repository.DiaryRepository
import com.example.diario_lecturas_crud.states.DiaryState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch


class DiaryViewModel(
    private val repository: DiaryRepository
) : ViewModel() {

    private val _state = MutableLiveData(DiaryState())
    val state: LiveData<DiaryState> = _state

    val entries: LiveData<List<Entry>> = repository.all()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    fun onEvent(event: Event) {
        when (event) {

            is Event.SetBookTitle -> updateState { copy(bookTitle = event.value) }
            is Event.SetAuthorName -> updateState { copy(authorName = event.value) }
            is Event.SetText -> updateState { copy(text = event.value) }
            is Event.SetRating -> {
                val safeRating = event.value.coerceIn(1, 5)
                updateState { copy(rating = safeRating) }
            }

            Event.OpenDialog -> updateState { copy(showDialog = true) }
            Event.CloseDialog -> clearForm()

            Event.SaveEntry -> saveEntry()

            is Event.ReadEntry -> {
                loadEntry(event.id)
                updateState {
                    copy(
                        showDialog = true,
                        readOnly = true
                    )
                }
            }
            is Event.EditEntry -> {
                loadEntry(event.entryId)
                updateState {
                    copy(
                        showDialog = true,
                        readOnly = false
                    )
                }
            }
            is Event.DeleteEntry -> deleteEntry(event.entryId)

        }
    }


    private fun saveEntry() {
        val current = _state.value ?: return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val entry = Entry(
                    id = current.editingEntryId,
                    bookTitle = current.bookTitle,
                    authorName = current.authorName,
                    rating = current.rating,
                    text = current.text,
                    timestamp = System.currentTimeMillis()
                )

                if (current.editingEntryId == null) {
                    repository.insert(entry)
                    _uiEvent.emit(UiEvent.ShowSnackbar("Entrada guardada"))
                } else {
                    repository.update(entry)
                    _uiEvent.emit(UiEvent.ShowSnackbar("Entrada actualizada"))
                }

                clearForm()

            } catch (e: Exception) {
                _uiEvent.emit(
                    UiEvent.ShowSnackbar("Error al guardar la entrada")
                )
            }
        }
    }

    private fun loadEntry(entryId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val entry = repository.findById(entryId)

            _state.postValue(
                _state.value?.copy(
                    bookTitle = entry.bookTitle,
                    authorName = entry.authorName,
                    rating = entry.rating,
                    text = entry.text,
                    editingEntryId = entry.id,
                    showDialog = true
                )
            )
        }
    }

    private fun deleteEntry(entryId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.delete(entryId)
            _uiEvent.emit(UiEvent.ShowSnackbar("Entrada eliminada"))
        }
    }

    private fun clearForm() {
        _state.postValue(DiaryState())
    }

    private fun updateState(update: DiaryState.() -> DiaryState) {
        _state.value = _state.value?.update()
    }
}
