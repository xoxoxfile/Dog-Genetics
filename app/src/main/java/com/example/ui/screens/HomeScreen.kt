package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.DogParent
import com.example.data.model.Gender
import com.example.data.model.Offspring
import com.example.data.model.PunnettSquareItem
import androidx.compose.material.icons.filled.AccountTree
import com.example.ui.components.DogCard
import com.example.ui.components.MutationControlCard
import com.example.ui.components.PedigreeDialog
import com.example.ui.components.PunnettSquareView
import com.example.ui.components.TraitProbabilityDashboard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.TealSecondary

import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import com.example.ui.theme.RoseMother
import com.example.ui.theme.BlueFather

@Composable
fun HomeScreen(
    selectedMother: DogParent,
    selectedFather: DogParent,
    currentOffspring: Offspring?,
    punnettItems: List<PunnettSquareItem>,
    isSynthesizing: Boolean,
    mutationRatePercent: Float,
    onMutationRateChange: (Float) -> Unit,
    onOpenParentSelector: (Gender) -> Unit,
    onSynthesizeClick: () -> Unit,
    onSaveToKennelClick: (Offspring) -> Unit,
    onPromoteAndSelectParent: (Offspring, Gender) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {

        // Parent Dogs Selector Row
        Text(
            text = "1. 부모개 (Parent Dogs) 선택",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DogCard(
                dog = selectedMother,
                onChangeClick = { onOpenParentSelector(Gender.MOTHER) },
                modifier = Modifier.weight(1f)
            )

            DogCard(
                dog = selectedFather,
                onChangeClick = { onOpenParentSelector(Gender.FATHER) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mutation Probability Control Card
        MutationControlCard(
            mutationRatePercent = mutationRatePercent,
            onMutationRateChange = onMutationRateChange
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Big Synthesize Button
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.02f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )

        Button(
            onClick = onSynthesizeClick,
            enabled = !isSynthesizing,
            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .scale(if (isSynthesizing) 1f else scale)
                .testTag("synthesize_button")
        ) {
            if (isSynthesizing) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = "유전자 교배 및 사진 합성 중...", fontWeight = FontWeight.Bold)
            } else {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "합성")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "✨ 사진 합성 & 새로운 강아지 탄생!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isSynthesizing) {
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = AmberPrimary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Live Trait Probability Dashboard
        TraitProbabilityDashboard(
            mother = selectedMother,
            father = selectedFather
        )

        Spacer(modifier = Modifier.height(24.dp))


        // Offspring Result View
        AnimatedVisibility(
            visible = currentOffspring != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
        ) {
            currentOffspring?.let { offspring ->
                Column {
                    Text(
                        text = "2. 교배 결과 (Offspring Result)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OffspringResultCard(
                        offspring = offspring,
                        mother = selectedMother,
                        father = selectedFather,
                        onSaveToKennelClick = {
                            onSaveToKennelClick(offspring)
                            Toast.makeText(context, "견사(Kennel)에 저장되었습니다! 🐾", Toast.LENGTH_SHORT).show()
                        },
                        onRerollClick = onSynthesizeClick,
                        onPromoteAndSelectParent = onPromoteAndSelectParent
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Punnett Square
                    PunnettSquareView(items = punnettItems)
                }
            }
        }
    }
}

@Composable
fun OffspringResultCard(
    offspring: Offspring,
    mother: DogParent,
    father: DogParent,
    onSaveToKennelClick: () -> Unit,
    onRerollClick: () -> Unit,
    onPromoteAndSelectParent: (Offspring, Gender) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    var showPedigreeDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // If mutated, show glowing Mutation Banner
            offspring.mutation?.let { mut ->
                if (mut.isMutated) {
                    val badgeColor = Color(mut.rarity.badgeColorHex)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = badgeColor.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(2.dp, badgeColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "✨ [${mut.rarity.displayNameKr}] ${mut.name}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = badgeColor
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mut.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Synthesized Puppy Photo
            val borderColor = if (offspring.mutation?.isMutated == true) Color(offspring.mutation.rarity.badgeColorHex) else AmberPrimary
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(3.dp, borderColor, RoundedCornerShape(20.dp))
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                val modelData = if (offspring.photoUri.startsWith("/")) "file://${offspring.photoUri}" else offspring.photoUri
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(modelData)
                        .crossfade(true)
                        .build(),
                    contentDescription = offspring.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = painterResource(id = android.R.drawable.ic_menu_gallery)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Puppy Name
            Text(
                text = "🎉 ${offspring.name}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Breed Mix & Generation Badges
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = TealSecondary.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TealSecondary)
                ) {
                    Text(
                        text = offspring.breedMix,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TealSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF9C27B0).copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF9C27B0))
                ) {
                    Text(
                        text = "F${offspring.generation} 세대",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF9C27B0),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Trait Badges Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TraitDetailBox("모색", offspring.coatColor.displayNameKr)
                TraitDetailBox("귀 형태", offspring.earType.displayNameKr.take(6))
                TraitDetailBox("털 질감", offspring.furTexture.displayNameKr.take(6))
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Trait Description Text
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = offspring.traitsDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp),
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // View Pedigree Tree Button
            Button(
                onClick = { showPedigreeDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "🌳 부모-자식 가계도 (Pedigree Tree) 보기", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSaveToKennelClick,
                    colors = ButtonDefaults.buttonColors(containerColor = TealSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_to_kennel_button")
                ) {
                    Icon(imageVector = Icons.Default.Bookmark, contentDescription = "저장")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "견사(Kennel) 저장", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onRerollClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Casino, contentDescription = "재시뮬레이션")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "다른 자식 강아지", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Next Generation Breeding Action Section
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AmberPrimary.copy(alpha = 0.08f),
                border = androidx.compose.foundation.BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "⚡ 이 강아지로 다음 세대(F${offspring.generation + 1}) 교배 이어하기",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onPromoteAndSelectParent(offspring, Gender.MOTHER)
                                Toast.makeText(context, "${offspring.name} 엄마개 선택 완료! 다음 세대 교배 준비 🐾", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoseMother),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Female, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "♀️ 엄마개로 교배", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                onPromoteAndSelectParent(offspring, Gender.FATHER)
                                Toast.makeText(context, "${offspring.name} 아빠개 선택 완료! 다음 세대 교배 준비 🐾", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BlueFather),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Male, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "♂️ 아빠개로 교배", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showPedigreeDialog) {
        PedigreeDialog(
            mother = mother,
            father = father,
            offspringList = listOf(offspring),
            onDismiss = { showPedigreeDialog = false }
        )
    }
}

@Composable
fun TraitDetailBox(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}
