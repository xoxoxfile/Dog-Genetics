package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.DogParent
import com.example.data.model.Gender
import com.example.data.model.Offspring
import com.example.ui.components.PedigreeDialog
import com.example.ui.components.PedigreeTreeView
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BlueFather
import com.example.ui.theme.RoseMother
import com.example.ui.theme.TealSecondary

@Composable
fun KennelScreen(
    savedPuppies: List<Offspring>,
    allMothers: List<DogParent>,
    allFathers: List<DogParent>,
    selectedMother: DogParent,
    selectedFather: DogParent,
    onDeletePuppy: (Long) -> Unit,
    onPromoteToParent: (Offspring, Gender) -> Unit
) {
    var selectedPuppyForDetail by remember { mutableStateOf<Offspring?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: List, 1: Pedigree Chart

    // Group saved puppies by family pair key: "motherName|fatherName"
    val familyGroups = remember(savedPuppies) {
        savedPuppies.groupBy { "${it.motherName} x ${it.fatherName}" }
    }
    var selectedFamilyKey by remember(familyGroups) {
        mutableStateOf(familyGroups.keys.firstOrNull() ?: "")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🏆 나만의 견사 & 혈통 가계도",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "저장된 강아지의 혈통 가계도(Pedigree)를 확인하고, 다음 세대의 부모개로 승격하여 계속 교배할 수 있습니다!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Segmented Control Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = AmberPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Pets, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "강아지 목록 (${savedPuppies.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "혈통 가계도 (Tree)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == 0) {
            // Tab 0: Saved Puppies List
            if (savedPuppies.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = "Empty Kennel",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "아직 견사에 저장된 강아지가 없습니다.\n[교배 시뮬레이션] 후 강아지를 저장해보세요!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(savedPuppies) { puppy ->
                        KennelPuppyCard(
                            puppy = puppy,
                            onClick = { selectedPuppyForDetail = puppy },
                            onDeleteClick = { onDeletePuppy(puppy.id) },
                            onPromoteMother = { onPromoteToParent(puppy, Gender.MOTHER) },
                            onPromoteFather = { onPromoteToParent(puppy, Gender.FATHER) }
                        )
                    }
                }
            }
        } else {
            // Tab 1: Pedigree Tree Chart
            Column(modifier = Modifier.weight(1f)) {
                if (familyGroups.isNotEmpty()) {
                    Text(
                        text = "가문 선택 (Family Line):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(familyGroups.keys.toList()) { familyKey ->
                            val isSelected = (familyKey == selectedFamilyKey)
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFamilyKey = familyKey },
                                label = { Text(familyKey, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                val currentFamilyPuppies = familyGroups[selectedFamilyKey] ?: savedPuppies

                // Resolve Mother and Father for Pedigree View
                val activeMother = if (currentFamilyPuppies.isNotEmpty()) {
                    val sample = currentFamilyPuppies.first()
                    allMothers.find { it.name == sample.motherName || it.breedName == sample.motherBreed }
                        ?: DogParent(
                            id = "m_fallback",
                            name = sample.motherName,
                            gender = Gender.MOTHER,
                            breedName = sample.motherBreed,
                            coatColor = sample.coatColor,
                            earType = sample.earType,
                            furTexture = sample.furTexture,
                            size = sample.size,
                            genotype = sample.genotype,
                            imageResName = "img_dog_golden_1785024876068",
                            description = "엄마개 (${sample.motherBreed})"
                        )
                } else selectedMother

                val activeFather = if (currentFamilyPuppies.isNotEmpty()) {
                    val sample = currentFamilyPuppies.first()
                    allFathers.find { it.name == sample.fatherName || it.breedName == sample.fatherBreed }
                        ?: DogParent(
                            id = "f_fallback",
                            name = sample.fatherName,
                            gender = Gender.FATHER,
                            breedName = sample.fatherBreed,
                            coatColor = sample.coatColor,
                            earType = sample.earType,
                            furTexture = sample.furTexture,
                            size = sample.size,
                            genotype = sample.genotype,
                            imageResName = "img_dog_husky_1785024891815",
                            description = "아빠개 (${sample.fatherBreed})"
                        )
                } else selectedFather

                PedigreeTreeView(
                    mother = activeMother,
                    father = activeFather,
                    offspringList = currentFamilyPuppies,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        selectedPuppyForDetail?.let { puppy ->
            PuppyDetailDialog(
                puppy = puppy,
                allMothers = allMothers,
                allFathers = allFathers,
                selectedMother = selectedMother,
                selectedFather = selectedFather,
                onDismiss = { selectedPuppyForDetail = null }
            )
        }
    }
}

@Composable
fun KennelPuppyCard(
    puppy: Offspring,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onPromoteMother: () -> Unit,
    onPromoteFather: () -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .border(2.dp, AmberPrimary, CircleShape)
                ) {
                    val modelData = if (puppy.photoUri.startsWith("/")) "file://${puppy.photoUri}" else puppy.photoUri
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(modelData)
                            .crossfade(true)
                            .build(),
                        contentDescription = puppy.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = puppy.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF9C27B0).copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "F${puppy.generation} 세대",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9C27B0),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = puppy.breedMix,
                        style = MaterialTheme.typography.bodySmall,
                        color = TealSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "부모: 엄마(${puppy.motherBreed}) x 아빠(${puppy.fatherBreed}) | ${puppy.temperament.emoji}${puppy.temperament.displayNameKr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }

                IconButton(onClick = onDeleteClick) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "삭제", tint = Color.LightGray)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Promote Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onPromoteMother()
                        Toast.makeText(context, "${puppy.name} 엄마개 라이브러리에 등록!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseMother),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                ) {
                    Icon(imageVector = Icons.Default.Female, contentDescription = "엄마개로 등록", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "엄마개로 등록", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        onPromoteFather()
                        Toast.makeText(context, "${puppy.name} 아빠개 라이브러리에 등록!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BlueFather),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                ) {
                    Icon(imageVector = Icons.Default.Male, contentDescription = "아빠개로 등록", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "아빠개로 등록", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PuppyDetailDialog(
    puppy: Offspring,
    allMothers: List<DogParent>,
    allFathers: List<DogParent>,
    selectedMother: DogParent,
    selectedFather: DogParent,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showPedigreeTree by remember { mutableStateOf(false) }

    val mother = allMothers.find { it.name == puppy.motherName || it.breedName == puppy.motherBreed }
        ?: selectedMother
    val father = allFathers.find { it.name == puppy.fatherName || it.breedName == puppy.fatherBreed }
        ?: selectedFather

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(3.dp, AmberPrimary, RoundedCornerShape(20.dp))
                ) {
                    val modelData = if (puppy.photoUri.startsWith("/")) "file://${puppy.photoUri}" else puppy.photoUri
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(modelData)
                            .crossfade(true)
                            .build(),
                        contentDescription = puppy.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = puppy.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = puppy.breedMix,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TealSecondary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Pedigree Info
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "🩸 혈통 Pedigree Lineage:", fontWeight = FontWeight.Bold, color = AmberPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "• 엄마 (Mother): ${puppy.motherName} (${puppy.motherBreed})", fontSize = 12.sp)
                        Text(text = "• 아빠 (Father): ${puppy.fatherName} (${puppy.fatherBreed})", fontSize = 12.sp)
                        Text(text = "• 성격 (Temperament): ${puppy.temperament.emoji} ${puppy.temperament.displayNameKr} (${puppy.temperament.description})", fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "유전자형 (Genotype): ${puppy.genotype.toSummaryString()}", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { showPedigreeTree = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "🌳 혈통 가계도 (Pedigree Tree) 보기", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "닫기", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showPedigreeTree) {
        PedigreeDialog(
            mother = mother,
            father = father,
            offspringList = listOf(puppy),
            onDismiss = { showPedigreeTree = false }
        )
    }
}
