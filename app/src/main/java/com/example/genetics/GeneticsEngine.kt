package com.example.genetics

import com.example.data.model.CoatColor
import com.example.data.model.DogParent
import com.example.data.model.DogSize
import com.example.data.model.DogTemperament
import com.example.data.model.EarType
import com.example.data.model.FurTexture
import com.example.data.model.Genotype
import com.example.data.model.Offspring
import com.example.data.model.PhenotypeProbabilityDashboardData
import com.example.data.model.PunnettSquareItem
import com.example.data.model.TraitProbability
import kotlin.random.Random

object GeneticsEngine {

    /**
     * Simulate cross-breeding mother and father dogs using Mendelian genetics with optional mutation probability.
     */
    fun breed(
        mother: DogParent,
        father: DogParent,
        puppyName: String = "",
        imageUri: String = "",
        mutationRatePercent: Float = 5.0f
    ): Offspring {
        val childGenotype = combineGenotypes(mother.genotype, father.genotype)

        var coatColor = determineCoatColor(childGenotype)
        var earType = determineEarType(childGenotype)
        var furTexture = determineFurTexture(childGenotype)
        var size = determineSize(childGenotype)
        var temperament = determineTemperament(childGenotype)

        // Roll for Genetic Mutation
        val mutation = rollForMutation(mutationRatePercent)

        if (mutation != null && mutation.isMutated) {
            when (mutation.specialEffectTag) {
                "ALBINO" -> coatColor = CoatColor.WHITE
                "GOLDEN_MERLE" -> coatColor = CoatColor.MERLE
                "ISABELLA" -> coatColor = CoatColor.FAWN
                "SLATE_BLUE" -> coatColor = CoatColor.BLACK
                "GIANT" -> size = DogSize.LARGE
                "FLUFFY_MANE" -> furTexture = FurTexture.FLUFFY
            }
        }

        val childGen = maxOf(mother.generation, father.generation) + 1
        val breedMixName = calculateBreedMix(mother.breedName, father.breedName)
        val generatedName = if (puppyName.isNotBlank()) puppyName else generatePuppyName(mother.breedName, father.breedName)
        var description = "[F$childGen 세대 (Mother F${mother.generation} x Father F${father.generation})]\n" +
                generateTraitDescription(mother, father, childGenotype, coatColor, earType, furTexture, size, temperament)

        if (mutation != null && mutation.isMutated) {
            description += "\n\n🧬 [특이 유전자 돌연변이 발생! - ${mutation.name}]\n${mutation.description}"
        }

        return Offspring(
            name = generatedName,
            motherId = mother.id,
            motherName = mother.name,
            motherBreed = mother.breedName,
            fatherId = father.id,
            fatherName = father.name,
            fatherBreed = father.breedName,
            breedMix = breedMixName,
            genotype = childGenotype,
            coatColor = coatColor,
            earType = earType,
            furTexture = furTexture,
            size = size,
            temperament = temperament,
            traitsDescription = description,
            photoUri = imageUri,
            mutation = mutation,
            generation = childGen
        )
    }

    /**
     * Rolls a random check against mutationRatePercent (0.0 to 100.0)
     */
    fun rollForMutation(mutationRatePercent: Float): com.example.data.model.GeneticMutation? {
        if (mutationRatePercent <= 0f) return null
        val roll = Random.nextFloat() * 100f
        if (roll < mutationRatePercent) {
            val rareRoll = Random.nextInt(100)
            return when {
                rareRoll < 15 -> com.example.data.model.GeneticMutation(
                    isMutated = true,
                    name = "신비로운 앨비노(Albino) 백설 돌연변이",
                    rarity = com.example.data.model.MutationRarity.LEGENDARY,
                    description = "티로시나아제 유전자 자가 돌연변이로 멜라닌 색소가 결핍되어 맑은 순백색 피복과 루비빛 안구를 형성합니다.",
                    affectedTraitName = "순백 앨비노 모색",
                    colorFilterHex = 0xFFFFFFFF,
                    specialEffectTag = "ALBINO"
                )
                rareRoll < 35 -> com.example.data.model.GeneticMutation(
                    isMutated = true,
                    name = "황금빛 엠버 루미너스 머늘 (Amber Merle)",
                    rarity = com.example.data.model.MutationRarity.LEGENDARY,
                    description = "Merle 유전자 복제 전위 현상으로 호박색 점박이 무늬가 황금빛으로 은은하게 발광하는 희귀 개체입니다.",
                    affectedTraitName = "황금 엠버 머늘 무늬",
                    colorFilterHex = 0xFFFFD700,
                    specialEffectTag = "GOLDEN_MERLE"
                )
                rareRoll < 60 -> com.example.data.model.GeneticMutation(
                    isMutated = true,
                    name = "은빛 이사벨라 라일락(Isabella Lilac) 희귀 모색",
                    rarity = com.example.data.model.MutationRarity.EPIC,
                    description = "d/d 희석 유전자 변형의 상호작용으로 오묘하고 세련된 라일락 은빛 모색을 띱니다.",
                    affectedTraitName = "이사벨라 라일락 피복",
                    colorFilterHex = 0xFFC8A2C8,
                    specialEffectTag = "ISABELLA"
                )
                rareRoll < 80 -> com.example.data.model.GeneticMutation(
                    isMutated = true,
                    name = "양안 오드아이 & 파스텔 스팟 (Heterochromia)",
                    rarity = com.example.data.model.MutationRarity.EPIC,
                    description = "홍채 색소 변이로 양쪽 눈의 색이 서로 다르고 (블루 & 엠버) 모피에 오묘한 파스텔 얼룩이 나타납니다.",
                    affectedTraitName = "양안 오드아이 (Blue & Amber)",
                    colorFilterHex = 0xFF00ECE1,
                    specialEffectTag = "ODDEYE"
                )
                rareRoll < 90 -> com.example.data.model.GeneticMutation(
                    isMutated = true,
                    name = "실버 슬레이트 블루(Slate Blue) 모색",
                    rarity = com.example.data.model.MutationRarity.RARE,
                    description = "MLPH 유전자 변이로 짙은 흑색 피복이 신비로운 은빛 푸른 청회색으로 희석 변형되었습니다.",
                    affectedTraitName = "실버 슬레이트 모색",
                    colorFilterHex = 0xFF708090,
                    specialEffectTag = "SLATE_BLUE"
                )
                else -> com.example.data.model.GeneticMutation(
                    isMutated = true,
                    name = "자이언트 타이탄(Titan) 골격 변이",
                    rarity = com.example.data.model.MutationRarity.RARE,
                    description = "마이오스타틴 억제 유전자 돌연변이로 일반 개체보다 월등히 다부지고 당당한 초대형 골격을 지닙니다.",
                    affectedTraitName = "초대형 타이탄 골격",
                    colorFilterHex = 0xFFFF5722,
                    specialEffectTag = "GIANT"
                )
            }
        }
        return null
    }

    /**
     * Combines alleles from mother and father randomly (1 allele from each parent for each gene locus).
     */
    fun combineGenotypes(mother: Genotype, father: Genotype): Genotype {
        return Genotype(
            agouti = inheritLocus(mother.agouti, father.agouti),
            blackBrown = inheritLocus(mother.blackBrown, father.blackBrown),
            extension = inheritLocus(mother.extension, father.extension),
            merle = inheritLocus(mother.merle, father.merle),
            earGene = inheritLocus(mother.earGene, father.earGene),
            furGene = inheritLocus(mother.furGene, father.furGene),
            sizeGene = inheritLocus(mother.sizeGene, father.sizeGene),
            temperamentGene = inheritLocus(mother.temperamentGene, father.temperamentGene)
        )
    }

    fun determineTemperament(genotype: Genotype): DogTemperament {
        val tp = genotype.temperamentGene
        return when {
            tp == "Tp/Tp" -> DogTemperament.FRIENDLY
            tp.contains("Tp") -> DogTemperament.PLAYFUL
            tp == "tp/tp" -> DogTemperament.LOYAL
            else -> DogTemperament.INTELLIGENT
        }
    }

    private fun inheritLocus(motherLocus: String, fatherLocus: String): String {
        val mAlleles = motherLocus.split("/")
        val fAlleles = fatherLocus.split("/")

        val mPicked = mAlleles[Random.nextInt(mAlleles.size)]
        val fPicked = fAlleles[Random.nextInt(fAlleles.size)]

        // Sort for consistent notation (uppercase/dominant first)
        val combined = listOf(mPicked, fPicked).sortedWith(Comparator { a, b ->
            when {
                a.contains(Regex("[A-Z]")) && !b.contains(Regex("[A-Z]")) -> -1
                !a.contains(Regex("[A-Z]")) && b.contains(Regex("[A-Z]")) -> 1
                else -> a.compareTo(b)
            }
        })
        return "${combined[0]}/${combined[1]}"
    }

    fun determineCoatColor(genotype: Genotype): CoatColor {
        val ext = genotype.extension
        val bb = genotype.blackBrown
        val merle = genotype.merle

        // e/e homozygous recessive extension -> overrides to Golden / Fawn
        if (ext == "e/e") {
            return if (genotype.sizeGene.contains("s")) CoatColor.FAWN else CoatColor.GOLDEN
        }

        // Merle check (M/m or M/M)
        if (merle.contains("M")) {
            return CoatColor.MERLE
        }

        // Agouti / Black-Brown check
        if (genotype.agouti == "at/at") {
            return if (bb.contains("B")) CoatColor.BLACK_AND_TAN else CoatColor.TRI_COLOR
        }

        return when {
            bb.contains("B") -> CoatColor.BLACK
            bb == "b/b" -> CoatColor.BROWN
            else -> CoatColor.GOLDEN
        }
    }

    fun determineEarType(genotype: Genotype): EarType {
        val ear = genotype.earGene
        return when {
            ear == "Ep/Ep" -> EarType.POINTY
            ear.contains("Ep") -> EarType.HALF_FLOPPY
            ear == "ef/ef" -> EarType.FLOPPY
            else -> EarType.ROSE
        }
    }

    fun determineFurTexture(genotype: Genotype): FurTexture {
        val fur = genotype.furGene
        return when {
            fur == "Cu/Cu" -> FurTexture.CURLY
            fur.contains("Cu") -> FurTexture.WAVY
            fur == "cu/cu" -> FurTexture.STRAIGHT
            else -> FurTexture.FLUFFY
        }
    }

    fun determineSize(genotype: Genotype): DogSize {
        val size = genotype.sizeGene
        return when {
            size == "S/S" -> DogSize.LARGE
            size.contains("S") && size.contains("s") -> DogSize.MEDIUM
            else -> DogSize.SMALL
        }
    }

    fun calculateBreedMix(mBreed: String, fBreed: String): String {
        return if (mBreed == fBreed) {
            "순종 $mBreed (100%)"
        } else {
            val hybridName = getHybridBreedNickname(mBreed, fBreed)
            "$mBreed (50%) + $fBreed (50%) [$hybridName]"
        }
    }

    private fun getHybridBreedNickname(mBreed: String, fBreed: String): String {
        val cleanM = mBreed.replace(Regex("\\s*\\(.*\\)"), "").trim()
        val cleanF = fBreed.replace(Regex("\\s*\\(.*\\)"), "").trim()
        val breeds = setOf(cleanM, cleanF)

        return when {
            breeds.any { it.contains("골든") } && breeds.any { it.contains("푸들") } -> "골든두들 (Goldendoodle)"
            breeds.any { it.contains("허스키") } && breeds.any { it.contains("포메라니안") } -> "폼스키 (Pomsky)"
            breeds.any { it.contains("말티즈") } && breeds.any { it.contains("푸들") } -> "말티푸 (Maltipoo)"
            breeds.any { it.contains("비숑") } && breeds.any { it.contains("푸들") } -> "푸숑 (Poochon)"
            breeds.any { it.contains("말티즈") } && breeds.any { it.contains("비숑") } -> "말티숑 (Maltichon)"
            breeds.any { it.contains("포메라니안") } && breeds.any { it.contains("말티즈") } -> "말티폼 (Maltipom)"
            breeds.any { it.contains("닥스훈트") } && breeds.any { it.contains("코기") } -> "코기훈트 (Corgi-Doxie)"
            breeds.any { it.contains("닥스훈트") } && breeds.any { it.contains("푸들") } -> "닥스푸 (Doxiepoo)"
            breeds.any { it.contains("비글") } && breeds.any { it.contains("푸들") } -> "푸글 (Poogle)"
            breeds.any { it.contains("보더") } && breeds.any { it.contains("푸들") } -> "보더두들 (Bordoodle)"
            breeds.any { it.contains("진돗개") } && breeds.any { it.contains("시바견") } -> "진도시바 (Jindo-Shiba)"
            breeds.any { it.contains("진돗개") } && breeds.any { it.contains("허스키") } -> "진도스키 (Jindo-Husky)"
            breeds.any { it.contains("프렌치") } && breeds.any { it.contains("퍼그") } -> "프렌치 퍼그 (Frug)"
            else -> "${cleanM.take(2)}${cleanF.take(2)} 믹스"
        }
    }

    fun generatePuppyName(mBreed: String, fBreed: String): String {
        val prefixes = listOf("루이", "코코", "보리", "초코", "두부", "까미", "모찌", "체리", "해피", "콩이", "라떼", "구름")
        val suffix = listOf("야", "이", "강아지", "퍼피")
        val randomName = prefixes.random()
        return "$randomName (${getHybridBreedNickname(mBreed, fBreed).take(6)})"
    }

    fun generateTraitDescription(
        mother: DogParent,
        father: DogParent,
        childGeno: Genotype,
        color: CoatColor,
        ear: EarType,
        fur: FurTexture,
        size: DogSize,
        temperament: DogTemperament = DogTemperament.FRIENDLY
    ): String {
        val colorDesc = "모색: 엄마(${mother.coatColor.displayNameKr})와 아빠(${father.coatColor.displayNameKr})의 유전 조합으로 ${color.displayNameKr} 모색을 물려받았습니다."
        val earDesc = "귀 형태: 유전자 ${childGeno.earGene}에 의해 ${ear.displayNameKr} 형태를 가집니다."
        val furDesc = "털 질감: ${fur.displayNameKr} 특성을 나타냅니다."
        val sizeDesc = "체구: ${size.displayNameKr} 체급으로 성장할 확률이 높습니다."
        val tempDesc = "성격/기질: ${temperament.emoji} ${temperament.displayNameKr} (${temperament.description})"

        return "$colorDesc\n$earDesc\n$furDesc\n$sizeDesc\n$tempDesc"
    }

    fun generatePunnettSquare(motherGeno: Genotype, fatherGeno: Genotype): List<PunnettSquareItem> {
        val list = mutableListOf<PunnettSquareItem>()

        // 1. Coat Color / Extension Locus
        list.add(
            PunnettSquareItem(
                traitName = "모색 유전자 (Extension Locus E/e)",
                motherAlleles = motherGeno.extension,
                fatherAlleles = fatherGeno.extension,
                resultingGenotype = inheritLocus(motherGeno.extension, fatherGeno.extension),
                phenotypeDescription = "E=멜라닌 발현, e=열성 골든/레드 모색",
                probabilityPercent = 25
            )
        )

        // 2. Black/Brown Locus
        list.add(
            PunnettSquareItem(
                traitName = "피그먼트 색상 (Black B / Brown b)",
                motherAlleles = motherGeno.blackBrown,
                fatherAlleles = fatherGeno.blackBrown,
                resultingGenotype = inheritLocus(motherGeno.blackBrown, fatherGeno.blackBrown),
                phenotypeDescription = "B=블랙 피그먼트(우성), b=초콜릿/브라운(열성)",
                probabilityPercent = 50
            )
        )

        // 3. Ear Type Locus
        list.add(
            PunnettSquareItem(
                traitName = "귀 모양 (Pointy Ep / Floppy ef)",
                motherAlleles = motherGeno.earGene,
                fatherAlleles = fatherGeno.earGene,
                resultingGenotype = inheritLocus(motherGeno.earGene, fatherGeno.earGene),
                phenotypeDescription = "Ep=섰는 귀(우성), ef=늘어진 귀(열성)",
                probabilityPercent = 50
            )
        )

        // 4. Fur Texture
        list.add(
            PunnettSquareItem(
                traitName = "털 형태 (Curly Cu / Straight cu)",
                motherAlleles = motherGeno.furGene,
                fatherAlleles = fatherGeno.furGene,
                resultingGenotype = inheritLocus(motherGeno.furGene, fatherGeno.furGene),
                phenotypeDescription = "Cu=곱슬/웨이브(우성), cu=직모(열성)",
                probabilityPercent = 50
            )
        )

        // 5. Size
        list.add(
            PunnettSquareItem(
                traitName = "체구 유전자 (Size S / s)",
                motherAlleles = motherGeno.sizeGene,
                fatherAlleles = fatherGeno.sizeGene,
                resultingGenotype = inheritLocus(motherGeno.sizeGene, fatherGeno.sizeGene),
                phenotypeDescription = "S=대형 체구(우성), s=소형 체형(열성)",
                probabilityPercent = 25
            )
        )

        // 6. Temperament
        list.add(
            PunnettSquareItem(
                traitName = "성격/기질 유전자 (Temperament Tp / tp)",
                motherAlleles = motherGeno.temperamentGene,
                fatherAlleles = fatherGeno.temperamentGene,
                resultingGenotype = inheritLocus(motherGeno.temperamentGene, fatherGeno.temperamentGene),
                phenotypeDescription = "Tp=친근/활발(우성), tp=충직/신중(열성)",
                probabilityPercent = 50
            )
        )

        return list
    }

    /**
     * Calculates exact Mendelian phenotype probability distributions for offspring based on mother and father genotypes.
     */
    fun calculatePhenotypeProbabilities(motherGeno: Genotype, fatherGeno: Genotype): PhenotypeProbabilityDashboardData {
        // Helper to format/sort locus string
        fun sortLocus(a: String, b: String): String {
            val sorted = listOf(a, b).sortedWith(Comparator { x, y ->
                when {
                    x.contains(Regex("[A-Z]")) && !y.contains(Regex("[A-Z]")) -> -1
                    !x.contains(Regex("[A-Z]")) && y.contains(Regex("[A-Z]")) -> 1
                    else -> x.compareTo(y)
                }
            })
            return "${sorted[0]}/${sorted[1]}"
        }

        // 1. EarType (4 combinations)
        val mEar = motherGeno.earGene.split("/")
        val fEar = fatherGeno.earGene.split("/")
        val earOutcomes = mutableListOf<Genotype>()
        for (m in mEar) {
            for (f in fEar) {
                earOutcomes.add(motherGeno.copy(earGene = sortLocus(m, f)))
            }
        }
        val earCounts = earOutcomes.groupingBy { determineEarType(it) }.eachCount()
        val earTotal = earOutcomes.size.toFloat()
        val earProbs = earCounts.map { (type, count) ->
            TraitProbability(
                phenotype = type,
                probabilityPercent = (count / earTotal) * 100f,
                ratioFraction = "$count/${earOutcomes.size}",
                genotypeExamples = earOutcomes.filter { determineEarType(it) == type }.map { it.earGene }.distinct()
            )
        }.sortedByDescending { it.probabilityPercent }

        // 2. FurTexture (4 combinations)
        val mFur = motherGeno.furGene.split("/")
        val fFur = fatherGeno.furGene.split("/")
        val furOutcomes = mutableListOf<Genotype>()
        for (m in mFur) {
            for (f in fFur) {
                furOutcomes.add(motherGeno.copy(furGene = sortLocus(m, f)))
            }
        }
        val furCounts = furOutcomes.groupingBy { determineFurTexture(it) }.eachCount()
        val furTotal = furOutcomes.size.toFloat()
        val furProbs = furCounts.map { (type, count) ->
            TraitProbability(
                phenotype = type,
                probabilityPercent = (count / furTotal) * 100f,
                ratioFraction = "$count/${furOutcomes.size}",
                genotypeExamples = furOutcomes.filter { determineFurTexture(it) == type }.map { it.furGene }.distinct()
            )
        }.sortedByDescending { it.probabilityPercent }

        // 3. DogSize (4 combinations)
        val mSize = motherGeno.sizeGene.split("/")
        val fSize = fatherGeno.sizeGene.split("/")
        val sizeOutcomes = mutableListOf<Genotype>()
        for (m in mSize) {
            for (f in fSize) {
                sizeOutcomes.add(motherGeno.copy(sizeGene = sortLocus(m, f)))
            }
        }
        val sizeCounts = sizeOutcomes.groupingBy { determineSize(it) }.eachCount()
        val sizeTotal = sizeOutcomes.size.toFloat()
        val sizeProbs = sizeCounts.map { (type, count) ->
            TraitProbability(
                phenotype = type,
                probabilityPercent = (count / sizeTotal) * 100f,
                ratioFraction = "$count/${sizeOutcomes.size}",
                genotypeExamples = sizeOutcomes.filter { determineSize(it) == type }.map { it.sizeGene }.distinct()
            )
        }.sortedByDescending { it.probabilityPercent }

        // 4. Temperament (4 combinations)
        val mTemp = motherGeno.temperamentGene.split("/")
        val fTemp = fatherGeno.temperamentGene.split("/")
        val tempOutcomes = mutableListOf<Genotype>()
        for (m in mTemp) {
            for (f in fTemp) {
                tempOutcomes.add(motherGeno.copy(temperamentGene = sortLocus(m, f)))
            }
        }
        val tempCounts = tempOutcomes.groupingBy { determineTemperament(it) }.eachCount()
        val tempTotal = tempOutcomes.size.toFloat()
        val tempProbs = tempCounts.map { (type, count) ->
            TraitProbability(
                phenotype = type,
                probabilityPercent = (count / tempTotal) * 100f,
                ratioFraction = "$count/${tempOutcomes.size}",
                genotypeExamples = tempOutcomes.filter { determineTemperament(it) == type }.map { it.temperamentGene }.distinct()
            )
        }.sortedByDescending { it.probabilityPercent }

        // 5. CoatColor (Combinations of extension, blackBrown, merle, agouti, sizeGene)
        val mExt = motherGeno.extension.split("/")
        val fExt = fatherGeno.extension.split("/")
        val mBB = motherGeno.blackBrown.split("/")
        val fBB = fatherGeno.blackBrown.split("/")
        val mMer = motherGeno.merle.split("/")
        val fMer = fatherGeno.merle.split("/")
        val mAgo = motherGeno.agouti.split("/")
        val fAgo = fatherGeno.agouti.split("/")

        val colorOutcomes = mutableListOf<Genotype>()
        for (extM in mExt) for (extF in fExt) {
            val extComb = sortLocus(extM, extF)
            for (bbM in mBB) for (bbF in fBB) {
                val bbComb = sortLocus(bbM, bbF)
                for (merM in mMer) for (merF in fMer) {
                    val merComb = sortLocus(merM, merF)
                    for (agoM in mAgo) for (agoF in fAgo) {
                        val agoComb = sortLocus(agoM, agoF)
                        for (szM in mSize) for (szF in fSize) {
                            val szComb = sortLocus(szM, szF)
                            colorOutcomes.add(
                                Genotype(
                                    agouti = agoComb,
                                    blackBrown = bbComb,
                                    extension = extComb,
                                    merle = merComb,
                                    earGene = "ef/ef",
                                    furGene = "cu/cu",
                                    sizeGene = szComb
                                )
                            )
                        }
                    }
                }
            }
        }

        val colorCounts = colorOutcomes.groupingBy { determineCoatColor(it) }.eachCount()
        val colorTotal = colorOutcomes.size.toFloat()
        val colorProbs = colorCounts.map { (color, count) ->
            TraitProbability(
                phenotype = color,
                probabilityPercent = (count / colorTotal) * 100f,
                ratioFraction = "$count/${colorOutcomes.size}",
                genotypeExamples = colorOutcomes.filter { determineCoatColor(it) == color }
                    .map { "Ext:${it.extension} B:${it.blackBrown}" }.distinct().take(3)
            )
        }.sortedByDescending { it.probabilityPercent }

        return PhenotypeProbabilityDashboardData(
            coatColorProbabilities = colorProbs,
            earTypeProbabilities = earProbs,
            furTextureProbabilities = furProbs,
            sizeProbabilities = sizeProbs,
            temperamentProbabilities = tempProbs
        )
    }
}

