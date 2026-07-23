package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.components.AdBannerCard
import com.example.ui.theme.CardBorderLight
import com.example.ui.theme.RoyalTextDark
import com.example.ui.theme.ZamalekGold
import com.example.ui.theme.ZamalekRed
import com.example.ui.theme.ZamalekRedDark
import com.example.ui.theme.ZamalekWhite
import com.example.ui.viewmodel.NewsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
    articleId: Long,
    newsViewModel: NewsViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val articleFlow = remember(articleId) { newsViewModel.getArticleFlow(articleId) }
    val article by articleFlow.collectAsStateWithLifecycle(initialValue = null)
    val ad by newsViewModel.currentArticleAd.collectAsStateWithLifecycle()

    var fontSizeMultiplier by remember { mutableStateOf(1.0f) }
    var isLiked by remember { mutableStateOf(false) }

    LaunchedEffect(articleId) {
        newsViewModel.incrementArticleViews(articleId)
        newsViewModel.loadAdForArticle()
    }

    Scaffold(
        topBar = {
            Surface(shadowElevation = 3.dp) {
                Column {
                    // Zamalek Dual Red Accent Stripe
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(ZamalekRed)
                    ) {}

                    TopAppBar(
                        title = {
                            Text(
                                text = "تفاصيل المقالة الصحفية",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalTextDark
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier.testTag("btn_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = ZamalekRed
                                )
                            }
                        },
                        actions = {
                            // Font scale toggle
                            IconButton(
                                onClick = {
                                    fontSizeMultiplier = if (fontSizeMultiplier >= 1.3f) 0.9f else fontSizeMultiplier + 0.15f
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FormatSize,
                                    contentDescription = "تكبير الخط",
                                    tint = RoyalTextDark
                                )
                            }

                            // Share article
                            IconButton(
                                onClick = {
                                    article?.let { item ->
                                        val sendIntent: Intent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, "${item.title}\n\n${item.publishedDateFormatted}\n\nتطبيق أخبار الزمالك الملكي")
                                            type = "text/plain"
                                        }
                                        val shareIntent = Intent.createChooser(sendIntent, null)
                                        context.startActivity(shareIntent)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "مشاركة",
                                    tint = ZamalekRed
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        val currentArticle = article

        if (currentArticle == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "جاري تحميل تفاصيل الخبر...",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Category Tag & Date/Time Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .background(ZamalekRed, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = currentArticle.category,
                            color = ZamalekWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "التاريخ",
                            tint = ZamalekRed,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = currentArticle.publishedDateFormatted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "الساعة",
                            tint = ZamalekRed,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = currentArticle.publishedTimeFormatted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ZamalekRed
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Headline Article Title (عنوان الخبر)
                Text(
                    text = currentArticle.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = RoyalTextDark,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Author Card (بيانات كاتب/ناشر المقالة)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(ZamalekRedDark),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentArticle.authorName.take(1),
                                    color = ZamalekWhite,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = currentArticle.authorName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalTextDark
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "صحفي معتمد",
                                        tint = ZamalekGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = currentArticle.authorBadge,
                                    fontSize = 11.sp,
                                    color = ZamalekRed,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Views counter badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(
                                    ZamalekRed.copy(alpha = 0.08f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RemoveRedEye,
                                contentDescription = "قراءة",
                                tint = ZamalekRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${currentArticle.viewsCount}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ZamalekRed
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Article Image (الصورة الصحفية للمقال)
                Card(
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        AsyncImage(
                            model = currentArticle.imageUri,
                            contentDescription = currentArticle.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ZamalekRedDark)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "صورة خاصة بـ أخبار الزمالك الملكي - ${currentArticle.publishedDateFormatted}",
                                fontSize = 11.sp,
                                color = ZamalekWhite,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Full Article Body Layout (المقولة/المقال كاملاً زي المواقع الصحفية الحقيقية)
                Surface(
                    color = ZamalekWhite,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 1.dp,
                    border = CardDefaults.outlinedCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(20.dp)
                                    .background(ZamalekRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "نص المقالة الصحفية الكاملة",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ZamalekRed
                            )
                        }

                        Divider(
                            color = CardBorderLight,
                            thickness = 1.dp,
                            modifier = Modifier.padding(bottom = 14.dp)
                        )

                        // Render paragraphs cleanly
                        val paragraphs = currentArticle.content.split("\n\n")
                        paragraphs.forEachIndexed { index, para ->
                            if (para.isNotBlank()) {
                                Text(
                                    text = para.trim(),
                                    fontSize = (15 * fontSizeMultiplier).sp,
                                    lineHeight = (26 * fontSizeMultiplier).sp,
                                    color = RoyalTextDark,
                                    fontWeight = FontWeight.Normal
                                )
                                if (index < paragraphs.size - 1) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // SPONSORED ADVERTISEMENT BANNER (إعلان ممول على كل مقالة)
                Text(
                    text = "محتوى إعلاني ممول",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                AdBannerCard(ad = ad)

                Spacer(modifier = Modifier.height(20.dp))

                // Interactive Like & Engagement Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (!isLiked) {
                                isLiked = true
                                newsViewModel.likeArticle(currentArticle.id)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLiked) ZamalekRed else ZamalekWhite,
                            contentColor = if (isLiked) ZamalekWhite else ZamalekRed
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(ZamalekRed)
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("btn_like_article")
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "إعجاب",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isLiked) "تم الإعجاب (${currentArticle.likesCount + 1})" else "إعجاب بالمقال (${currentArticle.likesCount})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}
