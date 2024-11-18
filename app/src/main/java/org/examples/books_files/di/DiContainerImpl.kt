package org.examples.books_files.di

import org.examples.books_files.App
import org.examples.books_files.commons.core.database.Database
import org.examples.books_files.commons.core.database.getDatabase

class DiContainerImpl : DIContainer {
    override val database: Database by lazy {
        getDatabase(App.context)
    }
}