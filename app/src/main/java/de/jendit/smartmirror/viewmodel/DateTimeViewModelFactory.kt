package de.jendit.smartmirror.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import de.jendit.smartmirror.data.settings.SettingsRepository
import de.jendit.smartmirror.data.time.TimeProvider

class DateTimeViewModelFactory(
    private val timeProvider: TimeProvider,
    private val settingsRepository: SettingsRepository? = null
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DateTimeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DateTimeViewModel(timeProvider, settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
