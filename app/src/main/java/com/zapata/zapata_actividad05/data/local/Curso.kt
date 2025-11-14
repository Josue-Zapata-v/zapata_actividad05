package com.zapata.zapata_actividad05.data.local


import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "curso",
    indices = [Index(value = ["codigoCurso"], unique = true)]
)
data class Curso(
    @PrimaryKey(autoGenerate = true) val idCurso: Int = 0,
    val nombreCurso: String,
    val creditos: Int,
    val docente: String?,
    val horasSemanales: Int?,
    val ciclo: String?,
    val codigoCurso: String
)

