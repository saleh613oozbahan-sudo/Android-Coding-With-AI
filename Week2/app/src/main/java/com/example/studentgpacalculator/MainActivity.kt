package com.example.studentgpacalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650A4)
val PurpleGrey40 = Color(0xFF625B71)
val Pink40 = Color(0xFF7D5260)

// =====================================================================
// ۱. لایه مدل دامنه مسئله (Domain Model)
// =====================================================================

data class Course(
    val name: String,
    val grade: Double,
    val units: Int
)

data class AcademicStatus(
    val title: String,
    val containerColor: Color,
    val contentColor: Color
)

// =====================================================================
// ۲. لایه منطق محاسباتی خالص (Pure Business Logic) - مستقل از UI
// =====================================================================

fun calculateGPA(courses: List<Course>): Double {
    val totalUnits = courses.sumOf { it.units }
    if (totalUnits == 0) return 0.0
    val weightedSum = courses.sumOf { it.grade * it.units }
    return weightedSum / totalUnits
}

fun getAcademicStatus(gpa: Double, totalUnits: Int): AcademicStatus {
    return when {
        totalUnits == 0 -> AcademicStatus(
            title = "درسی ثبت نشده است",
            containerColor = Color(0xFFF1F5F9),
            contentColor = Color(0xFF475569)
        )
        gpa >= 17.0 -> AcademicStatus(
            title = "دانشجوی ممتاز (رتبه الف)",
            containerColor = Color(0xFFDCFCE7),
            contentColor = Color(0xFF15803D)
        )
        gpa >= 12.0 -> AcademicStatus(
            title = "وضعیت تحصیلی عادی (قبول)",
            containerColor = Color(0xFFE0F2FE),
            contentColor = Color(0xFF0369A1)
        )
        else -> AcademicStatus(
            title = "مشروط تحصیلی",
            containerColor = Color(0xFFFEE2E2),
            contentColor = Color(0xFFB91C1C)
        )
    }
}

// =====================================================================
// ۳. اکتیویتی اصلی و لایه رابط کاربری (Jetpack Compose UI)
// =====================================================================

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    GPACalculatorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun GPACalculatorScreen(modifier: Modifier = Modifier) {
    // مدیریت لیست پویا با قابلیت بازترکیب خودکار
    val courses = remember { mutableStateListOf<Course>() }

    // وضعیت فیلدهای فرم ورودی
    var courseNameInput by remember { mutableStateOf("") }
    var gradeInput by remember { mutableStateOf("") }
    var unitsInput by remember { mutableStateOf("") }

    // وضعیت مدیریت پیام‌های خطای فرم
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // محاسبات لحظه‌ای و واکنش‌پذیر
    val currentGPA = calculateGPA(courses)
    val totalUnits = courses.sumOf { it.units }
    val academicStatus = getAcademicStatus(currentGPA, totalUnits)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
    // نوار عنوان بالای صفحه
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Text(
            text = "🎓",
            modifier = Modifier.size(32.dp),
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.width(8.dp))
    }

        Text(
            text = "سامانه هوشمند محاسبه معدل دانشجو",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
    

    Spacer(modifier = Modifier.height(8.dp))

    // کارت شاخص معدل و وضعیت تحصیلی
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = academicStatus.containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format("معدل کل: %.2f", currentGPA),
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = academicStatus.contentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = academicStatus.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = academicStatus.contentColor
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = "مجموع واحدها: $totalUnits",
                    fontSize = 13.sp,
                    color = Color(0xFF334155)
                )
                Text(
                    text = "تعداد دروس: ${courses.size}",
                    fontSize = 13.sp,
                    color = Color(0xFF334155)
                )
            }
        }
    }

        Spacer(modifier = Modifier.height(16.dp))

        // کارت فرم ثبت درس جدید
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = courseNameInput,
                    onValueChange = {
                        courseNameInput = it
                        errorMessage = null
                    },
                    label = { Text("نام درس") },
                    placeholder = { Text("مثلاً ریاضی عمومی ۱") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = gradeInput,
                        onValueChange = {
                            gradeInput = it
                            errorMessage = null
                        },
                        label = { Text("نمره (۰ تا ۲۰)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = unitsInput,
                        onValueChange = {
                            unitsInput = it
                            errorMessage = null
                        },
                        label = { Text("تعداد واحد") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                // نمایش خطای اعتبارسنجی فرم با انیمیشن
                AnimatedVisibility(
                    visible = errorMessage != null,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut()
                ) {
                    errorMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        // ۱. اعتبارسنجی نام درس
                        val trimmedName = courseNameInput.trim()
                        if (trimmedName.isBlank()) {
                            errorMessage = "لطفاً نام درس را وارد کنید."
                            return@Button
                        }

                        // ۲. اعتبارسنجی ایمن نمره با toDoubleOrNull
                        val parsedGrade = gradeInput.toDoubleOrNull()
                        if (parsedGrade == null || parsedGrade !in 0.0..20.0) {
                            errorMessage = "نمره واردشده نامعتبر است (باید بین ۰ تا ۲۰ باشد)."
                            return@Button
                        }

                        // ۳. اعتبارسنجی ایمن تعداد واحد با toIntOrNull
                        val parsedUnits = unitsInput.toIntOrNull()
                        if (parsedUnits == null || parsedUnits <= 0) {
                            errorMessage = "تعداد واحد باید یک عدد صحیح بزرگتر از صفر باشد."
                            return@Button
                        }

                        // ۴. ثبت درس و بازنشانی فرم
                        courses.add(Course(name = trimmedName, grade = parsedGrade, units = parsedUnits))
                        courseNameInput = ""
                        gradeInput = ""
                        unitsInput = ""
                        errorMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("افزودن درس به کارنامه", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // فهرست دروس ثبت‌شده
        Text(
            text = "فهرست دروس ثبت‌شده",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (courses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "هنوز درسی ثبت نشده است. از فرم بالا برای افزودن دروس استفاده کنید.",
                    textAlign = TextAlign.Center,
                    color = Color(0xFF94A3B8),
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(courses) { course ->
                    CourseItemCard(
                        course = course,
                        onDeleteClick = { courses.remove(course) }
                    )
                }
            }
        }
    }
}


@Composable
fun CourseItemCard(
    course: Course,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = course.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF0F172A)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "نمره: ${course.grade}  |  ضریب: ${course.units} واحد",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B)
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "حذف درس",
                    tint = Color(0xFFEF4444)
                )
            }
        }
    }
}