package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.local.UserEntity
import com.example.ui.theme.CardBorderLight
import com.example.ui.theme.RoyalTextDark
import com.example.ui.theme.ZamalekGold
import com.example.ui.theme.ZamalekRed
import com.example.ui.theme.ZamalekRedDark
import com.example.ui.theme.ZamalekWhite
import com.example.ui.viewmodel.NewsViewModel
import com.example.ui.viewmodel.PublishUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateArticleScreen(
    newsViewModel: NewsViewModel,
    currentUser: UserEntity?,
    onBackClick: () -> Unit,
    onPublishSuccess: (Long) -> Unit,
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val publishState by newsViewModel.publishUiState.collectAsStateWithLifecycle()

    val arabicLocale = remember { Locale("ar") }
    val now = remember { Date() }
    val defaultDateFormat = remember { SimpleDateFormat("EEEE d MMMM yyyy", arabicLocale) }
    val defaultTimeFormat = remember { SimpleDateFormat("hh:mm a", arabicLocale) }

    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("الفريق الأول") }
    var content by remember { mutableStateOf("") }
    var customDate by remember { mutableStateOf(defaultDateFormat.format(now)) }
    var customTime by remember { mutableStateOf(defaultTimeFormat.format(now)) }
    var selectedImageUri by remember { mutableStateOf("") }

    val categories = listOf(
        "الفريق الأول",
        "الصفقات الجديدة",
        "كرة السلة",
        "ألعاب الصالات",
        "تصريحات الإدارة",
        "البطولات الإفريقية"
    )

    // Preset Zamalek High-Res Images
    val pkg = context.packageName
    val presetImages = listOf(
        "android.resource://$pkg/drawable/img_zamalek_hero_1784841978349",
        "android.resource://$pkg/drawable/img_zamalek_match_1784841989308",
        "android.resource://$pkg/drawable/img_ad_banner_1784842000682"
    )

    // Default image if none selected
    LaunchedEffect(Unit) {
        if (selectedImageUri.isEmpty() && presetImages.isNotEmpty()) {
            selectedImageUri = presetImages[0]
        }
    }

    // Photo picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it.toString()
        }
    }

    LaunchedEffect(publishState) {
        when (val state = publishState) {
            is PublishUiState.Success -> {
                Toast.makeText(context, "تم نشر الخبر بنجاح على التطبيق!", Toast.LENGTH_SHORT).show()
                newsViewModel.resetPublishState()
                onPublishSuccess(state.articleId)
            }
            is PublishUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                newsViewModel.resetPublishState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            Surface(shadowElevation = 3.dp) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(ZamalekRed)
                    ) {}
                    TopAppBar(
                        title = {
                            Text(
                                text = "نشر خبر صحفي جديد",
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
        if (currentUser == null) {
            // Must be logged in to publish
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ZamalekWhite),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(ZamalekRed.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = ZamalekRed,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "تسجيل الحساب مطلوب للنشر",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalTextDark
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "لكي تتمكن من نشر الخبر بصورتك واسمك وحسابك الشخصي، يرجى إنشاء حساب جديد أو تسجيل الدخول.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onNavigateToAuth,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ZamalekRed,
                                contentColor = ZamalekWhite
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("btn_go_to_login")
                        ) {
                            Text(text = "إنشاء حساب / تسجيل الدخول الآن", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Author Banner Tag
                Card(
                    colors = CardDefaults.cardColors(containerColor = ZamalekRedDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(ZamalekWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentUser.fullName.take(1),
                                color = ZamalekRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ينشر الآن بحسابك الشخصي: ${currentUser.fullName}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ZamalekWhite
                            )
                            Text(
                                text = "@${currentUser.username} • ${currentUser.badgeTitle}",
                                fontSize = 11.sp,
                                color = ZamalekGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title Input Field
                Text(
                    text = "عنوان الخبر (العنوان الرئيسي)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("مثال: الزمالك يختتم تدريباته لمواجهة القمة بصفوف مكتملة") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZamalekRed,
                        unfocusedBorderColor = CardBorderLight,
                        focusedContainerColor = ZamalekWhite,
                        unfocusedContainerColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_article_title")
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Category Selection
                Text(
                    text = "تصنيف الخبر",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val isSelected = cat == selectedCategory
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) ZamalekRed else ZamalekWhite)
                                .border(
                                    1.dp,
                                    if (isSelected) ZamalekRed else CardBorderLight,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                color = if (isSelected) ZamalekWhite else RoyalTextDark,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Date and Time Fields
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تاريخ النشر",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalTextDark,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        OutlinedTextField(
                            value = customDate,
                            onValueChange = { customDate = it },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = ZamalekRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ZamalekRed,
                                unfocusedBorderColor = CardBorderLight,
                                focusedContainerColor = ZamalekWhite,
                                unfocusedContainerColor = ZamalekWhite
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ساعة النشر",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalTextDark,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        OutlinedTextField(
                            value = customTime,
                            onValueChange = { customTime = it },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = ZamalekRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ZamalekRed,
                                unfocusedBorderColor = CardBorderLight,
                                focusedContainerColor = ZamalekWhite,
                                unfocusedContainerColor = ZamalekWhite
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Image Selection Section
                Text(
                    text = "صورة الخبر الصحفية",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // Preview Selected Image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ZamalekRed.copy(alpha = 0.05f))
                        .border(1.dp, CardBorderLight, RoundedCornerShape(12.dp))
                ) {
                    if (selectedImageUri.isNotEmpty()) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "صورة الخبر",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = ZamalekRed,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "اختر صورة الخبر من الاستوديو أو القائمة التوضيحية",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ZamalekRed,
                            contentColor = ZamalekWhite
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("btn_select_device_photo")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "رفع صورة من جهازك", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "أو اختر صورة جاهزة:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Preset Images Selector Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(presetImages) { uri ->
                        val isSelected = uri == selectedImageUri
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    if (isSelected) 3.dp else 1.dp,
                                    if (isSelected) ZamalekRed else CardBorderLight,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedImageUri = uri }
                        ) {
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(ZamalekRed.copy(alpha = 0.4f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "محدد",
                                        tint = ZamalekWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Article Body Content Input (النص الكامل للمقالة)
                Text(
                    text = "نص المقالة كاملاً (المقولة والتقرير الصحفي)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = {
                        Text(
                            text = "اكتب هنا تفاصيل الخبر كاملة بالفقرات والتفاصيل الصحفية...",
                            fontSize = 13.sp
                        )
                    },
                    minLines = 8,
                    maxLines = 15,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZamalekRed,
                        unfocusedBorderColor = CardBorderLight,
                        focusedContainerColor = ZamalekWhite,
                        unfocusedContainerColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_article_content")
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Submit Button
                Button(
                    onClick = {
                        newsViewModel.publishNewsArticle(
                            currentUser = currentUser,
                            title = title,
                            category = selectedCategory,
                            imageUri = selectedImageUri,
                            content = content,
                            customDate = customDate,
                            customTime = customTime
                        )
                    },
                    enabled = publishState !is PublishUiState.Publishing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ZamalekRed,
                        contentColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_publish_article")
                ) {
                    if (publishState is PublishUiState.Publishing) {
                        CircularProgressIndicator(
                            color = ZamalekWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Publish,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "نشر الخبر الآن على الموقع",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}
