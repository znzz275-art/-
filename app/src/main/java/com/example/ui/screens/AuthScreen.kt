package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsSoccer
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.CardBorderLight
import com.example.ui.theme.RoyalTextDark
import com.example.ui.theme.ZamalekGold
import com.example.ui.theme.ZamalekRed
import com.example.ui.theme.ZamalekRedDark
import com.example.ui.theme.ZamalekWhite
import com.example.ui.viewmodel.AuthUiState
import com.example.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(1) } // 0: Login, 1: Register

    // Form fields
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var badgeTitle by remember { mutableStateOf("صحفي بالقلعة البيضاء") }
    var bio by remember { mutableStateOf("") }

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthUiState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                authViewModel.resetState()
                onAuthSuccess()
            }
            is AuthUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                authViewModel.resetState()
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
                                text = if (selectedTabIndex == 0) "تسجيل الدخول" else "إنشاء حساب جديد",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Zamalek Branding Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = ZamalekRed),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(ZamalekWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsSoccer,
                            contentDescription = null,
                            tint = ZamalekRed,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = "تطبيق أخبار نادي الزمالك",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ZamalekWhite
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "حسابك الشخصي لنشر الأخبار والتفاعل مع الجمهور",
                            fontSize = 12.sp,
                            color = ZamalekGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tabs for Login / Register
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = ZamalekWhite,
                contentColor = ZamalekRed,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = ZamalekRed,
                        height = 3.dp
                    )
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, CardBorderLight, RoundedCornerShape(10.dp))
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = {
                        Text(
                            text = "تسجيل الدخول",
                            fontSize = 14.sp,
                            fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTabIndex == 0) ZamalekRed else RoyalTextDark
                        )
                    },
                    modifier = Modifier.testTag("tab_login")
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = {
                        Text(
                            text = "إنشاء حساب جديد",
                            fontSize = 14.sp,
                            fontWeight = if (selectedTabIndex == 1) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTabIndex == 1) ZamalekRed else RoyalTextDark
                        )
                    },
                    modifier = Modifier.testTag("tab_register")
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (selectedTabIndex == 1) {
                // Register Form
                Text(
                    text = "الاسم بالكامل (الاسم الذي يظهر على مقالاتك)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    placeholder = { Text("مثال: أحمد عبد الله") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = ZamalekRed)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZamalekRed,
                        unfocusedBorderColor = CardBorderLight,
                        focusedContainerColor = ZamalekWhite,
                        unfocusedContainerColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_register_fullname")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "اسم المستخدم (معرف الحساب)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    placeholder = { Text("مثال: ahmed_zamalek") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, tint = ZamalekRed)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZamalekRed,
                        unfocusedBorderColor = CardBorderLight,
                        focusedContainerColor = ZamalekWhite,
                        unfocusedContainerColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_register_username")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "البريد الإلكتروني",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("example@zamalek.com") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = ZamalekRed)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZamalekRed,
                        unfocusedBorderColor = CardBorderLight,
                        focusedContainerColor = ZamalekWhite,
                        unfocusedContainerColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_register_email")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "كلمة المرور",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("••••••••") },
                    visualTransformation = PasswordVisualTransformation(),
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = ZamalekRed)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZamalekRed,
                        unfocusedBorderColor = CardBorderLight,
                        focusedContainerColor = ZamalekWhite,
                        unfocusedContainerColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_register_password")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "المسمى/الصفة الصحفية",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = badgeTitle,
                    onValueChange = { badgeTitle = it },
                    placeholder = { Text("صحفي معتمد / محرر رياضي") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Badge, contentDescription = null, tint = ZamalekRed)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZamalekRed,
                        unfocusedBorderColor = CardBorderLight,
                        focusedContainerColor = ZamalekWhite,
                        unfocusedContainerColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        authViewModel.register(
                            fullName = fullName,
                            username = username,
                            email = email,
                            password = password,
                            badgeTitle = badgeTitle,
                            bio = bio
                        )
                    },
                    enabled = authState !is AuthUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ZamalekRed,
                        contentColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_submit_register")
                ) {
                    if (authState is AuthUiState.Loading) {
                        CircularProgressIndicator(color = ZamalekWhite, modifier = Modifier.size(22.dp))
                    } else {
                        Text(text = "إنشاء الحساب والبدء في النشر", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Login Form
                Text(
                    text = "اسم المستخدم أو البريد الإلكتروني",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    placeholder = { Text("أدخل اسم المستخدم") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = ZamalekRed)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZamalekRed,
                        unfocusedBorderColor = CardBorderLight,
                        focusedContainerColor = ZamalekWhite,
                        unfocusedContainerColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_login_username")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "كلمة المرور",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalTextDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("••••••••") },
                    visualTransformation = PasswordVisualTransformation(),
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = ZamalekRed)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZamalekRed,
                        unfocusedBorderColor = CardBorderLight,
                        focusedContainerColor = ZamalekWhite,
                        unfocusedContainerColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_login_password")
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        authViewModel.login(username, password)
                    },
                    enabled = authState !is AuthUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ZamalekRed,
                        contentColor = ZamalekWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_submit_login")
                ) {
                    if (authState is AuthUiState.Loading) {
                        CircularProgressIndicator(color = ZamalekWhite, modifier = Modifier.size(22.dp))
                    } else {
                        Text(text = "تسجيل الدخول", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
