package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.CoatColor
import com.example.data.model.DogParent
import com.example.data.model.DogSize
import com.example.data.model.DogTemperament
import com.example.data.model.EarType
import com.example.data.model.FurTexture
import com.example.data.model.Gender
import com.example.data.model.Genotype
import com.example.ui.theme.AmberPrimary
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCustomParentDialog(
    onAddDog: (DogParent) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var breedName by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf(Gender.MOTHER) }
    var coatColor by remember { mutableStateOf(CoatColor.GOLDEN) }
    var earType by remember { mutableStateOf(EarType.FLOPPY) }
    var furTexture by remember { mutableStateOf(FurTexture.STRAIGHT) }
    var size by remember { mutableStateOf(DogSize.MEDIUM) }
    var temperament by remember { mutableStateOf(DogTemperament.FRIENDLY) }

    var extensionGeno by remember { mutableStateOf("E/e") }
    var blackBrownGeno by remember { mutableStateOf("B/b") }
    var earGeno by remember { mutableStateOf("Ep/ef") }
    var furGeno by remember { mutableStateOf("Cu/cu") }
    var temperamentGeno by remember { mutableStateOf("Tp/tp") }

    var coatExpanded by remember { mutableStateOf(false) }
    var earExpanded by remember { mutableStateOf(false) }
    var tempExpanded by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(scrollState)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🐾 커스텀 부모개 직접 만들기",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AmberPrimary
                    )

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "닫기")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Gender Selection
                Text(text = "성별 선택:", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = gender == Gender.MOTHER,
                        onClick = { gender = Gender.MOTHER }
                    )
                    Text(text = "엄마개 (Mother)")
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(
                        selected = gender == Gender.FATHER,
                        onClick = { gender = Gender.FATHER }
                    )
                    Text(text = "아빠개 (Father)")
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Dog Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("강아지 이름 (예: 복실이)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Breed Name
                OutlinedTextField(
                    value = breedName,
                    onValueChange = { breedName = it },
                    label = { Text("견종 이름 (예: 리트리버, 진돗개)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Coat Color Dropdown
                Text(text = "대표 모색 선택:", fontWeight = FontWeight.Bold)
                ExposedDropdownMenuBox(
                    expanded = coatExpanded,
                    onExpandedChange = { coatExpanded = !coatExpanded }
                ) {
                    OutlinedTextField(
                        value = coatColor.displayNameKr,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = coatExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = coatExpanded,
                        onDismissRequest = { coatExpanded = false }
                    ) {
                        CoatColor.values().forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.displayNameKr) },
                                onClick = {
                                    coatColor = option
                                    coatExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Ear Type Dropdown
                Text(text = "귀 형태 선택:", fontWeight = FontWeight.Bold)
                ExposedDropdownMenuBox(
                    expanded = earExpanded,
                    onExpandedChange = { earExpanded = !earExpanded }
                ) {
                    OutlinedTextField(
                        value = earType.displayNameKr,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = earExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = earExpanded,
                        onDismissRequest = { earExpanded = false }
                    ) {
                        EarType.values().forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.displayNameKr) },
                                onClick = {
                                    earType = option
                                    earExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Temperament Dropdown
                Text(text = "성격/기질 선택:", fontWeight = FontWeight.Bold)
                ExposedDropdownMenuBox(
                    expanded = tempExpanded,
                    onExpandedChange = { tempExpanded = !tempExpanded }
                ) {
                    OutlinedTextField(
                        value = "${temperament.emoji} ${temperament.displayNameKr}",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tempExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = tempExpanded,
                        onDismissRequest = { tempExpanded = false }
                    ) {
                        DogTemperament.values().forEach { option ->
                            DropdownMenuItem(
                                text = { Text("${option.emoji} ${option.displayNameKr} (${option.description})") },
                                onClick = {
                                    temperament = option
                                    tempExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Submit Button
                Button(
                    onClick = {
                        val dogNameVal = if (name.isNotBlank()) name else "커스텀 강아지"
                        val breedVal = if (breedName.isNotBlank()) breedName else "믹스견"

                        val customDog = DogParent(
                            id = "custom_${UUID.randomUUID()}",
                            name = dogNameVal,
                            gender = gender,
                            breedName = breedVal,
                            coatColor = coatColor,
                            earType = earType,
                            furTexture = furTexture,
                            size = size,
                            temperament = temperament,
                            genotype = Genotype(
                                extension = extensionGeno,
                                blackBrown = blackBrownGeno,
                                earGene = earGeno,
                                furGene = furGeno,
                                temperamentGene = temperamentGeno
                            ),
                            imageResName = if (gender == Gender.MOTHER) "img_dog_golden_1785024876068" else "img_dog_husky_1785024891815",
                            description = "사용자가 직접 추가한 $breedVal 강아지입니다.",
                            isCustom = true
                        )
                        onAddDog(customDog)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "부모개 목록에 추가하기", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
