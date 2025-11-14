package com.zapata.zapata_actividad05.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CursoDao {

    @Query("SELECT * FROM curso ORDER BY nombreCurso ASC")
    fun getAllFlow(): Flow<List<Curso>>

    @Query("SELECT * FROM curso WHERE nombreCurso LIKE '%' || :query || '%' OR docente LIKE '%' || :query || '%' ORDER BY nombreCurso ASC")
    fun searchFlow(query: String): Flow<List<Curso>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(curso: Curso): Long

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun update(curso: Curso): Int

    @Delete
    suspend fun delete(curso: Curso): Int

    @Query("SELECT * FROM curso WHERE codigoCurso = :codigo LIMIT 1")
    suspend fun findByCodigo(codigo: String): Curso?

    @Query("SELECT * FROM curso WHERE idCurso = :id LIMIT 1")
    suspend fun findById(id: Int): Curso?
}
