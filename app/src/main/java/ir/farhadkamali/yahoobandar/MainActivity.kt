package ir.farhadkamali.yahoobandar

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

private val Purple = Color(0xFF7200D8)
private val DeepPurple = Color(0xFF190044)
private val Page = Color(0xFFF7F4FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()
        setContent { YahooBandarApp() }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "messages",
                "پیام‌های Yahoo bandar",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "اعلان پیام‌های جدید و گفتگوها" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}

@Composable
private fun YahooBandarApp() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            var screen by remember { mutableStateOf("register") }
            var username by remember { mutableStateOf("") }
            var email by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var confirmPassword by remember { mutableStateOf("") }
            var verificationCode by remember { mutableStateOf("") }
            var error by remember { mutableStateOf("") }

            when (screen) {
                "register" -> RegisterScreen(
                    username, { username = it },
                    email, { email = it },
                    password, { password = it },
                    confirmPassword, { confirmPassword = it },
                    error,
                    onContinue = {
                        error = when {
                            username.trim().isEmpty() -> "نام کاربری را وارد کن"
                            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "ایمیل معتبر وارد کن"
                            password.length < 8 -> "رمز عبور باید حداقل ۸ کاراکتر باشد"
                            password != confirmPassword -> "تکرار رمز عبور مطابقت ندارد"
                            else -> ""
                        }
                        if (error.isEmpty()) screen = "verify"
                    }
                )
                "verify" -> VerifyScreen(
                    email = email,
                    code = verificationCode,
                    onCodeChange = { verificationCode = it.filter(Char::isDigit).take(6) },
                    onBack = { screen = "register" },
                    onPreview = { error = "ارسال ایمیل و بررسی کد هنوز به سرور متصل نشده است." },
                    message = error
                )
                else -> HomeScreen(onLogout = {
                    screen = "register"
                    password = ""
                    confirmPassword = ""
                    verificationCode = ""
                    error = ""
                })
            }
        }
    }
}

@Composable
private fun RegisterScreen(
    username: String, onUsername: (String) -> Unit,
    email: String, onEmail: (String) -> Unit,
    password: String, onPassword: (String) -> Unit,
    confirmPassword: String, onConfirmPassword: (String) -> Unit,
    error: String, onContinue: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Page).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Yahoo bandar", color = DeepPurple, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("ساخت حساب کاربری", color = Color.Gray, modifier = Modifier.padding(top = 8.dp, bottom = 22.dp))
        FormField("نام کاربری", username, onUsername)
        FormField("ایمیل", email, onEmail, keyboardType = KeyboardType.Email)
        FormField("رمز عبور", password, onPassword, secret = true)
        FormField("تکرار رمز عبور", confirmPassword, onConfirmPassword, secret = true)
        if (error.isNotBlank()) Text(error, color = Color(0xFFB3261E), modifier = Modifier.padding(top = 8.dp))
        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple),
            shape = RoundedCornerShape(14.dp)
        ) { Text("ادامه و دریافت کد تأیید") }
        Text(
            "نسخه پیش‌نمایش: ارسال واقعی ایمیل هنوز فعال نیست",
            color = Color.Gray, fontSize = 11.sp,
            modifier = Modifier.padding(top = 14.dp)
        )
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    secret: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(13.dp)
    )
}

@Composable
private fun VerifyScreen(
    email: String,
    code: String,
    onCodeChange: (String) -> Unit,
    onBack: () -> Unit,
    onPreview: () -> Unit,
    message: String
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Page).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("تأیید ایمیل", color = DeepPurple, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("کد تأیید به این ایمیل ارسال می‌شود:", color = Color.Gray, modifier = Modifier.padding(top = 14.dp))
        Text(email, color = Purple, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = code,
            onValueChange = onCodeChange,
            label = { Text("کد ۶ رقمی") },
            modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(13.dp)
        )
        Text(
            "این صفحه فعلاً نمایشی است؛ برای ارسال و اعتبارسنجی کد باید API و SMTP هاست متصل شوند.",
            color = Color.Gray, fontSize = 12.sp,
            modifier = Modifier.padding(top = 14.dp)
        )
        if (message.isNotBlank()) Text(message, color = Color(0xFFB3261E), modifier = Modifier.padding(top = 8.dp))
        Button(
            onClick = onPreview,
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple)
        ) { Text("تأیید (فعلاً غیرفعال)") }
        TextButton(onClick = onBack) { Text("بازگشت به ثبت‌نام") }
    }
}

@Composable
private fun HomeScreen(onLogout: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    Scaffold(
        containerColor = Page,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(selectedTab == 0, { selectedTab = 0 }, icon = { Icon(Icons.Default.ChatBubble, null) }, label = { Text("گفتگوها") })
                NavigationBarItem(selectedTab == 1, { selectedTab = 1 }, icon = { Icon(Icons.Default.People, null) }, label = { Text("دوستان") })
                NavigationBarItem(selectedTab == 2, { selectedTab = 2 }, icon = { Icon(Icons.Default.Groups, null) }, label = { Text("اتاق‌ها") })
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Surface(color = DeepPurple, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 22.dp, vertical = 22.dp)) {
                    Text("Yahoo bandar", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("پیام‌رسان دوستان و گروه‌ها", color = Color(0xFFE2D4FF), fontSize = 14.sp)
                }
            }
            if (selectedTab == 0) ConversationList()
            else EmptyState(if (selectedTab == 1) "دوستان" else "اتاق‌های گفتگو",
                if (selectedTab == 1) "فهرست دوستان اینجا نمایش داده می‌شود" else "اتاق‌های عمومی و خصوصی اینجا نمایش داده می‌شوند")
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                TextButton(onClick = {
                    if (Build.VERSION.SDK_INT >= 33 &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = Purple)
                    Text(" فعال‌سازی اجازه اعلان‌ها")
                }
                TextButton(onClick = onLogout) { Text("خروج از پیش‌نمایش") }
            }
        }
    }
}

@Composable
private fun ConversationList() {
    val conversations = listOf(
        "اتاق گفتگوی عمومی" to "به Yahoo bandar خوش آمدید",
        "گروه دوستان" to "گفتگوهای گروهی شما اینجا قرار می‌گیرند",
        "پیام‌های خصوصی" to "پیام‌های دونفره در این بخش نمایش داده می‌شوند"
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("آخرین گفتگوها", color = DeepPurple, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        items(conversations) { (title, subtitle) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = Color(0xFFF0E4FF), shape = CircleShape, modifier = Modifier.size(48.dp)) {
                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.ChatBubble, contentDescription = null, tint = Purple)
                        }
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(title, fontWeight = FontWeight.SemiBold, color = DeepPurple)
                        Spacer(Modifier.size(4.dp))
                        Text(subtitle, color = Color(0xFF77717F), fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = DeepPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
    }
}
