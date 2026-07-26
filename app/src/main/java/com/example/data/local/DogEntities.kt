package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "offspring_table")
data class OffspringEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val motherId: String,
    val motherName: String,
    val motherBreed: String,
    val fatherId: String,
    val fatherName: String,
    val fatherBreed: String,
    val breedMix: String,
    val agoutiGeno: String,
    val blackBrownGeno: String,
    val extensionGeno: String,
    val merleGeno: String,
    val earGeno: String,
    val furGeno: String,
    val sizeGeno: String,
    val temperamentGeno: String = "Tp/tp",
    val coatColorName: String,
    val earTypeName: String,
    val furTextureName: String,
    val sizeName: String,
    val temperamentName: String = "FRIENDLY",
    val traitsDescription: String,
    val photoUri: String,
    val timestamp: Long,
    val generation: Int = 1
)

@Entity(tableName = "custom_parents_table")
data class CustomParentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val gender: String, // "MOTHER" or "FATHER"
    val breedName: String,
    val coatColorName: String,
    val earTypeName: String,
    val furTextureName: String,
    val sizeName: String,
    val temperamentName: String = "FRIENDLY",
    val agoutiGeno: String,
    val blackBrownGeno: String,
    val extensionGeno: String,
    val merleGeno: String,
    val earGeno: String,
    val furGeno: String,
    val sizeGeno: String,
    val temperamentGeno: String = "Tp/tp",
    val imageResName: String,
    val description: String,
    val generation: Int = 1
)
