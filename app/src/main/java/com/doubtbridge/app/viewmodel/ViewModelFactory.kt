package com.doubtbridge.app.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.doubtbridge.app.DoubtBridgeApplication
import com.doubtbridge.app.di.AppContainer

/**
 * One factory for the whole app.
 *
 * Usage from Compose: `viewModel(factory = DoubtBridgeViewModelFactory)`.
 * [ChatViewModel] additionally receives a [androidx.lifecycle.SavedStateHandle] so it can read
 * the `partnerId` navigation argument automatically.
 */
val DoubtBridgeViewModelFactory = viewModelFactory {

    initializer {
        val container = container()
        AuthViewModel(
            userRepository = container.userRepository,
            userPreferences = container.userPreferences,
            attachmentStore = container.attachmentStore
        )
    }

    initializer {
        val container = container()
        ChatViewModel(
            doubtRepository = container.doubtRepository,
            userRepository = container.userRepository,
            userPreferences = container.userPreferences,
            attachmentStore = container.attachmentStore,
            savedStateHandle = createSavedStateHandle()
        )
    }

    initializer {
        val container = container()
        ChatListViewModel(
            doubtRepository = container.doubtRepository,
            userRepository = container.userRepository,
            userPreferences = container.userPreferences
        )
    }

    initializer {
        val container = container()
        DocumentViewModel(
            documentRepository = container.documentRepository,
            userPreferences = container.userPreferences
        )
    }

    initializer {
        val container = container()
        SettingsViewModel(
            database = container.database,
            userRepository = container.userRepository,
            doubtRepository = container.doubtRepository,
            documentRepository = container.documentRepository,
            attachmentStore = container.attachmentStore,
            userPreferences = container.userPreferences
        )
    }

    initializer {
        val container = container()
        ChatbotViewModel()
    }

    initializer {
        FacultyCrudViewModel(
            userRepository = container().userRepository
        )
    }

    initializer {
        val c = container()
        RoleDashboardViewModel(
            doubtRepository = c.doubtRepository,
            userRepository = c.userRepository,
            userPreferences = c.userPreferences
        )
    }
}

/** Convenience accessor for the app container inside a factory initializer. */
private fun CreationExtras.container(): AppContainer =
    (this[APPLICATION_KEY] as? DoubtBridgeApplication)?.container
        ?: DoubtBridgeApplication.instance.container
