package org.examples.books_files.commons.core.database.tape

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Tape(
    val name: String = "",
    val verses: Int,
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)