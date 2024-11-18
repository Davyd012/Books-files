package org.examples.books_files.commons.core.database

import android.content.Context
import androidx.room.Room

fun getDatabase(context: Context): Database {
    val dbFile = context.getDatabasePath("work.db")
    return Room.databaseBuilder<Database>(
        context = context.applicationContext,
        name = dbFile.absolutePath
    )
        .build()
}