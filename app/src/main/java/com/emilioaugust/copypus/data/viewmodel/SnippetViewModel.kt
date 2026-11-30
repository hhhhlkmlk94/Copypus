package com.emilioaugust.copypus.data.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.emilioaugust.copypus.R
import com.emilioaugust.copypus.data.database.AppDatabase
import com.emilioaugust.copypus.data.entity.SnippetEntity
import com.emilioaugust.copypus.data.repository.SnippetRepository
import com.emilioaugust.copypus.utils.LocaleHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SnippetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository =
        SnippetRepository(application.applicationContext,
            AppDatabase.Companion.getInstance(application).snippetDao()
        )

    val items = repository.observeAll().stateIn(scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())

    private val _uiEvent = MutableSharedFlow<SnippetEvent>()
    val uiEvent: SharedFlow<SnippetEvent> = _uiEvent

    private val _saveError = MutableStateFlow<String?>(null)
    val saveError: StateFlow<String?> = _saveError

    fun createSnippet(key: String, value: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val localized = LocaleHelper.withSavedLocale(getApplication())
            try {
                repository.create(key = key, value = value)
                _saveError.value = null
                _uiEvent.emit(SnippetEvent.Saved)
                onSuccess()
            } catch (e: IllegalArgumentException) {
                _saveError.value = e.message ?: localized.getString(R.string.invalid_key)
            } catch (e: IllegalStateException) {
                _saveError.value = e.message ?: localized.getString(R.string.snippet_already_exists)
            } catch (e: Exception) {
                _saveError.value = localized.getString(
                    R.string.save_failed,
                    e.message ?: localized.getString(R.string.unknown_error)
                )
                Log.e("SnippetVM", "createSnippet failed", e)
            }
        }
    }

    fun deleteSnippet(snippet: SnippetEntity) {
        viewModelScope.launch {
            repository.delete(snippet)
        }
    }

    fun updateSnippet(
        item: SnippetEntity,
        newKey: String,
        newValue: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val localized = LocaleHelper.withSavedLocale(getApplication())
            try {
                repository.updateSnippet(
                    id = item.id,
                    newKey = newKey,
                    newValue = newValue
                )
                _saveError.value = null
                onSuccess()
            } catch (e: IllegalArgumentException) {
                _saveError.value = e.message ?: localized.getString(R.string.invalid_key)
            } catch (e: IllegalStateException) {
                _saveError.value = e.message ?: localized.getString(R.string.snippet_already_exists)
            } catch (e: android.database.sqlite.SQLiteConstraintException) {
                _saveError.value = localized.getString(R.string.snippet_already_exists)
            } catch (e: Exception) {
                _saveError.value = localized.getString(
                    R.string.update_failed,
                    e.message ?: localized.getString(R.string.unknown_error)
                )
                Log.e("SnippetVM", "updateSnippet failed", e)
            }
        }
    }

    fun clearError() { _saveError.value = null }

    fun clearAll() {
        viewModelScope.launch { repository.clearAll() }
    }

    sealed interface SnippetEvent {
        data object Saved : SnippetEvent
    }
}