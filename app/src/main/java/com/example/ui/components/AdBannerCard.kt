package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.AdEntity
import com.example.ui.theme.RoyalTextDark
import com.example.ui.theme.ZamalekGold
import com.example.ui.theme.ZamalekRed
import com.example.ui.theme.ZamalekWhite

@Composable
fun AdBannerCard(
    ad: AdEntity?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentAd = ad ?: AdEntity(
        sponsorName = "متجر الزمالك الرسمي",
        title = "احصل على القميص الملكي الرسمي بخصم 30%",
        description = "تشكيلة الملابس الرياضية الرسمية متوفرة الآن لعشاق الفارس الأبيض.",
        imageUrl = "",
        ctaText = "تسوق الآن",
        targetUrl = "https://www.zamaleksc.com",
        badgeText = "إعلان راعي رسمي"
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = ZamalekWhite
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ZamalekGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .testTag("card_ad_banner")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Ad Badge Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ZamalekGold.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "إعلان",
                        tint = ZamalekRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = currentAd.badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ZamalekRed
                    )
                }
                Text(
                    text = currentAd.sponsorName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = RoyalTextDark.copy(alpha = 0.7f)
                )
            }

            // Image if present
            if (currentAd.imageUrl.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    AsyncImage(
                        model = currentAd.imageUrl,
                        contentDescription = "صورة الإعلان",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Content & CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = currentAd.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentAd.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(currentAd.targetUrl))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Fallback web click
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ZamalekRed,
                        contentColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                ) {
                    Text(
                        text = currentAd.ctaText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
