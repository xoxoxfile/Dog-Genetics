package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.model.Gender
import com.example.data.repository.DogRepository
import com.example.ui.components.AddCustomParentDialog
import com.example.ui.components.ParentSelectorDialog
import com.example.ui.screens.GeneticsGuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KennelScreen
import com.example.ui.screens.LitterSimulatorScreen
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GeneticsViewModel
import com.example.viewmodel.GeneticsViewModelFactory

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.VersionHistoryDialog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = DogRepository(database.dogDao())
        val factory = GeneticsViewModelFactory(repository)

        setContent {
            MyApplicationTheme {
                MainApp(factory = factory)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(factory: GeneticsViewModelFactory) {
    val viewModel: GeneticsViewModel = viewModel(factory = factory)
    val context = LocalContext.current

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedMother by viewModel.selectedMother.collectAsStateWithLifecycle()
    val selectedFather by viewModel.selectedFather.collectAsStateWithLifecycle()
    val allMothers by viewModel.allMothers.collectAsStateWithLifecycle()
    val allFathers by viewModel.allFathers.collectAsStateWithLifecycle()
    val currentOffspring by viewModel.currentOffspring.collectAsStateWithLifecycle()
    val currentLitter by viewModel.currentLitter.collectAsStateWithLifecycle()
    val punnettItems by viewModel.punnettSquareItems.collectAsStateWithLifecycle()
    val savedKennelOffspring by viewModel.savedKennelOffspring.collectAsStateWithLifecycle()
    val isSynthesizing by viewModel.isSynthesizing.collectAsStateWithLifecycle()
    val mutationRatePercent by viewModel.mutationRatePercent.collectAsStateWithLifecycle()

    val showParentSelector by viewModel.showParentSelectorDialog.collectAsStateWithLifecycle()
    val showAddCustomParent by viewModel.showAddCustomParentDialog.collectAsStateWithLifecycle()

    var showVersionHistory by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showVersionHistory = true }
                    ) {
                        Text(
                            text = "개유전 Lab (Dog Genetics) v0.02",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 16.sp
                        )
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberPrimary,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clickable { showVersionHistory = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "버전기록 📋",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    icon = { Icon(imageVector = Icons.Default.Science, contentDescription = "교배") },
                    label = { Text("교배 시뮬") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AmberPrimary)
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = { Icon(imageVector = Icons.Default.Casino, contentDescription = "한 배 강아지") },
                    label = { Text("한 배(4마리)") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AmberPrimary)
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    icon = { Icon(imageVector = Icons.Default.Pets, contentDescription = "견사") },
                    label = { Text("나만의 견사") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AmberPrimary)
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { viewModel.selectTab(3) },
                    icon = { Icon(imageVector = Icons.Default.Book, contentDescription = "유전학 가이드") },
                    label = { Text("유전 가이드") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = AmberPrimary)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    selectedMother = selectedMother,
                    selectedFather = selectedFather,
                    currentOffspring = currentOffspring,
                    punnettItems = punnettItems,
                    isSynthesizing = isSynthesizing,
                    mutationRatePercent = mutationRatePercent,
                    onMutationRateChange = { rate -> viewModel.setMutationRatePercent(rate) },
                    onOpenParentSelector = { gender -> viewModel.openParentSelector(gender) },
                    onSynthesizeClick = { viewModel.synthesizeGenetics(context) },
                    onSaveToKennelClick = { offspring -> viewModel.saveOffspring(offspring) },
                    onPromoteAndSelectParent = { offspring, gender -> viewModel.promoteAndSelectParent(offspring, gender) }
                )
                1 -> LitterSimulatorScreen(
                    selectedMother = selectedMother,
                    selectedFather = selectedFather,
                    currentLitter = currentLitter,
                    isSynthesizing = isSynthesizing,
                    mutationRatePercent = mutationRatePercent,
                    onMutationRateChange = { rate -> viewModel.setMutationRatePercent(rate) },
                    onSimulateLitterClick = { viewModel.simulateLitter(context) },
                    onSavePuppyClick = { puppy -> viewModel.saveOffspring(puppy) }
                )
                2 -> KennelScreen(
                    savedPuppies = savedKennelOffspring,
                    allMothers = allMothers,
                    allFathers = allFathers,
                    selectedMother = selectedMother,
                    selectedFather = selectedFather,
                    onDeletePuppy = { id -> viewModel.deleteOffspring(id) },
                    onPromoteToParent = { offspring, gender ->
                        viewModel.promoteAndSelectParent(offspring, gender)
                    }
                )
                3 -> GeneticsGuideScreen()
            }

            // Dialogs
            showParentSelector?.let { gender ->
                val availableDogs = if (gender == Gender.MOTHER) allMothers else allFathers
                val currentlySelected = if (gender == Gender.MOTHER) selectedMother else selectedFather

                ParentSelectorDialog(
                    gender = gender,
                    availableDogs = availableDogs,
                    currentlySelectedDog = currentlySelected,
                    onSelectDog = { dog ->
                        if (gender == Gender.MOTHER) viewModel.selectMother(dog) else viewModel.selectFather(dog)
                    },
                    onAddCustomClick = { viewModel.openAddCustomParentDialog() },
                    onDismiss = { viewModel.closeParentSelector() }
                )
            }

            if (showAddCustomParent) {
                AddCustomParentDialog(
                    onAddDog = { dog -> viewModel.addCustomParent(dog) },
                    onDismiss = { viewModel.closeAddCustomParentDialog() }
                )
            }

            if (showVersionHistory) {
                VersionHistoryDialog(
                    onDismissRequest = { showVersionHistory = false }
                )
            }
        }
    }
}
