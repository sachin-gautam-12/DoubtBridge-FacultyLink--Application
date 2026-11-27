package com.doubtbridge.app.di

import android.content.Context
import com.doubtbridge.app.data.files.AttachmentStore
import com.doubtbridge.app.data.local.DoubtBridgeDatabase
import com.doubtbridge.app.data.preferences.UserPreferences
import com.doubtbridge.app.data.repository.DocumentRepository
import com.doubtbridge.app.data.repository.DoubtRepository
import com.doubtbridge.app.data.repository.UserRepository

/**
 * Manual dependency-injection container.
 *
 * Created once by [com.doubtbridge.app.DoubtBridgeApplication] and
 * handed to the ViewModel factory, so every ViewModel receives the same database + preferences.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: DoubtBridgeDatabase = DoubtBridgeDatabase.getInstance(appContext)

    val userPreferences: UserPreferences = UserPreferences(appContext)

    /** Copies picked files into app-private storage so they survive reboots. */
    val attachmentStore: AttachmentStore = AttachmentStore(appContext)

    val userRepository: UserRepository = UserRepository(database.userDao())

    val doubtRepository: DoubtRepository = DoubtRepository(database.doubtDao())

    val documentRepository: DocumentRepository = DocumentRepository(database.documentDao())
}