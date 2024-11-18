package org.examples.books_files.di

import org.examples.books_files.commons.core.database.Database

interface DIContainer {
    val database: Database
}