package com.example.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.DogParent
import com.example.data.model.Gender
import com.example.ui.theme.BlueFather
import com.example.ui.theme.BlueFatherContainer
import com.example.ui.theme.RoseMother
import com.example.ui.theme.RoseMotherContainer

@Composable
fun DogCard(
    dog: DogParent,
    onChangeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMother = dog.gender == Gender.MOTHER
    val genderColor = if (isMother) RoseMother else BlueFather
    val genderBg = if (isMother) RoseMotherContainer else BlueFatherContainer
    val genderIcon = if (isMother) Icons.Default.Female else Icons.Default.Male
    val genderText = if (isMother) "엄마개 (Mother)" else "아빠개 (Father)"
    val testTagVal = if (isMother) "select_mother_button" else "select_father_button"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, genderColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Badge (Gender & Generation)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(genderBg)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = genderIcon,
                        contentDescription = genderText,
                        tint = genderColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isMother) "엄마개 ♀" else "아빠개 ♂",
                        style = MaterialTheme.typography.labelLarge,
                        color = genderColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                val genTag = if (dog.generation > 1) "F${dog.generation}" else "P1"
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (dog.generation > 1) Color(0xFF9C27B0) else genderColor
                ) {
                    Text(
                        text = genTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Image Container
            Box(
                modifier = Modifier
                    .size(105.dp)
                    .clip(CircleShape)
                    .border(3.dp, genderColor, CircleShape)
                    .background(Color.LightGray)
            ) {
                DogParentImage(
                    imageResName = dog.imageResName,
                    contentDescription = dog.name,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dog Name
            Text(
                text = dog.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Dog Breed Badge (Horizontal layout)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = genderColor.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, genderColor.copy(alpha = 0.4f))
            ) {
                Text(
                    text = dog.breedName,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = genderColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            // Key Trait Chips
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TraitChip(text = dog.coatColor.displayNameKr.take(3), color = Color(dog.coatColor.hexColor))
                Spacer(modifier = Modifier.width(3.dp))
                TraitChip(text = dog.earType.displayNameKr.take(3), color = genderColor)
                Spacer(modifier = Modifier.width(3.dp))
                TraitChip(text = "${dog.temperament.emoji}${dog.temperament.displayNameKr.take(2)}", color = genderColor)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Genotype snippet
            Text(
                text = "유전자: ${dog.genotype.extension} | ${dog.genotype.earGene}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Change Parent Button
            Button(
                onClick = onChangeClick,
                colors = ButtonDefaults.buttonColors(containerColor = genderColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .testTag(testTagVal)
            ) {
                Icon(
                    imageVector = Icons.Default.Cached,
                    contentDescription = "선택 변경",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "견종 / 부모개 변경", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DogParentImage(
    imageResName: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resId = context.resources.getIdentifier(imageResName, "drawable", context.packageName)

    if (resId != 0) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageResName)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            error = painterResource(id = android.R.drawable.ic_menu_report_image)
        )
    }
}

@Composable
fun TraitChip(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.15f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
