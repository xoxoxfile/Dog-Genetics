package com.example.data.repository

import com.example.data.local.CustomParentEntity
import com.example.data.local.DogDao
import com.example.data.local.OffspringEntity
import com.example.data.model.CoatColor
import com.example.data.model.DogParent
import com.example.data.model.DogSize
import com.example.data.model.DogTemperament
import com.example.data.model.EarType
import com.example.data.model.FurTexture
import com.example.data.model.Gender
import com.example.data.model.Genotype
import com.example.data.model.Offspring
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DogRepository(private val dogDao: DogDao) {

    // Default Pre-populated Mother Dogs
    val defaultMothers = listOf(
        DogParent(
            id = "mother_golden",
            name = "골디 (Goldie)",
            gender = Gender.MOTHER,
            breedName = "골든 리트리버",
            coatColor = CoatColor.GOLDEN,
            earType = EarType.FLOPPY,
            furTexture = FurTexture.FLUFFY,
            size = DogSize.LARGE,
            temperament = DogTemperament.FRIENDLY,
            genotype = Genotype(
                agouti = "Ay/Ay",
                blackBrown = "B/B",
                extension = "e/e",
                merle = "m/m",
                earGene = "ef/ef",
                furGene = "cu/cu",
                sizeGene = "S/S",
                temperamentGene = "Tp/tp"
            ),
            imageResName = "img_dog_golden_1785024876068",
            description = "온순하고 밝은 성격의 골든 리트리버 엄마개. 풍성한 황금색 코트와 열성 e/e 유전자를 지녔습니다."
        ),
        DogParent(
            id = "mother_jindo_white",
            name = "백설이 (Baekseol)",
            gender = Gender.MOTHER,
            breedName = "진돗개 (백구)",
            coatColor = CoatColor.WHITE,
            earType = EarType.POINTY,
            furTexture = FurTexture.STRAIGHT,
            size = DogSize.MEDIUM,
            temperament = DogTemperament.LOYAL,
            genotype = Genotype(
                agouti = "Ay/Ay",
                blackBrown = "B/B",
                extension = "e/e",
                merle = "m/m",
                earGene = "Ep/Ep",
                furGene = "cu/cu",
                sizeGene = "S/s",
                temperamentGene = "tp/tp"
            ),
            imageResName = "img_dog_golden_1785024876068",
            description = "충성심 높고 우아한 백구 진돗개 엄마개. 쫑긋한 역삼각형 귀와 곧게 선 직모 유전자를 보유하고 있습니다."
        ),
        DogParent(
            id = "mother_bichon",
            name = "솜이 (Somi)",
            gender = Gender.MOTHER,
            breedName = "비숑 프리제",
            coatColor = CoatColor.WHITE,
            earType = EarType.FLOPPY,
            furTexture = FurTexture.CURLY,
            size = DogSize.SMALL,
            temperament = DogTemperament.AFFECTIONATE,
            genotype = Genotype(
                agouti = "Ay/Ay",
                blackBrown = "B/B",
                extension = "e/e",
                merle = "m/m",
                earGene = "ef/ef",
                furGene = "Cu/Cu",
                sizeGene = "s/s",
                temperamentGene = "Tp/Tp"
            ),
            imageResName = "img_dog_poodle_1785024918039",
            description = "구름처럼 몽실몽실한 헬멧 컷과 우월한 곱슬(Cu) 유전자를 가진 비숑 프리제 엄마개입니다."
        ),
        DogParent(
            id = "mother_frenchie",
            name = "코코 (Coco)",
            gender = Gender.MOTHER,
            breedName = "프렌치 불독",
            coatColor = CoatColor.FAWN,
            earType = EarType.POINTY,
            furTexture = FurTexture.STRAIGHT,
            size = DogSize.SMALL,
            temperament = DogTemperament.PLAYFUL,
            genotype = Genotype(
                agouti = "Ay/at",
                blackBrown = "B/b",
                extension = "E/E",
                merle = "m/m",
                earGene = "Ep/Ep",
                furGene = "cu/cu",
                sizeGene = "s/s",
                temperamentGene = "Tp/tp"
            ),
            imageResName = "img_dog_frenchie_1785024905079",
            description = "귀여운 파운 모색과 쫑긋 선 박쥐 귀(Ep)가 매력적인 프렌치 불독 엄마개입니다."
        ),
        DogParent(
            id = "mother_maltese",
            name = "미미 (Mimi)",
            gender = Gender.MOTHER,
            breedName = "말티즈",
            coatColor = CoatColor.WHITE,
            earType = EarType.FLOPPY,
            furTexture = FurTexture.STRAIGHT,
            size = DogSize.SMALL,
            temperament = DogTemperament.AFFECTIONATE,
            genotype = Genotype(
                agouti = "Ay/Ay",
                blackBrown = "B/B",
                extension = "e/e",
                merle = "m/m",
                earGene = "ef/ef",
                furGene = "cu/cu",
                sizeGene = "s/s",
                temperamentGene = "Tp/Tp"
            ),
            imageResName = "img_dog_poodle_1785024918039",
            description = "비단결 같은 단일 흰색 직모 털과 아담한 소형(s/s) 체형 유전자를 자랑하는 국민 강아지 말티즈입니다."
        ),
        DogParent(
            id = "mother_corgi",
            name = "보리 (Bori)",
            gender = Gender.MOTHER,
            breedName = "웰시 코기",
            coatColor = CoatColor.TRI_COLOR,
            earType = EarType.POINTY,
            furTexture = FurTexture.FLUFFY,
            size = DogSize.MEDIUM,
            temperament = DogTemperament.PLAYFUL,
            genotype = Genotype(
                agouti = "at/at",
                blackBrown = "B/B",
                extension = "E/e",
                merle = "m/m",
                earGene = "Ep/Ep",
                furGene = "cu/cu",
                sizeGene = "S/s",
                temperamentGene = "Tp/tp"
            ),
            imageResName = "img_dog_frenchie_1785024905079",
            description = "짧은 다리와 쫑긋한 귀, 트라이 컬러(at/at) 모색 유전자를 가진 웰시 코기 엄마개입니다."
        ),
        DogParent(
            id = "mother_pomeranian",
            name = "모찌 (Mocchi)",
            gender = Gender.MOTHER,
            breedName = "포메라니안",
            coatColor = CoatColor.WHITE,
            earType = EarType.POINTY,
            furTexture = FurTexture.FLUFFY,
            size = DogSize.SMALL,
            temperament = DogTemperament.ALERT,
            genotype = Genotype(
                agouti = "Ay/Ay",
                blackBrown = "b/b",
                extension = "e/e",
                merle = "m/m",
                earGene = "Ep/Ep",
                furGene = "Cu/cu",
                sizeGene = "s/s",
                temperamentGene = "Tp/Tp"
            ),
            imageResName = "img_dog_poodle_1785024918039",
            description = "솜사탕처럼 폭신한 이중모 풍성한 털을 지닌 소형 포메라니안 엄마개입니다."
        ),
        DogParent(
            id = "mother_dachshund",
            name = "초코양 (Choco)",
            gender = Gender.MOTHER,
            breedName = "닥스훈트",
            coatColor = CoatColor.BLACK_AND_TAN,
            earType = EarType.FLOPPY,
            furTexture = FurTexture.STRAIGHT,
            size = DogSize.SMALL,
            temperament = DogTemperament.PLAYFUL,
            genotype = Genotype(
                agouti = "at/at",
                blackBrown = "B/b",
                extension = "E/E",
                merle = "m/m",
                earGene = "ef/ef",
                furGene = "cu/cu",
                sizeGene = "s/s",
                temperamentGene = "Tp/tp"
            ),
            imageResName = "img_dog_black_and_tan_1785034728634",
            description = "선명한 블랙 앤 탄(Black & Tan) 포인트와 긴 허리, 큰 늘어진 귀(ef/ef) 유전자를 가진 닥스훈트 엄마개입니다."
        ),
        DogParent(
            id = "mother_blacktan_shiba",
            name = "탄이 (Tani)",
            gender = Gender.MOTHER,
            breedName = "블랙앤탄 시바견",
            coatColor = CoatColor.BLACK_AND_TAN,
            earType = EarType.POINTY,
            furTexture = FurTexture.STRAIGHT,
            size = DogSize.MEDIUM,
            temperament = DogTemperament.LOYAL,
            genotype = Genotype(
                agouti = "at/at",
                blackBrown = "B/B",
                extension = "E/E",
                merle = "m/m",
                earGene = "Ep/Ep",
                furGene = "cu/cu",
                sizeGene = "S/s",
                temperamentGene = "tp/tp"
            ),
            imageResName = "img_dog_black_and_tan_1785034728634",
            description = "매력적인 탄색 점 마킹과 쫑긋한 귀, 야무진 외모의 블랙앤탄 시바견 엄마개입니다."
        )
    )

    // Default Pre-populated Father Dogs
    val defaultFathers = listOf(
        DogParent(
            id = "father_husky",
            name = "알렉스 (Alex)",
            gender = Gender.FATHER,
            breedName = "시베리안 허스키",
            coatColor = CoatColor.BLACK,
            earType = EarType.POINTY,
            furTexture = FurTexture.FLUFFY,
            size = DogSize.LARGE,
            temperament = DogTemperament.PLAYFUL,
            genotype = Genotype(
                agouti = "at/at",
                blackBrown = "B/B",
                extension = "E/E",
                merle = "m/m",
                earGene = "Ep/Ep",
                furGene = "cu/cu",
                sizeGene = "S/S",
                temperamentGene = "Tp/Tp"
            ),
            imageResName = "img_dog_husky_1785024891815",
            description = "선명한 푸른 눈과 블랙/화이트 마스크 유전자를 지닌 용맹한 시베리안 허스키 아빠개입니다."
        ),
        DogParent(
            id = "father_poodle",
            name = "초코 (Choco)",
            gender = Gender.FATHER,
            breedName = "토이 푸들",
            coatColor = CoatColor.BROWN,
            earType = EarType.FLOPPY,
            furTexture = FurTexture.CURLY,
            size = DogSize.SMALL,
            temperament = DogTemperament.INTELLIGENT,
            genotype = Genotype(
                agouti = "Ay/Ay",
                blackBrown = "b/b",
                extension = "E/e",
                merle = "m/m",
                earGene = "ef/ef",
                furGene = "Cu/Cu",
                sizeGene = "s/s",
                temperamentGene = "Tp/tp"
            ),
            imageResName = "img_dog_poodle_1785024918039",
            description = "곱슬곱슬 우월한 컬(Cu/Cu) 유전자를 가진 브라운 토이 푸들 아빠개입니다."
        ),
        DogParent(
            id = "father_jindo_black",
            name = "장군이 (Janggun)",
            gender = Gender.FATHER,
            breedName = "진돗개 (흑구)",
            coatColor = CoatColor.BLACK,
            earType = EarType.POINTY,
            furTexture = FurTexture.STRAIGHT,
            size = DogSize.MEDIUM,
            temperament = DogTemperament.LOYAL,
            genotype = Genotype(
                agouti = "at/at",
                blackBrown = "B/B",
                extension = "E/E",
                merle = "m/m",
                earGene = "Ep/Ep",
                furGene = "cu/cu",
                sizeGene = "S/s",
                temperamentGene = "tp/tp"
            ),
            imageResName = "img_dog_husky_1785024891815",
            description = "카리스마 넘치는 흑구 모색과 늠름한 섰는 귀(Ep/Ep)를 가진 진돗개 아빠개입니다."
        ),
        DogParent(
            id = "father_beagle",
            name = "스누피 (Snoopy)",
            gender = Gender.FATHER,
            breedName = "비글",
            coatColor = CoatColor.TRI_COLOR,
            earType = EarType.FLOPPY,
            furTexture = FurTexture.STRAIGHT,
            size = DogSize.MEDIUM,
            temperament = DogTemperament.PLAYFUL,
            genotype = Genotype(
                agouti = "at/at",
                blackBrown = "B/B",
                extension = "E/E",
                merle = "m/m",
                earGene = "ef/ef",
                furGene = "cu/cu",
                sizeGene = "S/s",
                temperamentGene = "Tp/Tp"
            ),
            imageResName = "img_dog_golden_1785024876068",
            description = "3색 트라이 컬러 후각 명수! 크고 아름다운 늘어진 귀(ef/ef) 유전자를 전달하는 비글 아빠개입니다."
        ),
        DogParent(
            id = "father_border_collie",
            name = "맥스 (Max)",
            gender = Gender.FATHER,
            breedName = "보더 콜리",
            coatColor = CoatColor.BLACK,
            earType = EarType.HALF_FLOPPY,
            furTexture = FurTexture.WAVY,
            size = DogSize.MEDIUM,
            temperament = DogTemperament.INTELLIGENT,
            genotype = Genotype(
                agouti = "at/at",
                blackBrown = "B/B",
                extension = "E/E",
                merle = "m/m",
                earGene = "Ep/ef",
                furGene = "Cu/cu",
                sizeGene = "S/s",
                temperamentGene = "Tp/tp"
            ),
            imageResName = "img_dog_husky_1785024891815",
            description = "세계 최고의 명석한 지능! 반 접힌 반이형 귀(Ep/ef)와 약간의 컬 유전자를 가진 보더 콜리입니다."
        ),
        DogParent(
            id = "father_aussie_merle",
            name = "블루 (Blue)",
            gender = Gender.FATHER,
            breedName = "오스트레일리안 셰퍼드",
            coatColor = CoatColor.MERLE,
            earType = EarType.HALF_FLOPPY,
            furTexture = FurTexture.WAVY,
            size = DogSize.LARGE,
            temperament = DogTemperament.INTELLIGENT,
            genotype = Genotype(
                agouti = "Ay/at",
                blackBrown = "B/B",
                extension = "E/E",
                merle = "M/m",
                earGene = "Ep/ef",
                furGene = "Cu/cu",
                sizeGene = "S/S",
                temperamentGene = "Tp/tp"
            ),
            imageResName = "img_dog_husky_1785024891815",
            description = "신비로운 머늘 패턴(Merle M/m) 유전자를 물려줄 수 있는 오스트레일리안 셰퍼드 아빠개입니다."
        ),
        DogParent(
            id = "father_shiba",
            name = "마루 (Maru)",
            gender = Gender.FATHER,
            breedName = "시바견",
            coatColor = CoatColor.GOLDEN,
            earType = EarType.POINTY,
            furTexture = FurTexture.STRAIGHT,
            size = DogSize.MEDIUM,
            temperament = DogTemperament.ALERT,
            genotype = Genotype(
                agouti = "Ay/Ay",
                blackBrown = "B/B",
                extension = "e/e",
                merle = "m/m",
                earGene = "Ep/Ep",
                furGene = "cu/cu",
                sizeGene = "S/s",
                temperamentGene = "Tp/tp"
            ),
            imageResName = "img_dog_golden_1785024876068",
            description = "쫑긋한 삼각형 귀와 매력적인 볼살, 적시바 모색 유전자를 가진 시바견 아빠개입니다."
        ),
        DogParent(
            id = "father_shepherd",
            name = "카이저 (Kaiser)",
            gender = Gender.FATHER,
            breedName = "저먼 셰퍼드",
            coatColor = CoatColor.BLACK_AND_TAN,
            earType = EarType.POINTY,
            furTexture = FurTexture.STRAIGHT,
            size = DogSize.LARGE,
            temperament = DogTemperament.LOYAL,
            genotype = Genotype(
                agouti = "at/at",
                blackBrown = "B/B",
                extension = "E/E",
                merle = "m/m",
                earGene = "Ep/Ep",
                furGene = "cu/cu",
                sizeGene = "S/S",
                temperamentGene = "tp/tp"
            ),
            imageResName = "img_dog_black_and_tan_1785034728634",
            description = "선명한 탄색(Black & Tan) 눈썹 마킹과 늠름한 골격, 우성 섰는 귀 유전자를 보유한 저먼 셰퍼드 아빠개입니다."
        ),
        DogParent(
            id = "father_doberman",
            name = "듀크 (Duke)",
            gender = Gender.FATHER,
            breedName = "도베르만 핀셔",
            coatColor = CoatColor.BLACK_AND_TAN,
            earType = EarType.POINTY,
            furTexture = FurTexture.STRAIGHT,
            size = DogSize.LARGE,
            temperament = DogTemperament.LOYAL,
            genotype = Genotype(
                agouti = "at/at",
                blackBrown = "B/B",
                extension = "E/E",
                merle = "m/m",
                earGene = "Ep/Ep",
                furGene = "cu/cu",
                sizeGene = "S/S",
                temperamentGene = "tp/tp"
            ),
            imageResName = "img_dog_black_and_tan_1785034728634",
            description = "우아하고 세련된 블랙 앤 탄(at/at) 모색과 우월한 대형(S/S) 체형 유전자를 가진 도베르만 아빠개입니다."
        )
    )

    // Saved Offspring Stream
    val savedOffspringFlow: Flow<List<Offspring>> = dogDao.getAllOffspring().map { entities ->
        entities.map { entity ->
            Offspring(
                id = entity.id,
                name = entity.name,
                motherId = entity.motherId,
                motherName = entity.motherName,
                motherBreed = entity.motherBreed,
                fatherId = entity.fatherId,
                fatherName = entity.fatherName,
                fatherBreed = entity.fatherBreed,
                breedMix = entity.breedMix,
                genotype = Genotype(
                    agouti = entity.agoutiGeno,
                    blackBrown = entity.blackBrownGeno,
                    extension = entity.extensionGeno,
                    merle = entity.merleGeno,
                    earGene = entity.earGeno,
                    furGene = entity.furGeno,
                    sizeGene = entity.sizeGeno,
                    temperamentGene = entity.temperamentGeno
                ),
                coatColor = parseCoatColor(entity.coatColorName),
                earType = parseEarType(entity.earTypeName),
                furTexture = parseFurTexture(entity.furTextureName),
                size = parseDogSize(entity.sizeName),
                temperament = parseTemperament(entity.temperamentName),
                traitsDescription = entity.traitsDescription,
                photoUri = entity.photoUri,
                timestamp = entity.timestamp,
                isSavedToKennel = true,
                generation = entity.generation
            )
        }
    }

    // Custom Parents Stream
    val customParentsFlow: Flow<List<DogParent>> = dogDao.getAllCustomParents().map { entities ->
        entities.map { entity ->
            DogParent(
                id = entity.id,
                name = entity.name,
                gender = if (entity.gender == "MOTHER") Gender.MOTHER else Gender.FATHER,
                breedName = entity.breedName,
                coatColor = parseCoatColor(entity.coatColorName),
                earType = parseEarType(entity.earTypeName),
                furTexture = parseFurTexture(entity.furTextureName),
                size = parseDogSize(entity.sizeName),
                temperament = parseTemperament(entity.temperamentName),
                genotype = Genotype(
                    agouti = entity.agoutiGeno,
                    blackBrown = entity.blackBrownGeno,
                    extension = entity.extensionGeno,
                    merle = entity.merleGeno,
                    earGene = entity.earGeno,
                    furGene = entity.furGeno,
                    sizeGene = entity.sizeGeno,
                    temperamentGene = entity.temperamentGeno
                ),
                imageResName = entity.imageResName,
                description = entity.description,
                isCustom = true,
                generation = entity.generation
            )
        }
    }

    suspend fun saveOffspring(offspring: Offspring): Long {
        val entity = OffspringEntity(
            id = offspring.id,
            name = offspring.name,
            motherId = offspring.motherId,
            motherName = offspring.motherName,
            motherBreed = offspring.motherBreed,
            fatherId = offspring.fatherId,
            fatherName = offspring.fatherName,
            fatherBreed = offspring.fatherBreed,
            breedMix = offspring.breedMix,
            agoutiGeno = offspring.genotype.agouti,
            blackBrownGeno = offspring.genotype.blackBrown,
            extensionGeno = offspring.genotype.extension,
            merleGeno = offspring.genotype.merle,
            earGeno = offspring.genotype.earGene,
            furGeno = offspring.genotype.furGene,
            sizeGeno = offspring.genotype.sizeGene,
            temperamentGeno = offspring.genotype.temperamentGene,
            coatColorName = offspring.coatColor.name,
            earTypeName = offspring.earType.name,
            furTextureName = offspring.furTexture.name,
            sizeName = offspring.size.name,
            temperamentName = offspring.temperament.name,
            traitsDescription = offspring.traitsDescription,
            photoUri = offspring.photoUri,
            timestamp = offspring.timestamp,
            generation = offspring.generation
        )
        return dogDao.insertOffspring(entity)
    }

    suspend fun deleteOffspring(id: Long) {
        dogDao.deleteOffspringById(id)
    }

    suspend fun addCustomParent(parent: DogParent) {
        val entity = CustomParentEntity(
            id = parent.id,
            name = parent.name,
            gender = parent.gender.name,
            breedName = parent.breedName,
            coatColorName = parent.coatColor.name,
            earTypeName = parent.earType.name,
            furTextureName = parent.furTexture.name,
            sizeName = parent.size.name,
            temperamentName = parent.temperament.name,
            agoutiGeno = parent.genotype.agouti,
            blackBrownGeno = parent.genotype.blackBrown,
            extensionGeno = parent.genotype.extension,
            merleGeno = parent.genotype.merle,
            earGeno = parent.genotype.earGene,
            furGeno = parent.genotype.furGene,
            sizeGeno = parent.genotype.sizeGene,
            temperamentGeno = parent.genotype.temperamentGene,
            imageResName = parent.imageResName,
            description = parent.description,
            generation = parent.generation
        )
        dogDao.insertCustomParent(entity)
    }

    private fun parseCoatColor(name: String): CoatColor = try {
        CoatColor.valueOf(name)
    } catch (e: Exception) {
        CoatColor.GOLDEN
    }

    private fun parseEarType(name: String): EarType = try {
        EarType.valueOf(name)
    } catch (e: Exception) {
        EarType.FLOPPY
    }

    private fun parseFurTexture(name: String): FurTexture = try {
        FurTexture.valueOf(name)
    } catch (e: Exception) {
        FurTexture.STRAIGHT
    }

    private fun parseDogSize(name: String): DogSize = try {
        DogSize.valueOf(name)
    } catch (e: Exception) {
        DogSize.MEDIUM
    }

    private fun parseTemperament(name: String): DogTemperament = try {
        DogTemperament.valueOf(name)
    } catch (e: Exception) {
        DogTemperament.FRIENDLY
    }
}
