package org.examples.books_files.commons.core.database.tape

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TapeDao {

    @Upsert
    suspend fun upsert(tape: Tape)

    @Delete
    suspend fun delete(tape: Tape)

    @Query("SELECT * FROM tape")
    fun getAllTapes(): Flow<List<Tape>>

    @Query("SELECT EXISTS(SELECT 1 FROM tape WHERE name = :name)")
    suspend fun doesTapeExist(name: String): Boolean
}