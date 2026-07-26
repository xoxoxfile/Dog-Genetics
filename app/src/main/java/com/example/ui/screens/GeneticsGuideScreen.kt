package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.TealSecondary

@Composable
fun GeneticsGuideScreen() {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = AmberContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "📚 강아지 멘델 유전학 가이드 (Dog Genetics Guide)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = OnAmberContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "개의 털색, 귀 모양, 털 질감, 체구 결정 유전 법칙을 알기 쉽게 정리했습니다.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnAmberContainer.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        GuideItem(
            title = "1. 모색 발현 유전자 (Extension Locus - E / e)",
            description = "• E (우성): 멜라닌 색소 정상 발현 (블랙, 브라운 털 발현 가능)\n• e (열성): 열성 적색/황색 유전자. e/e 동형접합 시 골든 리트리버나 파운 모색 발현!",
            tag = "우성 E vs 열성 e"
        )

        Spacer(modifier = Modifier.height(12.dp))

        GuideItem(
            title = "2. 피그먼트 색상 유전자 (Black/Brown Locus - B / b)",
            description = "• B (우성): 블랙 멜라닌 피그먼트 생성\n• b (열성): 초콜릿/브라운 피그먼트 변형. b/b 일 경우 초콜릿 푸들, 코카스파니엘 브라운 모색!",
            tag = "우성 B vs 열성 b"
        )

        Spacer(modifier = Modifier.height(12.dp))

        GuideItem(
            title = "3. 귀 형태 유전자 (Ear Locus - Ep / ef)",
            description = "• Ep (우성): 뾰족하게 섰는 귀 (시베리안 허스키, 시바견, 코기)\n• ef (열성): 늘어진 귀 (리트리버, 푸들, 비글)\n• Ep/ef 헤테로 접합 시 반쯤 접힌 귀가 될 수 있습니다.",
            tag = "우성 Ep vs 열성 ef"
        )

        Spacer(modifier = Modifier.height(12.dp))

        GuideItem(
            title = "4. 털 곱슬 유전자 (Kinky/Curly Fur - Cu / cu)",
            description = "• Cu (우성): 곱슬모/웨이브모 (푸들, 비숑, 포메라니안)\n• cu (열성): 직모\n• Cu/cu 접합 시 푸들 믹스(골든두들, 말티푸)처럼 매력적인 웨이브 코트 탄생!",
            tag = "우성 Cu vs 열성 cu"
        )

        Spacer(modifier = Modifier.height(12.dp))

        GuideItem(
            title = "5. 머늘 얼룩 패턴 (Merle Locus - M / m)",
            description = "• M (우성): 신비로운 은빛/대리석 얼룩 패턴\n• m (열성): 단색 또는 일반 패턴\n• M/M (더블 머늘)은 청력/시력 영향 위험이 있어 실제 번식 시 피해야 하는 유전자입니다.",
            tag = "우성 M vs 열성 m"
        )
    }
}

@Composable
fun GuideItem(title: String, description: String, tag: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = TealSecondary.copy(alpha = 0.15f)
            ) {
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = TealSecondary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }
    }
}
