package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.DogParent
import com.example.data.model.Offspring
import com.example.ui.components.MutationControlCard
import com.example.ui.components.PedigreeDialog
import com.example.ui.components.TraitProbabilityDialog

import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.TealSecondary

@Composable
fun LitterSimulatorScreen(
    selectedMother: DogParent,
    selectedFather: DogParent,
    currentLitter: List<Offspring>,
    isSynthesizing: Boolean,
    mutationRatePercent: Float,
    onMutationRateChange: (Float) -> Unit,
    onSimulateLitterClick: () -> Unit,
    onSavePuppyClick: (Offspring) -> Unit
) {
    val context = LocalContext.current
    var showPedigreeTree by remember { mutableStateOf(false) }
    var showProbabilityDialog by remember { mutableStateOf(false) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🐾 한 리터 (Litter / 한 배 강아지) 시뮬레이션",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "엄마개(${selectedMother.name}) x 아빠개(${selectedFather.name}) 사이에서 태어난 4마리 형제 강아지들의 다양한 유전적 차이를 한눈에 확인하세요!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Mutation Control Card
        MutationControlCard(
            mutationRatePercent = mutationRatePercent,
            onMutationRateChange = onMutationRateChange
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Action Button
        Button(
            onClick = onSimulateLitterClick,
            enabled = !isSynthesizing,
            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isSynthesizing) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "4마리 형제 강아지 유전 합성 중...")
            } else {
                Icon(imageVector = Icons.Default.Casino, contentDescription = "시뮬레이션")
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "🎲 한 배(4마리) 강아지들 시뮬레이션 생성", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Probability Dashboard Button
        Button(
            onClick = { showProbabilityDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Default.BarChart, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "📊 자식 강아지 형질 출현 확률 분석 대시보드", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (currentLitter.isNotEmpty()) {

            Button(
                onClick = { showPedigreeTree = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "🌳 한 배(4마리) 형제 혈통 가계도 보기", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (currentLitter.isEmpty() && !isSynthesizing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "상단의 버튼을 눌러 4마리 형제 강아지 탄생을 시뮬레이션 해보세요!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(currentLitter) { puppy ->
                    PuppyLitterCard(
                        puppy = puppy,
                        onSaveClick = {
                            onSavePuppyClick(puppy)
                            Toast.makeText(context, "${puppy.name} 저장이 완료되었습니다!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        if (showPedigreeTree) {
            PedigreeDialog(
                mother = selectedMother,
                father = selectedFather,
                offspringList = currentLitter,
                onDismiss = { showPedigreeTree = false }
            )
        }

        if (showProbabilityDialog) {
            TraitProbabilityDialog(
                mother = selectedMother,
                father = selectedFather,
                onDismiss = { showProbabilityDialog = false }
            )
        }
    }
}


@Composable
fun PuppyLitterCard(
    puppy: Offspring,
    onSaveClick: () -> Unit
) {
    val context = LocalContext.current
    val isMutated = puppy.mutation?.isMutated == true
    val badgeColor = if (isMutated) Color(puppy.mutation!!.rarity.badgeColorHex) else AmberPrimary

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (isMutated) androidx.compose.foundation.BorderStroke(2.dp, badgeColor) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isMutated) 6.dp else 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .border(2.dp, badgeColor, CircleShape)
                    .background(Color.LightGray)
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

            if (isMutated) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor)
                ) {
                    Text(
                        text = "✨ [${puppy.mutation!!.rarity.displayNameKr.take(2)}] 돌연변이",
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = puppy.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = TealSecondary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = puppy.coatColor.displayNameKr,
                        style = MaterialTheme.typography.labelSmall,
                        color = TealSecondary,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF9C27B0).copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "F${puppy.generation}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9C27B0),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "귀: ${puppy.earType.displayNameKr.take(3)} | ${puppy.temperament.emoji}${puppy.temperament.displayNameKr}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                fontSize = 10.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            IconButton(
                onClick = onSaveClick,
                modifier = Modifier
                    .size(36.dp)
                    .background(AmberPrimary, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.BookmarkAdd,
                    contentDescription = "저장",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
