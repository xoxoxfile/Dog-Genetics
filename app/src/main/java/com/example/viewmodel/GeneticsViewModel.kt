package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DogParent
import com.example.data.model.Gender
import com.example.data.model.Offspring
import com.example.data.model.PunnettSquareItem
import com.example.data.repository.DogRepository
import com.example.genetics.GeneticsEngine
import com.example.image.DogImageSynthesizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class GeneticsViewModel(private val repository: DogRepository) : ViewModel() {

    // Default Mothers & Fathers
    private val _selectedMother = MutableStateFlow(repository.defaultMothers.first())
    val selectedMother: StateFlow<DogParent> = _selectedMother.asStateFlow()

    private val _selectedFather = MutableStateFlow(repository.defaultFathers.first())
    val selectedFather: StateFlow<DogParent> = _selectedFather.asStateFlow()

    // Saved Kennel Puppies
    val savedKennelOffspring: StateFlow<List<Offspring>> = repository.savedOffspringFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Combined Mothers & Fathers list including Custom Created Parents and Saved Kennel Puppies
    val allMothers: StateFlow<List<DogParent>> = combine(
        repository.customParentsFlow,
        repository.savedOffspringFlow
    ) { custom, saved ->
        val defaults = repository.defaultMothers
        val savedAsMothers = saved.map { offspring ->
            DogParent(
                id = "kennel_mother_${offspring.id}_${offspring.timestamp}",
                name = offspring.name,
                gender = Gender.MOTHER,
                breedName = offspring.breedMix,
                coatColor = offspring.coatColor,
                earType = offspring.earType,
                furTexture = offspring.furTexture,
                size = offspring.size,
                genotype = offspring.genotype,
                imageResName = offspring.photoUri,
                description = "견사 저장 F${offspring.generation}세대 강아지 (${offspring.motherBreed} x ${offspring.fatherBreed})",
                isCustom = true,
                generation = offspring.generation
            )
        }
        val customMothers = custom.filter { it.gender == Gender.MOTHER }
        (defaults + customMothers + savedAsMothers).distinctBy { it.id + it.name }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.defaultMothers)

    val allFathers: StateFlow<List<DogParent>> = combine(
        repository.customParentsFlow,
        repository.savedOffspringFlow
    ) { custom, saved ->
        val defaults = repository.defaultFathers
        val savedAsFathers = saved.map { offspring ->
            DogParent(
                id = "kennel_father_${offspring.id}_${offspring.timestamp}",
                name = offspring.name,
                gender = Gender.FATHER,
                breedName = offspring.breedMix,
                coatColor = offspring.coatColor,
                earType = offspring.earType,
                furTexture = offspring.furTexture,
                size = offspring.size,
                genotype = offspring.genotype,
                imageResName = offspring.photoUri,
                description = "견사 저장 F${offspring.generation}세대 강아지 (${offspring.motherBreed} x ${offspring.fatherBreed})",
                isCustom = true,
                generation = offspring.generation
            )
        }
        val customFathers = custom.filter { it.gender == Gender.FATHER }
        (defaults + customFathers + savedAsFathers).distinctBy { it.id + it.name }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.defaultFathers)

    // Synthesis Result
    private val _currentOffspring = MutableStateFlow<Offspring?>(null)
    val currentOffspring: StateFlow<Offspring?> = _currentOffspring.asStateFlow()

    private val _currentLitter = MutableStateFlow<List<Offspring>>(emptyList())
    val currentLitter: StateFlow<List<Offspring>> = _currentLitter.asStateFlow()

    private val _punnettSquareItems = MutableStateFlow<List<PunnettSquareItem>>(emptyList())
    val punnettSquareItems: StateFlow<List<PunnettSquareItem>> = _punnettSquareItems.asStateFlow()

    private val _isSynthesizing = MutableStateFlow(false)
    val isSynthesizing: StateFlow<Boolean> = _isSynthesizing.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _showParentSelectorDialog = MutableStateFlow<Gender?>(null)
    val showParentSelectorDialog: StateFlow<Gender?> = _showParentSelectorDialog.asStateFlow()

    private val _showAddCustomParentDialog = MutableStateFlow(false)
    val showAddCustomParentDialog: StateFlow<Boolean> = _showAddCustomParentDialog.asStateFlow()

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun selectMother(mother: DogParent) {
        _selectedMother.value = mother
    }

    fun selectFather(father: DogParent) {
        _selectedFather.value = father
    }

    fun openParentSelector(gender: Gender) {
        _showParentSelectorDialog.value = gender
    }

    fun closeParentSelector() {
        _showParentSelectorDialog.value = null
    }

    fun openAddCustomParentDialog() {
        _showAddCustomParentDialog.value = true
    }

    fun closeAddCustomParentDialog() {
        _showAddCustomParentDialog.value = false
    }

    // Mutation Rate State (%: 0.0 ~ 100.0)
    private val _mutationRatePercent = MutableStateFlow(5.0f)
    val mutationRatePercent: StateFlow<Float> = _mutationRatePercent.asStateFlow()

    fun setMutationRatePercent(rate: Float) {
        _mutationRatePercent.value = rate
    }

    /**
     * Synthesizes parents and generates hybrid offspring with combined image!
     */
    fun synthesizeGenetics(context: Context, customPuppyName: String = "") {
        viewModelScope.launch {
            _isSynthesizing.value = true
            val mother = _selectedMother.value
            val father = _selectedFather.value

            // 1. Breed using Mendelian rules & mutation rate
            val tempOffspring = GeneticsEngine.breed(
                mother = mother,
                father = father,
                puppyName = customPuppyName,
                mutationRatePercent = _mutationRatePercent.value
            )

            // 2. Synthesize Photo / Image
            val photoUri = DogImageSynthesizer.synthesizePuppyImage(context, mother, father, tempOffspring)

            val finalOffspring = tempOffspring.copy(photoUri = photoUri)

            _currentOffspring.value = finalOffspring

            // 3. Generate Punnett Square matrix
            _punnettSquareItems.value = GeneticsEngine.generatePunnettSquare(mother.genotype, father.genotype)

            _isSynthesizing.value = false
        }
    }

    /**
     * Generates a full litter of 4 sibling puppies showing genetic diversity.
     */
    fun simulateLitter(context: Context) {
        viewModelScope.launch {
            _isSynthesizing.value = true
            val mother = _selectedMother.value
            val father = _selectedFather.value

            val litterList = mutableListOf<Offspring>()
            for (i in 1..4) {
                val name = "${mother.breedName.take(2)}${father.breedName.take(2)} 강아지 #$i"
                val pup = GeneticsEngine.breed(
                    mother = mother,
                    father = father,
                    puppyName = name,
                    mutationRatePercent = _mutationRatePercent.value
                )
                val imgUri = DogImageSynthesizer.synthesizePuppyImage(context, mother, father, pup)
                litterList.add(pup.copy(photoUri = imgUri))
            }

            _currentLitter.value = litterList
            _isSynthesizing.value = false
        }
    }

    fun saveOffspring(offspring: Offspring) {
        viewModelScope.launch {
            repository.saveOffspring(offspring)
        }
    }

    fun deleteOffspring(id: Long) {
        viewModelScope.launch {
            repository.deleteOffspring(id)
        }
    }

    fun addCustomParent(parent: DogParent) {
        viewModelScope.launch {
            repository.addCustomParent(parent)
            if (parent.gender == Gender.MOTHER) {
                _selectedMother.value = parent
            } else {
                _selectedFather.value = parent
            }
            closeAddCustomParentDialog()
        }
    }

    fun promoteOffspringToParent(offspring: Offspring, gender: Gender) {
        val newParent = DogParent(
            id = "parent_from_offspring_${UUID.randomUUID()}",
            name = offspring.name,
            gender = gender,
            breedName = offspring.breedMix,
            coatColor = offspring.coatColor,
            earType = offspring.earType,
            furTexture = offspring.furTexture,
            size = offspring.size,
            genotype = offspring.genotype,
            imageResName = offspring.photoUri,
            description = "교배 태생 F${offspring.generation}세대 강아지 (${offspring.motherBreed} x ${offspring.fatherBreed})",
            isCustom = true,
            generation = offspring.generation
        )
        addCustomParent(newParent)
    }

    fun promoteAndSelectParent(offspring: Offspring, gender: Gender) {
        val newParent = DogParent(
            id = "parent_from_offspring_${UUID.randomUUID()}",
            name = offspring.name,
            gender = gender,
            breedName = offspring.breedMix,
            coatColor = offspring.coatColor,
            earType = offspring.earType,
            furTexture = offspring.furTexture,
            size = offspring.size,
            genotype = offspring.genotype,
            imageResName = offspring.photoUri,
            description = "교배 태생 F${offspring.generation}세대 강아지 (${offspring.motherBreed} x ${offspring.fatherBreed})",
            isCustom = true,
            generation = offspring.generation
        )
        viewModelScope.launch {
            repository.addCustomParent(newParent)
            if (gender == Gender.MOTHER) {
                _selectedMother.value = newParent
            } else {
                _selectedFather.value = newParent
            }
            _selectedTab.value = 0 // Auto switch to Cross Breeding tab
        }
    }
}
