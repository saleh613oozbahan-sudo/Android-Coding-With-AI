package com.example.studentgpacalculator
 
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
 
// =====================================================================
// ۱. لایه مدل دامنه داده (Domain Model Layer)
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
// ۲. لایه توابع خالص محاسباتی (Pure Business Logic)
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
            title = "هنوز درسی ثبت نشده است",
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
            title = "مشروط تحصیلی (نیازمند تلاش)",
            containerColor = Color(0xFFFEE2E2),
            contentColor = Color(0xFFB91C1C)
        )
    }
}
 
// =====================================================================
// ۳. اکتیویتی اصلی و نقطه ورود برنامه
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
 
// =====================================================================
// ۴. کامپوننت ریشه و هماهنگ‌کننده State (Stateful Coordinator)
// =====================================================================
@Composable
fun GPACalculatorScreen(modifier: Modifier = Modifier) {
    val courses = remember { mutableStateListOf<Course>() }
    
    val gpa = calculateGPA(courses)
    val totalUnits = courses.sumOf { it.units }
    val status = getAcademicStatus(gpa, totalUnits)
 
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HeaderSection()
        
        ResultAnalyticsCard(
            gpa = gpa,
            totalUnits = totalUnits,
            coursesCount = courses.size,
            status = status
        )
 
        CourseInputForm(
            onAddCourse = { newCourse -> courses.add(newCourse) }
        )
 
        CourseListSection(
            courses = courses,
            onDeleteCourse = { course -> courses.remove(course) },
            modifier = Modifier.weight(1f)
        )
    }
}
 
// =====================================================================
// ۵. کامپوننت ماژولار ۱: هدر صفحه (HeaderSection)
// =====================================================================
@Composable
fun HeaderSection(modifier: Modifier = Modifier) {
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
        Text(
            text = "سامانه هوشمند محاسبه معدل دانشجو",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
    }
}
 
// =====================================================================
// ۶. کامپوننت ماژولار ۲: کارت تحلیلی شاخص معدل (ResultAnalyticsCard)
// =====================================================================
@Composable
fun ResultAnalyticsCard(
    gpa: Double,
    totalUnits: Int,
    coursesCount: Int,
    status: AcademicStatus,
    modifier: Modifier = Modifier
) {
    val animatedBgColor by animateColorAsState(
        targetValue = status.containerColor,
        label = "CardColorAnimation"
    )
 
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = animatedBgColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "معدل کل: %.2f".format(gpa),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = status.contentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = status.contentColor.copy(alpha = 0.12f)
            ) {
                Text(
                    text = status.title,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = status.contentColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = status.contentColor.copy(alpha = 0.2f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = "مجموع واحدها: $totalUnits",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF334155),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "تعداد دروس: $coursesCount",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF334155),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
 
// =====================================================================
// ۷. کامپوننت ماژولار ۳: فرم دریافت مشخصات درس (CourseInputForm)
// =====================================================================
@Composable
fun CourseInputForm(
    onAddCourse: (Course) -> Unit,
    modifier: Modifier = Modifier
) {
    var courseNameInput by remember { mutableStateOf("") }
    var gradeInput by remember { mutableStateOf("") }
    var unitsInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
 
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = courseNameInput,
                onValueChange = {
                    courseNameInput = it
                    errorMessage = null
                },
                label = { Text("نام درس") },
                placeholder = { Text("مثال: ریاضی عمومی ۱") },
                singleLine = true,
                isError = errorMessage != null && courseNameInput.isBlank(),
                modifier = Modifier.fillMaxWidth()
            )
 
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
 
            AnimatedVisibility(
                visible = errorMessage != null,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut()
            ) {
                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
 
            Button(
                onClick = {
                    val trimmedName = courseNameInput.trim()
                    if (trimmedName.isBlank()) {
                        errorMessage = "لطفاً نام درس را وارد کنید."
                        return@Button
                    }
                    val parsedGrade = gradeInput.toDoubleOrNull()
                    if (parsedGrade == null || parsedGrade !in 0.0..20.0) {
                        errorMessage = "نمره واردشده نامعتبر است (باید بین ۰ تا ۲۰ باشد)."
                        return@Button
                    }
                    val parsedUnits = unitsInput.toIntOrNull()
                    if (parsedUnits == null || parsedUnits <= 0) {
                        errorMessage = "تعداد واحد باید عدد صحیح بزرگتر از صفر باشد."
                        return@Button
                    }
 
                    onAddCourse(Course(name = trimmedName, grade = parsedGrade, units = parsedUnits))
                    courseNameInput = ""
                    gradeInput = ""
                    unitsInput = ""
                    errorMessage = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(6.dp))
                Text("افزودن درس به کارنامه", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
 
// =====================================================================
// ۸. کامپوننت ماژولار ۴: کانتینر مدیریت فهرست دروس (CourseListSection)
// =====================================================================
@Composable
fun CourseListSection(
    courses: List<Course>,
    onDeleteCourse: (Course) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "فهرست دروس ثبت‌شده",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155),
            modifier = Modifier.padding(vertical = 6.dp)
        )
 
        if (courses.isEmpty()) {
            EmptyCoursesView(modifier = Modifier.fillMaxSize())
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = courses,
                    key = { course -> course.name + course.grade + course.units }
                ) { course ->
                    CourseItemCard(
                        course = course,
                        onDeleteClick = { onDeleteCourse(course) }
                    )
                }
            }
        }
    }
}
 
// =====================================================================
// ۹. کامپوننت ماژولار ۵: کارت نمایش درس مستقل (CourseItemCard)
// =====================================================================
@Composable
fun CourseItemCard(
    course: Course,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = course.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "نمره: %.2f | ضریب: %d واحد".format(course.grade, course.units),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF64748B)
                )
            }
 
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "حذف درس",
                    tint = Color(0xFFEF4444)
                )
            }
        }
    }
}
 
// =====================================================================
// ۱۰. کامپوننت ماژولار ۶: طراحی وضعیت خالی لیست (EmptyCoursesView)
// =====================================================================
@Composable
fun EmptyCoursesView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "📋",
                fontSize = 36.sp
            )
            Text(
                text = "هنوز درسی در کارنامه ثبت نشده است.",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B)
            )
            Text(
                text = "از فرم بالا برای افزودن اولین نمره خود استفاده کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8)
            )
        }
    }
}
