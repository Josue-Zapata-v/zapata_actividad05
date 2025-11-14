package com.zapata.zapata_actividad05.data.repository

import com.zapata.zapata_actividad05.data.local.Curso
import com.zapata.zapata_actividad05.data.local.CursoDao
import kotlinx.coroutines.flow.Flow

class CursoRepository(private val dao: CursoDao) {

    fun getAllFlow(): Flow<List<Curso>> = dao.getAllFlow()

    fun searchFlow(query: String): Flow<List<Curso>> = dao.searchFlow(query)

    suspend fun insert(curso: Curso): Result<Long> {
        return try {
            val id = dao.insert(curso)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun update(curso: Curso): Result<Int> {
        return try {
            val r = dao.update(curso)
            Result.success(r)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun delete(curso: Curso): Result<Int> {
        return try {
            val r = dao.delete(curso)
            Result.success(r)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun findByCodigo(codigo: String) = dao.findByCodigo(codigo)

    suspend fun findById(id: Int) = dao.findById(id)
}
