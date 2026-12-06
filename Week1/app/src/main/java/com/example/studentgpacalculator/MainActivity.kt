package com.example.studentgreeting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StudentGreetingScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentGreetingScreen(modifier: Modifier = Modifier) {
    // تعریف وضعیت‌ها (State) با فرمول طلایی
    var studentNameInput by remember { mutableStateOf("") }
    var displayedGreeting by remember { mutableStateOf("") }
    var hasError by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)), // رنگ زمینه بسیار آرام Slate
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // آیکون بالای صفحه
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Student Icon",
                    modifier = Modifier.size(56.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                // عنوان اصلی
                Text(
                    text = "برنامه‌نویسی موبایل اندروید",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )

                Text(
                    text = "لطفاً برای ورود به سامانه، نام خود را وارد کنید:",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )

                // فیلد دریافت نام
                OutlinedTextField(
                    value = studentNameInput,
                    onValueChange = {
                        studentNameInput = it
                        if (hasError && it.isNotBlank()) hasError = false
                    },
                    label = { Text("نام و نام خانوادگی") },
                    placeholder = { Text("مثال: فرهاد رضایی") },
                    singleLine = true,
                    isError = hasError,
                    supportingText = {
                        if (hasError) {
                            Text(
                                text = "وارد کردن نام الزامی است!",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 11.sp
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // دکمه ورود و تایید
                Button(
                    onClick = {
                        if (studentNameInput.isBlank()) {
                            hasError = true
                            displayedGreeting = ""
                        } else {
                            hasError = false
                            displayedGreeting = "سلام ${studentNameInput.trim()} عزیز! به دنیای برنامه‌نویسی مدرن موبایل خوش آمدید."
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "ورود به کلاس",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // کارت پیام خوشامدگویی با انیمیشن ظهور
                AnimatedVisibility(
                    visible = displayedGreeting.isNotEmpty(),
                    enter = fadeIn() + slideInVertically()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFECFDF5) // رنگ سبز نعنایی ملایم
                        )
                    ) {
                        Text(
                            text = displayedGreeting,
                            modifier = Modifier.padding(16.dp),
                            color = Color(0xFF065F46),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}