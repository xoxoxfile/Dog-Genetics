package com.example.data.model

import androidx.annotation.DrawableRes

enum class Gender {
    MOTHER, FATHER
}

enum class CoatColor(val displayNameKr: String, val displayNameEn: String, val hexColor: Long) {
    GOLDEN("골든 / 옐로우", "Golden / Yellow", 0xFFE6C280),
    BLACK("블랙", "Black", 0xFF2B2B2B),
    BLACK_AND_TAN("블랙 앤 탄", "Black & Tan", 0xFF8B4513),
    BROWN("초콜릿 / 브라운", "Chocolate / Brown", 0xFF5C3A21),
    FAWN("파운 / 베이지", "Fawn / Beige", 0xFFD8B58A),
    WHITE("화이트 / 크림", "White / Cream", 0xFFF5F5F0),
    MERLE("머늘 (얼룩)", "Merle Pattern", 0xFF8C93A0),
    TRI_COLOR("트라이 컬러", "Tri-Color", 0xFF4A3E38)
}

enum class EarType(val displayNameKr: String, val displayNameEn: String) {
    FLOPPY("늘어진 귀 (Floppy)", "Floppy Ears"),
    POINTY("뾰족한 섰는 귀 (Pointy)", "Pointy Ears"),
    HALF_FLOPPY("반쯤 접힌 귀 (Semi-Erect)", "Semi-Erect Ears"),
    ROSE("장미 귀 (Rose Ears)", "Rose Ears")
}

enum class FurTexture(val displayNameKr: String, val displayNameEn: String) {
    STRAIGHT("직모 (Straight)", "Straight Fur"),
    CURLY("곱슬모 (Curly)", "Curly Fur"),
    WAVY("웨이브모 (Wavy)", "Wavy Fur"),
    FLUFFY("풍성한 이중모 (Fluffy Double)", "Fluffy Fur")
}

enum class DogSize(val displayNameKr: String, val displayNameEn: String) {
    SMALL("소형견 (Small)", "Small"),
    MEDIUM("중형견 (Medium)", "Medium"),
    LARGE("대형견 (Large)", "Large")
}

enum class DogTemperament(val displayNameKr: String, val displayNameEn: String, val emoji: String, val description: String) {
    FRIENDLY("온순 & 친화적", "Friendly & Gentle", "😊", "사람과 타 동물에게 우호적이고 따뜻한 성격"),
    LOYAL("충직 & 용맹함", "Loyal & Courageous", "🛡️", "주인에게 강한 충성심과 높은 경계심을 바치는 성격"),
    PLAYFUL("활발 & 명랑함", "Playful & Energetic", "🎾", "에너지가 가득하고 놀이를 좋아하는 활달한 성격"),
    INTELLIGENT("영리 & 침착함", "Intelligent & Calm", "🧠", "상황 판단이 빠르고 지능이 높은 똑똑한 성격"),
    AFFECTIONATE("애교 만점 & 사랑스러움", "Affectionate", "💕", "주인 품을 좋아하고 사랑스러움을 발산하는 성격"),
    ALERT("경계 & 당당함", "Alert & Watchful", "⚡", "주변에 민감하고 자신감 넘치는 당당한 성격")
}

data class Genotype(
    val agouti: String = "Ay/Ay",       // Pattern (Ay: Sable/Yellow, at: Tan points)
    val blackBrown: String = "B/B",     // Black (B) vs Chocolate (b)
    val extension: String = "E/E",      // Extension (E: dark pigment, e: recessive red/yellow)
    val merle: String = "m/m",          // Merle (M: merle, m: non-merle)
    val earGene: String = "ef/ef",      // Ear (Ep: Pointy, ef: Floppy)
    val furGene: String = "cu/cu",      // Fur (Cu: Curly, cu: Straight)
    val sizeGene: String = "S/S",       // Size (S: Large, s: Small)
    val temperamentGene: String = "Tp/tp" // Temperament (Tp: Active/Social, tp: Calm/Loyal)
) {
    fun toSummaryString(): String {
        return "Agouti:$agouti | Color:$blackBrown | Ext:$extension | Merle:$merle | Ear:$earGene | Fur:$furGene | Size:$sizeGene | Temp:$temperamentGene"
    }
}

enum class MutationRarity(val displayNameKr: String, val badgeColorHex: Long) {
    RARE("희귀 (Rare)", 0xFF2196F3),
    EPIC("영웅 (Epic)", 0xFF9C27B0),
    LEGENDARY("전설 (Legendary)", 0xFFFF9800)
}

data class GeneticMutation(
    val isMutated: Boolean = false,
    val name: String = "",
    val rarity: MutationRarity = MutationRarity.RARE,
    val description: String = "",
    val affectedTraitName: String = "",
    val colorFilterHex: Long? = null,
    val specialEffectTag: String = ""
)

data class DogParent(
    val id: String,
    val name: String,
    val gender: Gender,
    val breedName: String,
    val coatColor: CoatColor,
    val earType: EarType,
    val furTexture: FurTexture,
    val size: DogSize,
    val temperament: DogTemperament = DogTemperament.FRIENDLY,
    val genotype: Genotype,
    val imageResName: String,
    val description: String,
    val isCustom: Boolean = false,
    val generation: Int = 1
)

data class Offspring(
    val id: Long = 0,
    val name: String,
    val motherId: String,
    val motherName: String,
    val motherBreed: String,
    val fatherId: String,
    val fatherName: String,
    val fatherBreed: String,
    val breedMix: String,
    val genotype: Genotype,
    val coatColor: CoatColor,
    val earType: EarType,
    val furTexture: FurTexture,
    val size: DogSize,
    val temperament: DogTemperament = DogTemperament.FRIENDLY,
    val traitsDescription: String,
    val photoUri: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSavedToKennel: Boolean = true,
    val mutation: GeneticMutation? = null,
    val generation: Int = 1
)

data class PunnettSquareItem(
    val traitName: String,
    val motherAlleles: String,
    val fatherAlleles: String,
    val resultingGenotype: String,
    val phenotypeDescription: String,
    val probabilityPercent: Int
)

data class TraitProbability<T>(
    val phenotype: T,
    val probabilityPercent: Float,
    val ratioFraction: String,
    val genotypeExamples: List<String>
)

data class PhenotypeProbabilityDashboardData(
    val coatColorProbabilities: List<TraitProbability<CoatColor>>,
    val earTypeProbabilities: List<TraitProbability<EarType>>,
    val furTextureProbabilities: List<TraitProbability<FurTexture>>,
    val sizeProbabilities: List<TraitProbability<DogSize>>,
    val temperamentProbabilities: List<TraitProbability<DogTemperament>> = emptyList()
)

