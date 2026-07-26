package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DogDao {

    @Query("SELECT * FROM offspring_table ORDER BY timestamp DESC")
    fun getAllOffspring(): Flow<List<OffspringEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffspring(offspring: OffspringEntity): Long

    @Query("DELETE FROM offspring_table WHERE id = :id")
    suspend fun deleteOffspringById(id: Long)

    @Query("SELECT * FROM custom_parents_table")
    fun getAllCustomParents(): Flow<List<CustomParentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomParent(parent: CustomParentEntity)
}
