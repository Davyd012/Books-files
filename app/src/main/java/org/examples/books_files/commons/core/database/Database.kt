package org.examples.books_files.commons.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import org.examples.books_files.commons.core.database.tape.Tape
import org.examples.books_files.commons.core.database.tape.TapeDao

@Database(
    entities = [Tape::class],
    version = 1
)
@TypeConverters(Converters::class)
abstract class Database: RoomDatabase() {

    abstract fun tapesDao(): TapeDao
}