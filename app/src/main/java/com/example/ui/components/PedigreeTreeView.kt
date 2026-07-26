package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.CoatColor
import com.example.data.model.DogParent
import com.example.data.model.DogSize
import com.example.data.model.EarType
import com.example.data.model.FurTexture
import com.example.data.model.Gender
import com.example.data.model.Offspring
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BlueFather
import com.example.ui.theme.RoseMother
import com.example.ui.theme.TealSecondary

/**
 * Interactive Pedigree Chart (가계도) showing 1st Generation (Parents) -> Genetic Flow -> 2nd Generation (Offspring).
 */
@Composable
fun PedigreeTreeView(
    mother: DogParent,
    father: DogParent,
    offspringList: List<Offspring>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedPuppy by remember(offspringList) {
        mutableStateOf(offspringList.firstOrNull())
    }
    var showGeneDetails by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- 부모 세대 (Parents) ---
        val maxParentGen = maxOf(mother.generation, father.generation)
        val childGen = maxParentGen + 1
        val parentGenLabel = if (mother.generation == 1 && father.generation == 1) "P1 세대: 원종 부모견" else "부모견 (Mother F${mother.generation} x Father F${father.generation})"
        Text(
            text = "👑 $parentGenLabel",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mother Card
            PedigreeParentNode(
                parent = mother,
                genderColor = RoseMother,
                genderIcon = Icons.Default.Female,
                genderLabel = "엄마 (Mother)",
                modifier = Modifier.weight(1f)
            )

            // Marriage/Breeding Connection Icon
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(RoseMother.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "교배 (Mating)",
                    tint = RoseMother,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Father Card
            PedigreeParentNode(
                parent = father,
                genderColor = BlueFather,
                genderIcon = Icons.Default.Male,
                genderLabel = "아빠 (Father)",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- Connector Line Canvas ---
        PedigreeConnectorCanvas(
            childrenCount = offspringList.size,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // --- 자식 세대 (Offspring) ---
        Text(
            text = "🐾 F$childGen 세대 자식견 (${offspringList.size}마리)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = AmberPrimary,
            modifier = Modifier.padding(vertical = 6.dp)
        )

        if (offspringList.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "아직 생성된 자식 강아지가 없습니다.\n[교배 실행] 버튼을 눌러 자식견을 탄생시켜 보세요!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            // Horizontal Carousel or Grid of Offspring Nodes
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(offspringList) { puppy ->
                    PedigreeChildNode(
                        puppy = puppy,
                        isSelected = selectedPuppy?.id == puppy.id,
                        onSelect = { selectedPuppy = puppy }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Selected Puppy Genetic Inheritance Analysis Sheet ---
        selectedPuppy?.let { puppy ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountTree,
                                contentDescription = null,
                                tint = AmberPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "🧬 '${puppy.name}'의 유전 형질 계승 분석",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        AssistChip(
                            onClick = { showGeneDetails = !showGeneDetails },
                            label = {
                                Text(
                                    if (showGeneDetails) "접기" else "자세히",
                                    fontSize = 11.sp
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = AmberPrimary.copy(alpha = 0.15f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    AnimatedVisibility(
                        visible = showGeneDetails,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Text(
                                text = "부모견의 대립유전자(Allele) 조합으로 발현된 형질입니다:",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // Inherited Trait Rows
                            InheritedTraitRow(
                                traitName = "🎨 털 색상 (Coat Color)",
                                resultText = puppy.coatColor.displayNameKr,
                                motherGenotype = "엄마(${mother.name}): ${mother.genotype.extension}/${mother.genotype.agouti}",
                                fatherGenotype = "아빠(${father.name}): ${father.genotype.extension}/${father.genotype.agouti}",
                                childGenotype = "${puppy.genotype.extension} ${puppy.genotype.agouti} ${puppy.genotype.blackBrown}"
                            )

                            Divider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = Color.LightGray.copy(alpha = 0.4f)
                            )

                            InheritedTraitRow(
                                traitName = "👂 귀 모양 (Ear Shape)",
                                resultText = puppy.earType.displayNameKr,
                                motherGenotype = "엄마: ${mother.earType.displayNameKr} (${mother.genotype.earGene})",
                                fatherGenotype = "아빠: ${father.earType.displayNameKr} (${father.genotype.earGene})",
                                childGenotype = "자식: ${puppy.genotype.earGene} (${if (puppy.genotype.earGene.contains("Ep")) "우성 섰는 귀 발현" else "열성 늘어진 귀"})"
                            )

                            Divider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = Color.LightGray.copy(alpha = 0.4f)
                            )

                            InheritedTraitRow(
                                traitName = "🦮 털 질감 (Fur Texture)",
                                resultText = puppy.furTexture.displayNameKr,
                                motherGenotype = "엄마: ${mother.furTexture.displayNameKr} (${mother.genotype.furGene})",
                                fatherGenotype = "아빠: ${father.furTexture.displayNameKr} (${father.genotype.furGene})",
                                childGenotype = "자식: ${puppy.genotype.furGene} (${if (puppy.genotype.furGene.contains("Cu")) "우성 곱슬/웨이브 발현" else "직모"})"
                            )

                            Divider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = Color.LightGray.copy(alpha = 0.4f)
                            )

                            InheritedTraitRow(
                                traitName = "📐 예상 체구 (Adult Size)",
                                resultText = puppy.size.displayNameKr,
                                motherGenotype = "엄마: ${mother.size.displayNameKr} (${mother.genotype.sizeGene})",
                                fatherGenotype = "아빠: ${father.size.displayNameKr} (${father.genotype.sizeGene})",
                                childGenotype = "자식: ${puppy.genotype.sizeGene}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PedigreeParentNode(
    parent: DogParent,
    genderColor: Color,
    genderIcon: androidx.compose.ui.graphics.vector.ImageVector,
    genderLabel: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Label Badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = genderColor.copy(alpha = 0.15f),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = genderIcon,
                        contentDescription = null,
                        tint = genderColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = genderLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = genderColor
                    )
                }
            }

            // Image
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(2.dp, genderColor, CircleShape)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(parent.imageResName)
                        .crossfade(true)
                        .build(),
                    contentDescription = parent.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = parent.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = parent.breedName,
                style = MaterialTheme.typography.labelSmall,
                color = TealSecondary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Short Phenotype summary
            Text(
                text = "${parent.coatColor.displayNameKr} • ${parent.earType.displayNameKr}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun PedigreeChildNode(
    puppy: Offspring,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val context = LocalContext.current
    val borderColor = if (isSelected) AmberPrimary else Color.LightGray.copy(alpha = 0.5f)
    val containerColor = if (isSelected) AmberPrimary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface

    Card(
        modifier = Modifier
            .width(130.dp)
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        border = androidx.compose.foundation.BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (isSelected) AmberPrimary else Color.Transparent, CircleShape)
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

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = puppy.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Text(
                text = puppy.breedMix,
                style = MaterialTheme.typography.labelSmall,
                color = TealSecondary,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "${puppy.coatColor.displayNameKr} | ${puppy.earType.displayNameKr}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun PedigreeConnectorCanvas(
    childrenCount: Int,
    modifier: Modifier = Modifier
) {
    val strokeColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    val accentColor = AmberPrimary

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Vertical line down from parents meeting point
        val topX = width / 2f
        val startY = 0f
        val midY = height * 0.5f
        val bottomY = height

        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

        // Line down from parents
        drawLine(
            color = strokeColor,
            start = Offset(topX, startY),
            end = Offset(topX, midY),
            strokeWidth = 4f
        )

        // Center dot
        drawCircle(
            color = accentColor,
            radius = 6f,
            center = Offset(topX, midY)
        )

        // Horizontal branch if children exist
        if (childrenCount > 0) {
            val leftX = width * 0.15f
            val rightX = width * 0.85f

            drawLine(
                color = strokeColor,
                start = Offset(leftX, midY),
                end = Offset(rightX, midY),
                strokeWidth = 3f,
                pathEffect = pathEffect
            )

            // Line down to children level
            drawLine(
                color = strokeColor,
                start = Offset(topX, midY),
                end = Offset(topX, bottomY),
                strokeWidth = 4f
            )
        }
    }
}

@Composable
fun InheritedTraitRow(
    traitName: String,
    resultText: String,
    motherGenotype: String,
    fatherGenotype: String,
    childGenotype: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = traitName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = AmberPrimary.copy(alpha = 0.2f)
            ) {
                Text(
                    text = resultText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = AmberPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = motherGenotype,
                fontSize = 11.sp,
                color = RoseMother,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = fatherGenotype,
                fontSize = 11.sp,
                color = BlueFather,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "↳ 자식 유전자: $childGenotype",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TealSecondary
        )
    }
}
