package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CoatColor
import com.example.data.model.DogParent
import com.example.data.model.DogSize
import com.example.data.model.DogTemperament
import com.example.data.model.EarType
import com.example.data.model.FurTexture
import com.example.data.model.Genotype
import com.example.data.model.PhenotypeProbabilityDashboardData
import com.example.data.model.TraitProbability
import com.example.genetics.GeneticsEngine
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.TealSecondary

@Composable
fun TraitProbabilityDashboard(
    mother: DogParent,
    father: DogParent,
    modifier: Modifier = Modifier
) {
    val dashboardData = remember(mother.genotype, father.genotype) {
        GeneticsEngine.calculatePhenotypeProbabilities(mother.genotype, father.genotype)
    }

    var selectedTraitIndex by remember { mutableIntStateOf(0) }
    val categories = listOf("전체 요약", "🎨 모색", "👂 귀 모양", "🦮 털 질감", "📐 체구 크기", "🧠 성격")

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AmberContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            tint = AmberPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "📊 자식 강아지 형질 확률 대시보드",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "엄마(${mother.name}) × 아빠(${father.name}) 유전자 분석",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Category Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(categories) { index, title ->
                    FilterChip(
                        selected = selectedTraitIndex == index,
                        onClick = { selectedTraitIndex = index },
                        label = { Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Content depending on tab
            when (selectedTraitIndex) {
                0 -> OverviewTraitSummary(dashboardData = dashboardData)
                1 -> TraitCategoryBarChartSection(
                    title = "🎨 모색 (Coat Color) 확률 분포",
                    items = dashboardData.coatColorProbabilities,
                    getLabel = { (it as CoatColor).displayNameKr },
                    getColor = { Color((it as CoatColor).hexColor) }
                )
                2 -> TraitCategoryBarChartSection(
                    title = "👂 귀 모양 (Ear Type) 확률 분포",
                    items = dashboardData.earTypeProbabilities,
                    getLabel = { (it as EarType).displayNameKr },
                    getColor = { TealSecondary }
                )
                3 -> TraitCategoryBarChartSection(
                    title = "🦮 털 질감 (Fur Texture) 확률 분포",
                    items = dashboardData.furTextureProbabilities,
                    getLabel = { (it as FurTexture).displayNameKr },
                    getColor = { AmberPrimary }
                )
                4 -> {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    TraitCategoryBarChartSection(
                        title = "📐 예상 체구 (Adult Size) 확률 분포",
                        items = dashboardData.sizeProbabilities,
                        getLabel = { (it as DogSize).displayNameKr },
                        getColor = { primaryColor }
                    )
                }
                5 -> {
                    val secondaryColor = MaterialTheme.colorScheme.secondary
                    TraitCategoryBarChartSection(
                        title = "🧠 성격 및 기질 (Temperament) 확률 분포",
                        items = dashboardData.temperamentProbabilities,
                        getLabel = { "${(it as DogTemperament).emoji} ${(it as DogTemperament).displayNameKr}" },
                        getColor = { secondaryColor }
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewTraitSummary(
    dashboardData: PhenotypeProbabilityDashboardData
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Quick Highlight Card
        val topColor = dashboardData.coatColorProbabilities.firstOrNull()
        val topEar = dashboardData.earTypeProbabilities.firstOrNull()
        val topFur = dashboardData.furTextureProbabilities.firstOrNull()
        val topSize = dashboardData.sizeProbabilities.firstOrNull()
        val topTemp = dashboardData.temperamentProbabilities.firstOrNull()

        Surface(
            color = AmberContainer.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = AmberPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "💡 가장 유력한(우성) 자식 형질 조합",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberPrimary
                    )
                    Text(
                        text = "• 모색: ${topColor?.phenotype?.displayNameKr ?: ""} (${topColor?.probabilityPercent?.toInt() ?: 0}%)\n" +
                                "• 귀: ${topEar?.phenotype?.displayNameKr ?: ""} (${topEar?.probabilityPercent?.toInt() ?: 0}%)\n" +
                                "• 털: ${topFur?.phenotype?.displayNameKr ?: ""} (${topFur?.probabilityPercent?.toInt() ?: 0}%)\n" +
                                "• 체구: ${topSize?.phenotype?.displayNameKr ?: ""} (${topSize?.probabilityPercent?.toInt() ?: 0}%)\n" +
                                "• 성격: ${topTemp?.phenotype?.emoji ?: ""} ${topTemp?.phenotype?.displayNameKr ?: ""} (${topTemp?.probabilityPercent?.toInt() ?: 0}%)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Mini charts for each trait
        TraitMiniDistributionRow(
            title = "🎨 모색 확률",
            items = dashboardData.coatColorProbabilities.map {
                MiniTraitBarItem(it.phenotype.displayNameKr, it.probabilityPercent, Color(it.phenotype.hexColor))
            }
        )

        TraitMiniDistributionRow(
            title = "👂 귀 모양 확률",
            items = dashboardData.earTypeProbabilities.map {
                MiniTraitBarItem(it.phenotype.displayNameKr, it.probabilityPercent, TealSecondary)
            }
        )

        TraitMiniDistributionRow(
            title = "🦮 털 질감 확률",
            items = dashboardData.furTextureProbabilities.map {
                MiniTraitBarItem(it.phenotype.displayNameKr, it.probabilityPercent, AmberPrimary)
            }
        )

        val tertiaryColor = MaterialTheme.colorScheme.tertiary
        TraitMiniDistributionRow(
            title = "📐 체구 크기 확률",
            items = dashboardData.sizeProbabilities.map {
                MiniTraitBarItem(it.phenotype.displayNameKr, it.probabilityPercent, tertiaryColor)
            }
        )

        val secondaryColor = MaterialTheme.colorScheme.secondary
        TraitMiniDistributionRow(
            title = "🧠 성격 기질 확률",
            items = dashboardData.temperamentProbabilities.map {
                MiniTraitBarItem("${it.phenotype.emoji} ${it.phenotype.displayNameKr}", it.probabilityPercent, secondaryColor)
            }
        )

    }
}

private data class MiniTraitBarItem(val label: String, val percent: Float, val color: Color)

@Composable
private fun TraitMiniDistributionRow(
    title: String,
    items: List<MiniTraitBarItem>
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items.forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(110.dp),
                        fontSize = 11.sp
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(item.percent / 100f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(item.color)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${item.percent.toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> TraitCategoryBarChartSection(
    title: String,
    items: List<TraitProbability<T>>,
    getLabel: (T) -> String,
    getColor: (T) -> Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        items.forEach { item ->
            val animatedPercent by animateFloatAsState(
                targetValue = item.probabilityPercent / 100f,
                animationSpec = tween(durationMillis = 600),
                label = "barAnimation"
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(getColor(item.phenotype))
                                    .border(1.dp, Color.Gray.copy(alpha = 0.3f), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = getLabel(item.phenotype),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Surface(
                            color = AmberContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "${item.probabilityPercent.toInt()}% (${item.ratioFraction})",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Progress Bar Graph
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedPercent)
                                .height(14.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(getColor(item.phenotype))
                        )
                    }

                    if (item.genotypeExamples.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "🧬 관련 유전자형: ${item.genotypeExamples.joinToString(", ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TraitProbabilityDialog(
    mother: DogParent,
    father: DogParent,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🧬 자식 강아지 형질 출현 확률 분석",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "닫기")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TraitProbabilityDashboard(
                    mother = mother,
                    father = father
                )
            }
        }
    }
}
