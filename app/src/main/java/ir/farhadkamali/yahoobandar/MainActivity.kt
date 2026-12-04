package ir.farhadkamali.yahoobandar

import android.Manifest
import android.content.Intent
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import android.net.Uri
import android.graphics.BitmapFactory
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import ir.farhadkamali.yahoobandar.data.ApiClient
import ir.farhadkamali.yahoobandar.security.SessionStore
import kotlinx.coroutines.launch

private val Purple = Color(0xFF7200D8)
private val DeepPurple = Color(0xFF190044)
private val Page = Color(0xFFF4F7FB)
private val YahooFont = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()
        setContent { YahooBandarApp() }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("messages", "Yahoo bandar messages", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "New message notifications" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}

@Composable
private fun YahooBandarApp() {
    var english by remember { mutableStateOf(false) }
    val appContext = LocalContext.current.applicationContext
    val initialSessionToken = remember { SessionStore.read(appContext) }
    CompositionLocalProvider(LocalLayoutDirection provides if (english) LayoutDirection.Ltr else LayoutDirection.Rtl) {
        val baseTypography = androidx.compose.material3.Typography()
        val yahooTypography = baseTypography.copy(
            displayLarge = baseTypography.displayLarge.copy(fontFamily = YahooFont),
            displayMedium = baseTypography.displayMedium.copy(fontFamily = YahooFont),
            displaySmall = baseTypography.displaySmall.copy(fontFamily = YahooFont),
            headlineLarge = baseTypography.headlineLarge.copy(fontFamily = YahooFont),
            headlineMedium = baseTypography.headlineMedium.copy(fontFamily = YahooFont),
            headlineSmall = baseTypography.headlineSmall.copy(fontFamily = YahooFont),
            titleLarge = baseTypography.titleLarge.copy(fontFamily = YahooFont),
            titleMedium = baseTypography.titleMedium.copy(fontFamily = YahooFont),
            titleSmall = baseTypography.titleSmall.copy(fontFamily = YahooFont),
            bodyLarge = baseTypography.bodyLarge.copy(fontFamily = YahooFont),
            bodyMedium = baseTypography.bodyMedium.copy(fontFamily = YahooFont),
            bodySmall = baseTypography.bodySmall.copy(fontFamily = YahooFont),
            labelLarge = baseTypography.labelLarge.copy(fontFamily = YahooFont),
            labelMedium = baseTypography.labelMedium.copy(fontFamily = YahooFont),
            labelSmall = baseTypography.labelSmall.copy(fontFamily = YahooFont)
        )
        MaterialTheme(typography = yahooTypography) {
            var screen by remember { mutableStateOf(if (initialSessionToken != null) "home" else "register") }
            var username by remember { mutableStateOf("") }
            var email by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var confirmPassword by remember { mutableStateOf("") }
            var code by remember { mutableStateOf("") }
            var error by remember { mutableStateOf("") }
            var isRegistering by remember { mutableStateOf(false) }
            var isVerifying by remember { mutableStateOf(false) }
            var emailVerified by remember { mutableStateOf(false) }
            var loginName by remember { mutableStateOf("") }
            var loginPassword by remember { mutableStateOf("") }
            var isLoggingIn by remember { mutableStateOf(false) }
            var sessionToken by remember { mutableStateOf<String?>(initialSessionToken) }
            val scope = rememberCoroutineScope()

            when (screen) {
                "register" -> RegisterScreen(
                    english, { english = !english },
                    username, { username = it }, email, { email = it },
                    password, { password = it }, confirmPassword, { confirmPassword = it },
                    error, isRegistering,
                    onContinue = {
                        error = when {
                            username.trim().isEmpty() -> if (english) "Enter a username" else "نام کاربری را وارد کن"
                            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> if (english) "Enter a valid email" else "ایمیل معتبر وارد کن"
                            password.length < 8 -> if (english) "Password must be at least 8 characters" else "رمز عبور باید حداقل ۸ کاراکتر باشد"
                            password != confirmPassword -> if (english) "Passwords do not match" else "تکرار رمز عبور مطابقت ندارد"
                            else -> ""
                        }
                        if (error.isEmpty() && !isRegistering) {
                            scope.launch {
                                isRegistering = true
                                try {
                                    val result = ApiClient.register(
                                        username.trim(),
                                        email.trim(),
                                        password,
                                        confirmPassword
                                    )
                                    if (result.success) {
                                        error = ""
                                        screen = "verify"
                                    } else {
                                        error = result.message.ifBlank {
                                            if (english) "Registration failed" else "ثبت‌نام ناموفق بود"
                                        }
                                    }
                                } catch (e: Exception) {
                                    error = e.message ?: if (english) "Connection error" else "خطا در اتصال به سرور"
                                } finally {
                                    isRegistering = false
                                }
                            }
                        }
                    },
                    onGoToLogin = { screen = "login"; loginName = ""; loginPassword = ""; error = "" }
                )
                "verify" -> VerifyScreen(
                    english = english,
                    onLanguage = { english = !english },
                    email = email,
                    code = code,
                    onCodeChange = { code = it.filter(Char::isDigit).take(6) },
                    onBack = { screen = "register"; error = ""; code = ""; emailVerified = false },
                    onVerify = {
                        if (code.length != 6) {
                            error = if (english) "Enter the 6-digit code" else "کد تأیید باید ۶ رقم باشد"
                        } else if (!isVerifying && !emailVerified) {
                            scope.launch {
                                isVerifying = true
                                error = ""
                                try {
                                    val result = ApiClient.verifyEmail(email.trim(), code)
                                    if (result.success) {
                                        emailVerified = true
                                        error = result.message.ifBlank {
                                            if (english) "Email verified successfully." else "ایمیل با موفقیت تأیید شد."
                                        }
                                    } else {
                                        error = result.message.ifBlank {
                                            if (english) "Verification failed. Check the code and try again." else "تأیید ناموفق بود؛ کد را بررسی و دوباره تلاش کن."
                                        }
                                    }
                                } catch (e: Exception) {
                                    error = e.message ?: if (english) "Connection error" else "خطا در اتصال به سرور"
                                } finally {
                                    isVerifying = false
                                }
                            }
                        }
                    },
                    isLoading = isVerifying,
                    isVerified = emailVerified,
                    onContinueToLogin = { screen = "login"; loginName = email; loginPassword = ""; error = "" },
                    message = error
                )
                "login" -> LoginScreen(
                    english = english,
                    onLanguage = { english = !english },
                    loginName = loginName,
                    onLoginName = { loginName = it },
                    password = loginPassword,
                    onPassword = { loginPassword = it },
                    isLoading = isLoggingIn,
                    message = error,
                    onLogin = {
                        if (loginName.isBlank() || loginPassword.isBlank()) {
                            error = if (english) "Enter your username/email and password" else "نام کاربری یا ایمیل و رمز عبور را وارد کن"
                        } else if (!isLoggingIn) {
                            scope.launch {
                                isLoggingIn = true
                                error = ""
                                try {
                                    val result = ApiClient.login(loginName.trim(), loginPassword)
                                    val data = result.body.optJSONObject("data")
                                    val session = result.body.optJSONObject("session")
                                    val token = result.body.optString("token").takeIf { it.isNotBlank() }
                                        ?: result.body.optString("access_token").takeIf { it.isNotBlank() }
                                        ?: data?.optString("token")?.takeIf { !it.isNullOrBlank() }
                                        ?: data?.optString("access_token")?.takeIf { !it.isNullOrBlank() }
                                        ?: session?.optString("token")?.takeIf { !it.isNullOrBlank() }
                                        ?: ""
                                    if (result.success && token.isNotBlank()) {
                                        SessionStore.save(appContext, token)
                                        sessionToken = token
                                        loginPassword = ""
                                        error = ""
                                        screen = "home"
                                    } else {
                                        error = if (result.success) {
                                            if (english) "The server confirmed login but returned no session token. The login API response must include token." else "سرور ورود را تأیید کرد اما توکن نشست نفرستاد؛ پاسخ login.php باید فیلد token داشته باشد."
                                        } else result.message.ifBlank {
                                            if (english) "Login failed. Check your details." else "ورود ناموفق بود؛ اطلاعات را بررسی کن."
                                        }
                                    }
                                } catch (e: Exception) {
                                    error = e.message ?: if (english) "Connection error" else "خطا در اتصال به سرور"
                                } finally {
                                    isLoggingIn = false
                                }
                            }
                        }
                    },
                    onGoToRegister = { screen = "register"; error = "" }
                )
                else -> HomeScreen(
                    english = english,
                    onLanguage = { english = !english },
                    token = sessionToken.orEmpty(),
                    onLogout = {
                        val tokenToRevoke = sessionToken.orEmpty()
                        SessionStore.clear(appContext)
                        sessionToken = null
                        loginPassword = ""
                        screen = "login"
                        error = ""
                        if (tokenToRevoke.isNotBlank()) {
                            scope.launch {
                                try { ApiClient.logout(tokenToRevoke) } catch (_: Exception) { /* Local session is already cleared. */ }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun LanguageButton(english: Boolean, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = onToggle) { Text(if (english) "فارسی" else "English", color = Purple, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun AuthBrandHeader(english: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(92.dp),
            shape = CircleShape,
            color = Color.Transparent,
            shadowElevation = 10.dp
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.background(
                    Brush.linearGradient(listOf(Color(0xFF8D2BFF), Color(0xFF3D00A8)))
                ),
                contentAlignment = Alignment.Center
            ) {
                Text("Y!", color = Color.White, fontSize = 43.sp, fontWeight = FontWeight.Black)
            }
        }
        Text("Yahoo bandar", color = DeepPurple, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(top = 10.dp))
        Text(if (english) "Chat • Connect • Smile  😊" else "گفتگو کن • وصل شو • لبخند بزن  😊",
            color = Color(0xFF806A9D), fontSize = 13.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 3.dp))
    }
}

@Composable
private fun RegisterScreen(
    english: Boolean, onLanguage: () -> Unit,
    username: String, onUsername: (String) -> Unit,
    email: String, onEmail: (String) -> Unit,
    password: String, onPassword: (String) -> Unit,
    confirmPassword: String, onConfirmPassword: (String) -> Unit,
    error: String, isLoading: Boolean, onContinue: () -> Unit, onGoToLogin: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFFF0E5FF), Color(0xFFFBF9FF), Color(0xFFEDE4FF)))
        ).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LanguageButton(english, onLanguage)
        AuthBrandHeader(english)
        Text(if (english) "Create your account" else "ساخت حساب کاربری", color = Color.Gray, modifier = Modifier.padding(top = 8.dp, bottom = 22.dp))
        FormField(if (english) "Username" else "نام کاربری", username, onUsername)
        FormField(if (english) "Email" else "ایمیل", email, onEmail, keyboardType = KeyboardType.Email)
        FormField(if (english) "Password" else "رمز عبور", password, onPassword, secret = true)
        FormField(if (english) "Confirm password" else "تکرار رمز عبور", confirmPassword, onConfirmPassword, secret = true)
        if (error.isNotBlank()) Text(error, color = Color(0xFFB3261E), modifier = Modifier.padding(top = 8.dp))
        Button(onClick = onContinue, enabled = !isLoading, modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple), shape = RoundedCornerShape(14.dp)) {
            Text(if (isLoading) { if (english) "Sending..." else "در حال ارسال..." } else { if (english) "Continue to email verification" else "ثبت‌نام و ارسال کد تأیید" })
        }
        TextButton(onClick = onGoToLogin, modifier = Modifier.padding(top = 8.dp)) {
            Text(if (english) "Already have an account? Sign in" else "قبلاً حساب ساخته‌ای؟ ورود با آیدی", color = Purple, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun FormField(label: String, value: String, onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text, secret: Boolean = false) {
    OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(13.dp))
}

@Composable
private fun VerifyScreen(
    english: Boolean,
    onLanguage: () -> Unit,
    email: String,
    code: String,
    onCodeChange: (String) -> Unit,
    onBack: () -> Unit,
    onVerify: () -> Unit,
    isLoading: Boolean,
    isVerified: Boolean,
    onContinueToLogin: () -> Unit,
    message: String
) {
    Column(Modifier.fillMaxSize().background(Page).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        LanguageButton(english, onLanguage)
        Text(if (english) "Verify your email" else "تأیید ایمیل",
            color = DeepPurple, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(if (english) "Enter the 6-digit code sent to:" else "کد ۶ رقمی ارسال‌شده به این ایمیل را وارد کن:",
            color = Color.Gray, modifier = Modifier.padding(top = 14.dp))
        Text(email, color = Purple, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = code,
            onValueChange = onCodeChange,
            label = { Text(if (english) "6-digit code" else "کد ۶ رقمی") },
            modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
            singleLine = true,
            enabled = !isLoading && !isVerified,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(13.dp)
        )
        if (message.isNotBlank()) {
            Text(message,
                color = if (isVerified) Color(0xFF16803C) else Color(0xFFB3261E),
                modifier = Modifier.padding(top = 12.dp))
        }
        Button(
            onClick = onVerify,
            enabled = !isLoading && !isVerified,
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple)
        ) {
            Text(
                when {
                    isLoading -> if (english) "Verifying..." else "در حال بررسی..."
                    isVerified -> if (english) "Verified" else "ایمیل تأیید شد"
                    else -> if (english) "Verify email" else "تأیید ایمیل"
                }
            )
        }
        if (isVerified) {
            Button(
                onClick = onContinueToLogin,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16803C))
            ) {
                Text(if (english) "Continue to login" else "ادامه و ورود به حساب")
            }
        }
        TextButton(onClick = onBack) {
            Text(if (english) "Back to registration" else "بازگشت به ثبت‌نام")
        }
    }
}

@Composable
private fun LoginScreen(
    english: Boolean,
    onLanguage: () -> Unit,
    loginName: String,
    onLoginName: (String) -> Unit,
    password: String,
    onPassword: (String) -> Unit,
    isLoading: Boolean,
    message: String,
    onLogin: () -> Unit,
    onGoToRegister: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Page).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LanguageButton(english, onLanguage)
        AuthBrandHeader(english)
        Text(
            if (english) "Sign in to your account" else "ورود به حساب کاربری",
            color = Color.Gray,
            modifier = Modifier.padding(top = 8.dp, bottom = 22.dp)
        )
        FormField(
            if (english) "Your ID (username) or email" else "آیدی / نام کاربری یا ایمیل",
            loginName,
            onLoginName,
            keyboardType = KeyboardType.Email
        )
        FormField(
            if (english) "Password" else "رمز عبور",
            password,
            onPassword,
            secret = true
        )
        if (message.isNotBlank()) {
            Text(message, color = Color(0xFFB3261E), modifier = Modifier.padding(top = 10.dp))
        }
        Button(
            onClick = onLogin,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                if (isLoading) {
                    if (english) "Signing in..." else "در حال ورود..."
                } else {
                    if (english) "Sign in" else "ورود"
                }
            )
        }
        TextButton(onClick = onGoToRegister) {
            Text(if (english) "Create a new account" else "ساخت حساب کاربری جدید")
        }
    }
}

private data class ChatPreview(
    val conversationId: Long,
    val title: String,
    val preview: String,
    val time: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    english: Boolean,
    onLanguage: () -> Unit,
    token: String,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var chats by remember { mutableStateOf<List<ChatPreview>>(emptyList()) }
    var isLoadingChats by remember { mutableStateOf(false) }
    var chatError by remember { mutableStateOf("") }
    var searchText by remember { mutableStateOf("") }
    var selectedChat by remember { mutableStateOf<ChatPreview?>(null) }
    var selectedRoom by remember { mutableStateOf<RoomEntry?>(null) }
    var selectedGroup by remember { mutableStateOf<GroupEntry?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("yahoo_bandar_profile", android.content.Context.MODE_PRIVATE)
    }
    var profilePhoto by remember { mutableStateOf(prefs.getString("photo_uri", null)) }
    var profileName by remember { mutableStateOf(prefs.getString("display_name", "") ?: "") }
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            profilePhoto = uri.toString()
            prefs.edit().putString("photo_uri", profilePhoto).apply()
        }
    }

    fun loadChats() {
        if (isLoadingChats) return
        scope.launch {
            isLoadingChats = true
            chatError = ""
            try {
                val result = ApiClient.get("my_chats.php", token)
                if (result.success) {
                    val array = result.body.optJSONArray("chats")
                        ?: result.body.optJSONArray("conversations")
                        ?: result.body.optJSONArray("data")
                    val parsed = mutableListOf<ChatPreview>()
                    if (array != null) for (i in 0 until array.length()) {
                        val item = array.optJSONObject(i) ?: continue
                        parsed.add(ChatPreview(
                            conversationId = item.optLong("conversation_id", item.optLong("id")),
                            title = item.optString("other_username", item.optString("username",
                                item.optString("title", if (english) "Conversation" else "گفتگو"))),
                            preview = item.optString("last_message", item.optString("last_message_body",
                                if (english) "No messages yet" else "هنوز پیامی وجود ندارد")),
                            time = item.optString("last_message_time", item.optString("created_at", ""))
                        ))
                    }
                    chats = parsed
                } else chatError = result.message.ifBlank { if (english) "Could not load conversations" else "دریافت گفتگوها ناموفق بود" }
            } catch (e: Exception) {
                chatError = e.message ?: if (english) "Connection error" else "خطا در اتصال به سرور"
            } finally { isLoadingChats = false }
        }
    }

    LaunchedEffect(token) { loadChats() }

    if (selectedChat != null) {
        ChatScreen(english, token, selectedChat!!, onBack = { selectedChat = null; loadChats() })
        return
    }
    if (selectedRoom != null) {
        RoomChatScreen(english, token, selectedRoom!!, onBack = { selectedRoom = null })
        return
    }
    if (selectedGroup != null) {
        GroupChatScreen(english, token, selectedGroup!!, onBack = { selectedGroup = null })
        return
    }
    if (selectedTab == 4) {
        ProfileScreen(
            english = english,
            displayName = profileName,
            onDisplayNameChange = { profileName = it },
            photoUri = profilePhoto,
            onChoosePhoto = { avatarPicker.launch(arrayOf("image/*")) },
            onSave = { prefs.edit().putString("display_name", profileName.trim()).apply() },
            onBack = { selectedTab = 0 },
            onLogout = onLogout
        )
        return
    }

    val filteredChats = chats.filter {
        it.title.contains(searchText, ignoreCase = true) || it.preview.contains(searchText, ignoreCase = true)
    }
    val accent = Color(0xFF6650A4)
    val ink = Color(0xFF241B35)
    val muted = Color(0xFF898397)

    Scaffold(
        containerColor = Color(0xFFF7F5FB),
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.ChatBubble, null) }, label = { Text(if (english) "Chats" else "گفتگوها") })
                NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.People, null) }, label = { Text(if (english) "Friends" else "دوستان") })
                NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Groups, null) }, label = { Text(if (english) "Rooms" else "اتاق‌ها") })
                NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Groups, null) }, label = { Text(if (english) "Groups" else "گروه‌ها") })
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) FloatingActionButton(
                onClick = { selectedTab = 1 },
                containerColor = accent,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp)
            ) { Icon(Icons.Default.Add, contentDescription = if (english) "Find a friend" else "افزودن دوست") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (selectedTab == 0) {
                Column(
                    Modifier.fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF30204F), Color(0xFF7254B8))))
                        .padding(start = 20.dp, end = 18.dp, top = 18.dp, bottom = 22.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Yahoo bandar", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                            Text(if (english) "Your space to connect" else "فضای گفتگو و ارتباط شما",
                                color = Color(0xFFE6DDF7), fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
                        }
                        TextButton(onClick = onLanguage) {
                            Text(if (english) "FA" else "EN", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        ProfileAvatar(profilePhoto, 44.dp) { selectedTab = 4 }
                    }
                    Text(if (english) "Messages" else "پیام‌ها",
                        color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(top = 22.dp))
                    Text(if (english) "${chats.size} conversations" else "${chats.size} گفتگوی شما",
                        color = Color(0xFFE6DDF7), fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                }
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 16.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    placeholder = { Text(if (english) "Search chats or messages" else "جست‌وجوی گفتگو یا پیام") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = accent) },
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = Color(0xFFE7E1F0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (english) "Recent chats" else "گفتگوهای اخیر",
                        color = ink, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { loadChats() }, enabled = !isLoadingChats) {
                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp), tint = accent)
                        Text(if (english) " Refresh" else " تازه‌سازی", color = accent)
                    }
                }
                if (isLoadingChats && chats.isEmpty()) {
                    CircularProgressIndicator(color = accent, modifier = Modifier.align(Alignment.CenterHorizontally).padding(24.dp))
                }
                if (chatError.isNotBlank()) Text(chatError, color = Color(0xFFB3261E), modifier = Modifier.padding(16.dp))
                if (!isLoadingChats && filteredChats.isEmpty() && chatError.isEmpty()) {
                    EmptyState(
                        if (searchText.isNotBlank()) { if (english) "No matching chats" else "گفتگویی پیدا نشد" }
                        else { if (english) "No conversations yet" else "هنوز گفتگویی ندارید" },
                        if (searchText.isNotBlank()) { if (english) "Try another search." else "عبارت دیگری را جست‌وجو کن." }
                        else { if (english) "Use the + button to find people and start a chat." else "با دکمه + دوستان را پیدا کن و گفتگو را شروع کن." }
                    )
                } else {
                    LazyColumn(
                        Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredChats, key = { it.conversationId }) { chat ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { selectedChat = chat },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = Color(0xFFEDE7F7),
                                        shape = CircleShape,
                                        modifier = Modifier.size(54.dp)
                                    ) {
                                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                            Text(chat.title.take(1).uppercase(), color = accent, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                        Text(chat.title, color = ink, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
                                        Text(chat.preview, color = muted, fontSize = 12.sp, maxLines = 1,
                                            modifier = Modifier.padding(top = 5.dp))
                                    }
                                    if (chat.time.isNotBlank()) {
                                        Text(chat.time, color = Color(0xFFA29BAF), fontSize = 10.sp, maxLines = 1,
                                            modifier = Modifier.padding(start = 6.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        when (selectedTab) {
                            1 -> if (english) "Friends" else "دوستان"
                            2 -> if (english) "Chat rooms" else "اتاق‌های گفتگو"
                            else -> if (english) "Groups" else "گروه‌ها"
                        },
                        color = ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f)
                    )
                    ProfileAvatar(profilePhoto, 40.dp) { selectedTab = 4 }
                }
                when (selectedTab) {
                    1 -> FriendsScreen(english = english, token = token)
                    2 -> RoomsScreen(english = english, token = token, onOpenRoom = { selectedRoom = it })
                    else -> GroupsScreen(english = english, token = token, onOpenGroup = { selectedGroup = it })
                }
            }
        }
    }
}
@Composable
private fun ProfileAvatar(photoUri: String?, size: Dp, onClick: () -> Unit) {
    val context = LocalContext.current
    val bitmap = remember(photoUri) {
        photoUri?.let { savedUri ->
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(savedUri))?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()
        }
    }
    Surface(
        modifier = Modifier.size(size).clickable(onClick = onClick),
        shape = CircleShape,
        color = Color(0xFFDDF2F2),
        shadowElevation = 4.dp
    ) {
        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
            if (bitmap != null) {
                Image(bitmap = bitmap.asImageBitmap(), contentDescription = "Profile photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Text("YB", color = Color(0xFF087F8C), fontWeight = FontWeight.Black, fontSize = (size.value * 0.30f).sp)
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    english: Boolean,
    displayName: String,
    onDisplayNameChange: (String) -> Unit,
    photoUri: String?,
    onChoosePhoto: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Color(0xFFF7F5FB))) {
        Column(
            Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF30204F), Color(0xFF7254B8))))
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    Text(if (english) "Back" else "بازگشت", color = Color.White)
                }
                Spacer(Modifier.weight(1f))
                Text(if (english) "MY ACCOUNT" else "حساب کاربری", color = Color(0xFFE7DFF5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Column(
                Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileAvatar(photoUri, 112.dp, onChoosePhoto)
                Text(
                    if (displayName.isNotBlank()) displayName else if (english) "Your display name" else "نام نمایشی شما",
                    color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Text(if (english) "Yahoo bandar member" else "عضو Yahoo bandar",
                    color = Color(0xFFE6DDF7), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                TextButton(onClick = onChoosePhoto) {
                    Text(if (english) "Change profile photo" else "تغییر عکس پروفایل", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(if (english) "Personal information" else "اطلاعات شخصی",
                color = Color(0xFF241B35), fontSize = 18.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = onDisplayNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(if (english) "Display name" else "نام نمایشی") },
                        shape = RoundedCornerShape(15.dp)
                    )
                    Button(
                        onClick = onSave,
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6650A4)),
                        shape = RoundedCornerShape(15.dp)
                    ) { Text(if (english) "Save changes" else "ذخیره تغییرات") }
                }
            }
            Text(
                if (english)
                    "Your profile photo and display name are currently stored on this device. Server sync needs a profile API."
                else
                    "عکس و نام نمایشی فعلاً روی همین دستگاه ذخیره می‌شوند؛ همگام‌سازی بین دستگاه‌ها به API پروفایل روی هاست نیاز دارد.",
                color = Color(0xFF898397), fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp)
            )
            Spacer(Modifier.size(24.dp))
            TextButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                Text(if (english) "Sign out of account" else "خروج از حساب کاربری", color = Color(0xFFB3261E), fontWeight = FontWeight.Bold)
            }
        }
    }
}

private data class ChatMessage(
    val id: Long,
    val senderId: Long,
    val senderName: String,
    val body: String,
    val time: String,
    val messageType: String = "text"
)


@Composable
private fun MediaUploadButton(
    english: Boolean,
    token: String,
    conversationId: Long,
    onUploaded: () -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var uploading by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null && !uploading) {
            scope.launch {
                uploading = true
                try {
                    val result = ApiClient.uploadMedia(context, uri, conversationId, token, uri.lastPathSegment ?: "attachment")
                    if (result.success) onUploaded() else onError(result.message)
                } catch (e: Exception) {
                    onError(e.message ?: if (english) "Upload failed" else "بارگذاری ناموفق بود")
                } finally { uploading = false }
            }
        }
    }
    TextButton(onClick = { picker.launch("*/*") }, enabled = !uploading) {
        Text(if (uploading) "…" else if (english) "Attach" else "پیوست", color = Purple)
    }
}

@Composable
private fun MessageBody(english: Boolean, body: String, messageType: String) {
    val context = LocalContext.current
    when (messageType.lowercase()) {
        "image", "voice", "file" -> {
            val label = when (messageType.lowercase()) {
                "image" -> if (english) "Open image" else "نمایش تصویر"
                "voice" -> if (english) "Play audio" else "پخش صدا"
                else -> if (english) "Open attachment" else "باز کردن فایل پیوست"
            }
            TextButton(onClick = {
                val path = body.trim().removePrefix("/")
                if (path.startsWith("uploads/chat/") && !path.contains("..")) {
                    val mime = when (messageType.lowercase()) {
                        "image" -> "image/*"
                        "voice" -> "audio/*"
                        else -> "*/*"
                    }
                    val url = "https://farhadkamalii.ir/api/" + path
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW)
                            .setDataAndType(android.net.Uri.parse(url), mime)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }) {
                Text(label, color = Purple, fontWeight = FontWeight.SemiBold)
            }
        }
        else -> Text(body, color = DeepPurple, fontSize = 15.sp)
    }
}

@Composable
private fun ChatScreen(
    english: Boolean,
    token: String,
    chat: ChatPreview,
    onBack: () -> Unit
) {
    var messages by remember(chat.conversationId) { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var draft by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var currentUserId by remember { mutableStateOf(-1L) }
    val scope = rememberCoroutineScope()

    fun loadMessages() {
        if (loading) return
        scope.launch {
            loading = true
            error = ""
            try {
                val me = ApiClient.get("me.php", token)
                if (me.success) {
                    val user = me.body.optJSONObject("user") ?: me.body
                    currentUserId = user.optLong("id", currentUserId)
                }
                val result = ApiClient.get("private_messages.php?conversation_id=" + chat.conversationId, token)
                if (result.success) {
                    val array = result.body.optJSONArray("messages") ?: result.body.optJSONArray("data")
                    val parsed = mutableListOf<ChatMessage>()
                    if (array != null) {
                        for (i in 0 until array.length()) {
                            val item = array.optJSONObject(i) ?: continue
                            parsed.add(ChatMessage(
                                id = item.optLong("id"),
                                senderId = item.optLong("sender_id"),
                                senderName = item.optString("sender_username", item.optString("username", "")),
                                body = item.optString("body", ""),
                                time = item.optString("created_at", ""),
                                messageType = item.optString("message_type", "text")
                            ))
                        }
                    }
                    messages = parsed
                    val lastId = parsed.lastOrNull()?.id ?: 0L
                    if (lastId > 0) {
                        ApiClient.post(
                            "mark_read.php",
                            org.json.JSONObject().put("conversation_id", chat.conversationId).put("message_id", lastId),
                            token
                        )
                    }
                } else {
                    error = result.message.ifBlank { if (english) "Could not load messages" else "دریافت پیام‌ها ناموفق بود" }
                }
            } catch (e: Exception) {
                error = e.message ?: if (english) "Connection error" else "خطا در اتصال به سرور"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(chat.conversationId, token) { loadMessages() }

    Scaffold(
        containerColor = Page,
        topBar = {
            Surface(color = DeepPurple, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = if (english) "Back" else "بازگشت", tint = Color.White)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(chat.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(if (english) "Private conversation" else "گفتگوی خصوصی", color = Color(0xFFE2D4FF), fontSize = 12.sp)
                    }
                    TextButton(onClick = { loadMessages() }, enabled = !loading) {
                        Text(if (english) "Refresh" else "تازه‌سازی", color = Color.White)
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 5.dp) {
                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    MediaUploadButton(english, token, chat.conversationId, onUploaded = { loadMessages() }, onError = { error = it })
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(if (english) "Write a message..." else "پیامت را بنویس...") },
                        maxLines = 4,
                        shape = RoundedCornerShape(22.dp)
                    )
                    androidx.compose.material3.IconButton(
                        onClick = {
                            val text = draft.trim()
                            if (text.isNotEmpty() && !sending) {
                                scope.launch {
                                    sending = true
                                    try {
                                        val result = ApiClient.post(
                                            "send_private_message.php",
                                            org.json.JSONObject().put("conversation_id", chat.conversationId).put("body", text),
                                            token
                                        )
                                        if (result.success) {
                                            draft = ""
                                            loadMessages()
                                        } else {
                                            error = result.message.ifBlank { if (english) "Message could not be sent" else "ارسال پیام ناموفق بود" }
                                        }
                                    } catch (e: Exception) {
                                        error = e.message ?: if (english) "Connection error" else "خطا در اتصال به سرور"
                                    } finally {
                                        sending = false
                                    }
                                }
                            }
                        },
                        enabled = draft.isNotBlank() && !sending
                    ) {
                        Icon(Icons.Default.Send, contentDescription = if (english) "Send" else "ارسال", tint = Purple)
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (loading && messages.isEmpty()) {
                CircularProgressIndicator(color = Purple, modifier = Modifier.align(Alignment.CenterHorizontally).padding(24.dp))
            }
            if (error.isNotBlank()) {
                Text(error, color = Color(0xFFB3261E), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
            }
            if (!loading && messages.isEmpty() && error.isEmpty()) {
                EmptyState(if (english) "No messages yet" else "هنوز پیامی وجود ندارد",
                    if (english) "Send the first message." else "اولین پیام را ارسال کن.")
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        val mine = currentUserId > 0 && message.senderId == currentUserId
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                            Column(
                                Modifier.fillMaxWidth(0.82f)
                                    .background(if (mine) Color(0xFFEBDDFF) else Color.White, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 13.dp, vertical = 9.dp)
                            ) {
                                if (!mine && message.senderName.isNotBlank()) {
                                    Text(message.senderName, color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                MessageBody(english, message.body, message.messageType)
                                if (message.time.isNotBlank()) {
                                    Text(message.time, color = Color.Gray, fontSize = 10.sp, modifier = Modifier.align(Alignment.End))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}




private data class FriendEntry(val id: Long, val username: String)
private data class FriendRequestEntry(val id: Long, val username: String)

@Composable
private fun FriendsScreen(english: Boolean, token: String) {
    var searchText by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<FriendEntry>>(emptyList()) }
    var friends by remember { mutableStateOf<List<FriendEntry>>(emptyList()) }
    var requests by remember { mutableStateOf<List<FriendRequestEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun parseUsers(body: org.json.JSONObject, keys: List<String>): List<FriendEntry> {
        val array = keys.firstNotNullOfOrNull { body.optJSONArray(it) } ?: return emptyList()
        val result = mutableListOf<FriendEntry>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val id = item.optLong("id", item.optLong("user_id"))
            val name = item.optString("username", item.optString("name", ""))
            if (id > 0 && name.isNotBlank()) result.add(FriendEntry(id, name))
        }
        return result
    }

    fun refreshFriends() {
        if (loading) return
        scope.launch {
            loading = true
            error = ""
            try {
                val friendResult = ApiClient.get("my_friends.php", token)
                val requestResult = ApiClient.get("friend_requests.php", token)
                if (friendResult.success) {
                    friends = parseUsers(friendResult.body, listOf("friends", "users", "data"))
                } else error = friendResult.message
                if (requestResult.success) {
                    val array = listOf("requests", "friend_requests", "data")
                        .firstNotNullOfOrNull { requestResult.body.optJSONArray(it) }
                    val parsed = mutableListOf<FriendRequestEntry>()
                    if (array != null) {
                        for (i in 0 until array.length()) {
                            val item = array.optJSONObject(i) ?: continue
                            val id = item.optLong("id", item.optLong("request_id"))
                            val name = item.optString("username", item.optString("requester_username", ""))
                            if (id > 0) parsed.add(FriendRequestEntry(id, name))
                        }
                    }
                    requests = parsed
                } else if (error.isBlank()) error = requestResult.message
            } catch (e: Exception) {
                error = e.message ?: if (english) "Connection error" else "خطا در اتصال به سرور"
            } finally { loading = false }
        }
    }

    fun searchUsers() {
        val query = searchText.trim()
        if (query.length < 3) {
            error = if (english) "Enter at least 3 characters" else "حداقل ۳ حرف وارد کن"
            return
        }
        if (searching) return
        scope.launch {
            searching = true
            error = ""
            message = ""
            try {
                val result = ApiClient.get("search_users.php?username=" + android.net.Uri.encode(query), token)
                if (result.success) {
                    searchResults = parseUsers(result.body, listOf("users", "results", "data"))
                    if (searchResults.isEmpty()) message = if (english) "No users found" else "کاربری پیدا نشد"
                } else error = result.message
            } catch (e: Exception) {
                error = e.message ?: if (english) "Search failed" else "جست‌وجو ناموفق بود"
            } finally { searching = false }
        }
    }

    LaunchedEffect(token) { refreshFriends() }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (english) "Friends" else "دوستان", color = DeepPurple, fontSize = 20.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { refreshFriends() }, enabled = !loading) {
                Text(if (english) "Refresh" else "تازه‌سازی")
            }
        }
        OutlinedTextField(
            value = searchText, onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text(if (english) "Search by username" else "جست‌وجو با نام کاربری") },
            shape = RoundedCornerShape(14.dp)
        )
        Button(onClick = { searchUsers() }, enabled = !searching,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Text(if (searching) { if (english) "Searching..." else "در حال جست‌وجو..." }
                else { if (english) "Search users" else "جست‌وجوی کاربران" })
        }
        if (error.isNotBlank()) Text(error, color = Color(0xFFB3261E), modifier = Modifier.padding(top = 6.dp))
        if (message.isNotBlank()) Text(message, color = Color(0xFF16803C), modifier = Modifier.padding(top = 6.dp))

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (searchResults.isNotEmpty()) {
                item { Text(if (english) "Search results" else "نتایج جست‌وجو",
                    color = DeepPurple, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp)) }
                items(searchResults, key = { "search_${it.id}" }) { user ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(user.username, color = DeepPurple, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            TextButton(onClick = {
                                scope.launch {
                                    try {
                                        val result = ApiClient.post("send_friend_request.php",
                                            org.json.JSONObject().put("user_id", user.id), token)
                                        message = result.message
                                        if (result.success) searchResults = searchResults.filterNot { it.id == user.id }
                                    } catch (e: Exception) {
                                        error = e.message ?: if (english) "Request failed" else "ارسال درخواست ناموفق بود"
                                    }
                                }
                            }) { Text(if (english) "Add" else "افزودن") }
                        }
                    }
                }
            }
            item { Text(if (english) "Incoming requests" else "درخواست‌های دریافتی",
                color = DeepPurple, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp, bottom = 4.dp)) }
            if (requests.isEmpty()) {
                item { Text(if (english) "No pending requests" else "درخواست در انتظاری وجود ندارد", color = Color.Gray) }
            } else {
                items(requests, key = { "request_${it.id}" }) { request ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(request.username.ifBlank { if (english) "User" else "کاربر" },
                                color = DeepPurple, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                scope.launch {
                                    try {
                                        val result = ApiClient.post("respond_friend_request.php",
                                            org.json.JSONObject().put("request_id", request.id).put("action", "accept"), token)
                                        message = result.message
                                        if (result.success) refreshFriends()
                                    } catch (e: Exception) {
                                        error = e.message ?: if (english) "Action failed" else "عملیات ناموفق بود"
                                    }
                                }
                            }) { Text(if (english) "Accept" else "تأیید", color = Color(0xFF16803C)) }
                            TextButton(onClick = {
                                scope.launch {
                                    try {
                                        val result = ApiClient.post("respond_friend_request.php",
                                            org.json.JSONObject().put("request_id", request.id).put("action", "reject"), token)
                                        message = result.message
                                        if (result.success) requests = requests.filterNot { it.id == request.id }
                                    } catch (e: Exception) {
                                        error = e.message ?: if (english) "Action failed" else "عملیات ناموفق بود"
                                    }
                                }
                            }) { Text(if (english) "Reject" else "رد", color = Color(0xFFB3261E)) }
                        }
                    }
                }
            }
            item { Text(if (english) "My friends" else "دوستان من",
                color = DeepPurple, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp, bottom = 4.dp)) }
            if (friends.isEmpty()) {
                item { Text(if (english) "Your friends list is empty" else "هنوز دوستی اضافه نکرده‌ای", color = Color.Gray) }
            } else {
                items(friends, key = { "friend_${it.id}" }) { friend ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(friend.username, color = DeepPurple, modifier = Modifier.weight(1f))
                            Text(if (english) "Friend" else "دوست", color = Color(0xFF16803C), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}




private data class GroupEntry(val id: Long, val title: String, val owner: String, val memberCount: Int)

@Composable
private fun GroupsScreen(english: Boolean, token: String, onOpenGroup: (GroupEntry) -> Unit) {
    var groups by remember { mutableStateOf<List<GroupEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var memberSearch by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<Pair<Long, String>>>(emptyList()) }
    var selectedMemberIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var searchingMembers by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    fun loadGroups() {
        if (loading) return
        scope.launch {
            loading = true; error = ""
            try {
                val result = ApiClient.get("my_groups.php", token)
                if (result.success) {
                    val arr = result.body.optJSONArray("groups") ?: result.body.optJSONArray("data")
                    val parsed = mutableListOf<GroupEntry>()
                    if (arr != null) for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val id = item.optLong("group_id", item.optLong("conversation_id", item.optLong("id")))
                        if (id > 0) parsed.add(GroupEntry(id, item.optString("title", if (english) "Group" else "گروه"), item.optString("owner_username", item.optString("owner", "")), item.optInt("member_count", 0)))
                    }
                    groups = parsed
                } else error = result.message.ifBlank { if (english) "Could not load groups" else "دریافت گروه‌ها ناموفق بود" }
            } catch (e: Exception) { error = e.message ?: if (english) "Connection error" else "خطا در اتصال" }
            finally { loading = false }
        }
    }
    LaunchedEffect(token) { loadGroups() }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (english) "My groups" else "گروه‌های من", color = DeepPurple, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { loadGroups() }, enabled = !loading) { Text(if (english) "Refresh" else "تازه‌سازی") }
        }
        Button(onClick = { creating = !creating; error = "" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Text(if (creating) { if (english) "Close" else "بستن" } else { if (english) "Create group" else "ساخت گروه" })
        }
        if (creating) {
            Card(Modifier.fillMaxWidth().padding(top = 8.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(12.dp)) {
                    OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(if (english) "Group name" else "نام گروه") })
                    OutlinedTextField(memberSearch, { memberSearch = it }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true, label = { Text(if (english) "Search members by username" else "جست‌وجوی اعضا با نام کاربری") })
                    Button(onClick = {
                        if (memberSearch.trim().length < 3) error = if (english) "Enter at least 3 characters" else "حداقل ۳ حرف وارد کن"
                        else scope.launch {
                            searchingMembers = true
                            try {
                                val result = ApiClient.get("search_users.php?username=" + android.net.Uri.encode(memberSearch.trim()), token)
                                if (result.success) {
                                    val arr = result.body.optJSONArray("users") ?: result.body.optJSONArray("results") ?: result.body.optJSONArray("data")
                                    val found = mutableListOf<Pair<Long, String>>()
                                    if (arr != null) for (i in 0 until arr.length()) {
                                        val u = arr.optJSONObject(i) ?: continue
                                        val id = u.optLong("id", u.optLong("user_id"))
                                        val name = u.optString("username", u.optString("name"))
                                        if (id > 0 && name.isNotBlank()) found.add(id to name)
                                    }
                                    searchResults = found
                                    if (found.isEmpty()) message = if (english) "No users found" else "کاربری پیدا نشد"
                                } else error = result.message.ifBlank { if (english) "Search failed" else "جست‌وجو ناموفق بود" }
                            } catch (e: Exception) { error = e.message ?: if (english) "Connection error" else "خطا در اتصال" }
                            finally { searchingMembers = false }
                        }
                    }, enabled = !searchingMembers, modifier = Modifier.fillMaxWidth()) { Text(if (searchingMembers) { if (english) "Searching..." else "در حال جست‌وجو..." } else { if (english) "Search users" else "جست‌وجوی کاربران" }) }
                    if (searchResults.isNotEmpty()) {
                        Text(if (english) "Select members" else "اعضای موردنظر را انتخاب کن", color = DeepPurple, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp))
                        searchResults.forEach { (userId, userName) ->
                            Row(Modifier.fillMaxWidth().clickable {
                                selectedMemberIds = if (selectedMemberIds.contains(userId)) selectedMemberIds - userId else selectedMemberIds + userId
                            }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.Checkbox(checked = selectedMemberIds.contains(userId), onCheckedChange = { checked ->
                                    selectedMemberIds = if (checked) selectedMemberIds + userId else selectedMemberIds - userId
                                })
                                Text(userName, color = DeepPurple)
                            }
                        }
                    }
                    Text((if (english) "Selected: " else "انتخاب‌شده: ") + selectedMemberIds.size, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(vertical = 4.dp))
                    Button(onClick = {
                        if (title.trim().length < 3) error = if (english) "Group name must have at least 3 characters" else "نام گروه باید حداقل ۳ حرف باشد"
                        else {
                            val ids = selectedMemberIds.toList()
                            scope.launch {
                                try {
                                    val arr = org.json.JSONArray(); ids.forEach { arr.put(it) }
                                    val result = ApiClient.post("create_group.php", org.json.JSONObject().put("title", title.trim()).put("member_ids", arr), token)
                                    if (result.success) { message = result.message.ifBlank { if (english) "Group created" else "گروه ساخته شد" }; title = ""; memberSearch = ""; searchResults = emptyList(); selectedMemberIds = emptySet(); creating = false; loadGroups() }
                                    else error = result.message.ifBlank { if (english) "Could not create group" else "ساخت گروه ناموفق بود" }
                                } catch (e: Exception) { error = e.message ?: if (english) "Connection error" else "خطا در اتصال" }
                            }
                        }
                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text(if (english) "Create" else "ایجاد گروه") }
                }
            }
        }
        if (error.isNotBlank()) Text(error, color = Color(0xFFB3261E), modifier = Modifier.padding(vertical = 6.dp))
        if (message.isNotBlank()) Text(message, color = Color(0xFF16803C), modifier = Modifier.padding(vertical = 6.dp))
        if (loading) CircularProgressIndicator(color = Purple, modifier = Modifier.align(Alignment.CenterHorizontally).padding(10.dp))
        if (!loading && groups.isEmpty() && error.isEmpty()) EmptyState(if (english) "No groups yet" else "هنوز گروهی نداری", if (english) "Create a group to start chatting." else "برای شروع گفتگو یک گروه بساز.")
        else LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(groups, key = { it.id }) { group ->
                Card(Modifier.fillMaxWidth().clickable { onOpenGroup(group) }, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(group.title, color = DeepPurple, fontWeight = FontWeight.Bold)
                            Text((if (english) "Members: " else "اعضا: ") + group.memberCount + if (group.owner.isNotBlank()) " · " + (if (english) "Owner: " else "سازنده: ") + group.owner else "", color = Color.Gray, fontSize = 12.sp)
                        }
                        Text(if (english) "Open" else "بازکردن", color = Purple)
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupChatScreen(english: Boolean, token: String, group: GroupEntry, onBack: () -> Unit) {
    var messages by remember(group.id) { mutableStateOf<List<RoomMessage>>(emptyList()) }
    var draft by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var memberQuery by remember { mutableStateOf("") }
    var memberResults by remember { mutableStateOf<List<Pair<Long, String>>>(emptyList()) }
    var searchingMembers by remember { mutableStateOf(false) }
    var memberActionBusy by remember { mutableStateOf(false) }
    var memberMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    fun refresh() {
        if (loading) return
        scope.launch {
            loading = true
            try {
                val result = ApiClient.get("group_messages.php?group_id=${group.id}", token)
                if (result.success) {
                    val arr = result.body.optJSONArray("messages") ?: result.body.optJSONArray("data")
                    val parsed = mutableListOf<RoomMessage>()
                    if (arr != null) for (i in 0 until arr.length()) {
                        val m = arr.optJSONObject(i) ?: continue
                        parsed.add(RoomMessage(m.optLong("id"), m.optString("username", m.optString("sender_username", "")), m.optString("body", ""), m.optString("created_at", ""), m.optBoolean("is_mine", false), m.optString("message_type", "text")))
                    }
                    messages = parsed; error = ""
                } else error = result.message.ifBlank { if (english) "Could not load messages" else "دریافت پیام‌ها ناموفق بود" }
            } catch (e: Exception) { error = e.message ?: if (english) "Connection error" else "خطا در اتصال" }
            finally { loading = false }
        }
    }
    LaunchedEffect(group.id) { refresh() }
    Column(Modifier.fillMaxSize().background(Page).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Text(if (english) "Back" else "بازگشت") }
            Text(group.title, color = DeepPurple, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { refresh() }, enabled = !loading) { Text(if (english) "Refresh" else "تازه‌سازی") }
        }
        if (error.isNotBlank()) Text(error, color = Color(0xFFB3261E))
        Card(Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(10.dp)) {
                Text(if (english) "Group member management" else "مدیریت اعضای گروه", color = DeepPurple, fontWeight = FontWeight.Bold)
                OutlinedTextField(memberQuery, { memberQuery = it }, modifier = Modifier.fillMaxWidth().padding(top = 5.dp), singleLine = true,
                    label = { Text(if (english) "Search username" else "جست‌وجوی نام کاربری") })
                Button(onClick = {
                    if (memberQuery.trim().length < 3) memberMessage = if (english) "Enter at least 3 characters" else "حداقل ۳ حرف وارد کن"
                    else scope.launch {
                        searchingMembers = true; memberMessage = ""
                        try {
                            val result = ApiClient.get("search_users.php?username=" + android.net.Uri.encode(memberQuery.trim()), token)
                            if (result.success) {
                                val arr = result.body.optJSONArray("users") ?: result.body.optJSONArray("results") ?: result.body.optJSONArray("data")
                                val found = mutableListOf<Pair<Long, String>>()
                                if (arr != null) for (i in 0 until arr.length()) {
                                    val user = arr.optJSONObject(i) ?: continue
                                    val id = user.optLong("id", user.optLong("user_id"))
                                    val name = user.optString("username", user.optString("name"))
                                    if (id > 0 && name.isNotBlank()) found.add(id to name)
                                }
                                memberResults = found
                                if (found.isEmpty()) memberMessage = if (english) "No users found" else "کاربری پیدا نشد"
                            } else memberMessage = result.message
                        } catch (e: Exception) { memberMessage = e.message ?: if (english) "Search failed" else "جست‌وجو ناموفق بود" }
                        finally { searchingMembers = false }
                    }
                }, enabled = !searchingMembers, modifier = Modifier.fillMaxWidth()) {
                    Text(if (searchingMembers) { if (english) "Searching..." else "در حال جست‌وجو..." } else { if (english) "Find users" else "جست‌وجوی کاربران" })
                }
                memberResults.forEach { (userId, userName) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(userName, color = DeepPurple, modifier = Modifier.weight(1f))
                        TextButton(enabled = !memberActionBusy, onClick = {
                            scope.launch {
                                memberActionBusy = true
                                try {
                                    val result = ApiClient.post("add_group_member.php", org.json.JSONObject().put("group_id", group.id).put("user_id", userId), token)
                                    memberMessage = result.message.ifBlank { if (result.success) { if (english) "Member added" else "عضو اضافه شد" } else { if (english) "Could not add member" else "افزودن عضو ناموفق بود" } }
                                } catch (e: Exception) { memberMessage = e.message ?: if (english) "Action failed" else "عملیات ناموفق بود" }
                                finally { memberActionBusy = false }
                            }
                        }) { Text(if (english) "Add" else "افزودن") }
                        TextButton(enabled = !memberActionBusy, onClick = {
                            scope.launch {
                                memberActionBusy = true
                                try {
                                    val result = ApiClient.post("remove_group_member.php", org.json.JSONObject().put("group_id", group.id).put("user_id", userId), token)
                                    memberMessage = result.message.ifBlank { if (result.success) { if (english) "Member removed" else "عضو حذف شد" } else { if (english) "Could not remove member" else "حذف عضو ناموفق بود" } }
                                } catch (e: Exception) { memberMessage = e.message ?: if (english) "Action failed" else "عملیات ناموفق بود" }
                                finally { memberActionBusy = false }
                            }
                        }) { Text(if (english) "Remove" else "حذف", color = Color(0xFFB3261E)) }
                    }
                }
                if (memberMessage.isNotBlank()) Text(memberMessage, color = Color(0xFF16803C), fontSize = 12.sp)
                Text(if (english) "Only the group owner can change membership." else "فقط سازنده گروه اجازه تغییر اعضا را دارد.", color = Color.Gray, fontSize = 11.sp)
            }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages, key = { it.id }) { msg ->
                Column(Modifier.fillMaxWidth(), horizontalAlignment = if (msg.mine) Alignment.End else Alignment.Start) {
                    Text(msg.sender, color = Purple, fontSize = 11.sp)
                    Surface(color = if (msg.mine) Color(0xFFE9D9FF) else Color.White, shape = RoundedCornerShape(14.dp)) { MessageBody(english, msg.body, msg.messageType) }
                    if (msg.time.isNotBlank()) Text(msg.time, color = Color.Gray, fontSize = 9.sp)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            MediaUploadButton(english, token, group.id, onUploaded = { refresh() }, onError = { error = it })
            OutlinedTextField(draft, { draft = it }, modifier = Modifier.weight(1f), singleLine = true, label = { Text(if (english) "Message" else "پیام شما") })
            androidx.compose.material3.IconButton(onClick = {
                val body = draft.trim()
                if (body.isNotEmpty() && !sending) scope.launch {
                    sending = true
                    try {
                        val result = ApiClient.post("send_group_message.php", org.json.JSONObject().put("group_id", group.id).put("body", body), token)
                        if (result.success) { draft = ""; refresh() } else error = result.message
                    } catch (e: Exception) { error = e.message ?: if (english) "Send failed" else "ارسال ناموفق بود" }
                    finally { sending = false }
                }
            }, enabled = draft.isNotBlank() && !sending) { Icon(Icons.Default.Send, null, tint = Purple) }
        }
    }
}

private data class RoomEntry(
    val id: Long,
    val title: String,
    val description: String,
    val memberCount: Int,
    val isPublic: Boolean
)

@Composable
private fun RoomsScreen(english: Boolean, token: String, onOpenRoom: (RoomEntry) -> Unit) {
    var searchText by remember { mutableStateOf("") }
    var rooms by remember { mutableStateOf<List<RoomEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }
    var createTitle by remember { mutableStateOf("") }
    var createDescription by remember { mutableStateOf("") }
    var createPublic by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var joinedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    val scope = rememberCoroutineScope()

    fun loadRooms(query: String = searchText) {
        if (loading) return
        scope.launch {
            loading = true
            error = ""
            try {
                val suffix = query.trim().takeIf { it.isNotEmpty() }?.let {
                    "?search=" + android.net.Uri.encode(it)
                } ?: ""
                val result = ApiClient.get("rooms.php" + suffix, token)
                if (result.success) {
                    // APIs may return the room list at the root, under data/result,
                    // or nested one level deeper. Accept the common response shapes.
                    val roots = mutableListOf<org.json.JSONObject>()
                    roots.add(result.body)
                    result.body.optJSONObject("data")?.let { roots.add(it) }
                    result.body.optJSONObject("result")?.let { roots.add(it) }
                    var array: org.json.JSONArray? = null
                    for (root in roots) {
                        array = root.optJSONArray("rooms")
                            ?: root.optJSONArray("items")
                            ?: root.optJSONArray("results")
                            ?: root.optJSONArray("conversations")
                            ?: root.optJSONArray("data")
                        if (array != null) break
                    }
                    val parsed = mutableListOf<RoomEntry>()
                    if (array != null) {
                        for (i in 0 until array.length()) {
                            val item = array.optJSONObject(i) ?: continue
                            val id = item.optLong(
                                "room_id",
                                item.optLong("id", item.optLong("chat_room_id", item.optLong("conversation_id")))
                            )
                            if (id <= 0) continue
                            val title = item.optString(
                                "title",
                                item.optString("room_title", item.optString("room_name", item.optString("name", "")))
                            ).ifBlank { if (english) "Chat room" else "اتاق گفتگو" }
                            val publicValue = item.opt("is_public")
                            val isPublic = when (publicValue) {
                                is Number -> publicValue.toInt() == 1
                                is Boolean -> publicValue
                                is String -> publicValue == "1" || publicValue.equals("true", true) || publicValue.equals("public", true)
                                else -> item.optBoolean("public", true)
                            }
                            parsed.add(RoomEntry(
                                id,
                                title,
                                item.optString("description", item.optString("room_description", "")),
                                item.optInt("member_count", item.optInt("members_count", item.optInt("members", 0))),
                                isPublic
                            ))
                        }
                    }
                    // Do not wipe a just-created room from the screen if the list endpoint
                    // temporarily returns an empty list; allow the user to refresh again.
                    rooms = if (query.isBlank() && parsed.isEmpty() && rooms.isNotEmpty()) rooms else parsed
                } else {
                    error = result.message.ifBlank { if (english) "Could not load rooms" else "دریافت اتاق‌ها ناموفق بود" }
                }
            } catch (e: Exception) {
                error = e.message ?: if (english) "Connection error" else "خطا در اتصال به سرور"
            } finally { loading = false }
        }
    }

    LaunchedEffect(token) { loadRooms("") }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (english) "Chat rooms" else "اتاق‌های گفتگو",
                color = DeepPurple, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            TextButton(onClick = { loadRooms() }, enabled = !loading) {
                Text(if (english) "Refresh" else "تازه‌سازی")
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = searchText, onValueChange = { searchText = it },
                modifier = Modifier.weight(1f), singleLine = true,
                label = { Text(if (english) "Search rooms" else "جست‌وجوی اتاق‌ها") },
                shape = RoundedCornerShape(13.dp)
            )
            TextButton(onClick = { loadRooms() }, enabled = !loading) {
                Text(if (english) "Search" else "جست‌وجو")
            }
        }
        Button(
            onClick = { creating = !creating; error = ""; message = "" },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple)
        ) {
            Text(if (creating) { if (english) "Close form" else "بستن فرم" }
                else { if (english) "Create a room" else "ساخت اتاق جدید" })
        }
        if (creating) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    OutlinedTextField(
                        value = createTitle, onValueChange = { createTitle = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text(if (english) "Room name" else "نام اتاق") }
                    )
                    OutlinedTextField(
                        value = createDescription, onValueChange = { createDescription = it },
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        label = { Text(if (english) "Description (optional)" else "توضیحات (اختیاری)") },
                        maxLines = 2
                    )
                    TextButton(onClick = { createPublic = !createPublic }) {
                        Text(if (createPublic) {
                            if (english) "Visibility: Public (tap to make private)" else "وضعیت: عمومی (برای خصوصی‌کردن بزن)"
                        } else {
                            if (english) "Visibility: Private (tap to make public)" else "وضعیت: خصوصی (برای عمومی‌کردن بزن)"
                        })
                    }
                    Button(
                        onClick = {
                            if (createTitle.trim().length < 3) {
                                error = if (english) "Room name must have at least 3 characters" else "نام اتاق باید حداقل ۳ حرف باشد"
                            } else {
                                scope.launch {
                                    try {
                                        val result = ApiClient.post(
                                            "create_room.php",
                                            org.json.JSONObject()
                                                .put("title", createTitle.trim())
                                                .put("description", createDescription.trim())
                                                .put("is_public", if (createPublic) 1 else 0),
                                            token
                                        )
                                        if (result.success) {
                                            message = result.message.ifBlank { if (english) "Room created" else "اتاق ساخته شد" }
                                            createTitle = ""
                                            createDescription = ""
                                            creating = false
                                            loadRooms("")
                                        } else {
                                            error = result.message.ifBlank { if (english) "Could not create room" else "ساخت اتاق ناموفق بود" }
                                        }
                                    } catch (e: Exception) {
                                        error = e.message ?: if (english) "Connection error" else "خطا در اتصال به سرور"
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple)
                    ) { Text(if (english) "Create" else "ساخت اتاق") }
                }
            }
        }
        if (error.isNotBlank()) Text(error, color = Color(0xFFB3261E), modifier = Modifier.padding(top = 6.dp))
        if (message.isNotBlank()) Text(message, color = Color(0xFF16803C), modifier = Modifier.padding(top = 6.dp))
        if (loading) CircularProgressIndicator(color = Purple,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(10.dp))
        if (!loading && rooms.isEmpty() && error.isEmpty()) {
            EmptyState(
                if (english) "No public rooms found" else "اتاق عمومی‌ای پیدا نشد",
                if (english) "Create a room or try another search." else "یک اتاق بساز یا عبارت دیگری جست‌وجو کن."
            )
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(rooms, key = { it.id }) { room ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(13.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(room.title, color = DeepPurple, fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp, modifier = Modifier.weight(1f))
                                Text(
                                    if (room.isPublic) { if (english) "Public" else "عمومی" }
                                    else { if (english) "Private" else "خصوصی" },
                                    color = if (room.isPublic) Color(0xFF16803C) else Purple,
                                    fontSize = 11.sp
                                )
                            }
                            if (room.description.isNotBlank()) {
                                Text(room.description, color = Color.Gray, fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 4.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                                Text(
                                    if (english) "${room.memberCount} members" else "${room.memberCount} عضو",
                                    color = Color.Gray, fontSize = 12.sp, modifier = Modifier.weight(1f)
                                )
                                if (joinedIds.contains(room.id)) {
                                    TextButton(onClick = { onOpenRoom(room) }) {
                                        Text(if (english) "Open room" else "ورود به اتاق")
                                    }
                                } else if (room.isPublic) {
                                    TextButton(onClick = {
                                        scope.launch {
                                            try {
                                                val result = ApiClient.post(
                                                    "join_room.php",
                                                    org.json.JSONObject().put("room_id", room.id),
                                                    token
                                                )
                                                if (result.success) {
                                                    joinedIds = joinedIds + room.id
                                                    message = result.message.ifBlank { if (english) "Joined the room" else "عضویت انجام شد" }
                                                    onOpenRoom(room)
                                                } else {
                                                    error = result.message.ifBlank { if (english) "Could not join room" else "عضویت ناموفق بود" }
                                                }
                                            } catch (e: Exception) {
                                                error = e.message ?: if (english) "Connection error" else "خطا در اتصال به سرور"
                                            }
                                        }
                                    }) { Text(if (english) "Join" else "عضویت") }
                                } else {
                                    Text(if (english) "Invitation only" else "فقط با دعوت",
                                        color = Color.Gray, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


private data class RoomMessage(
    val id: Long,
    val sender: String,
    val body: String,
    val time: String,
    val mine: Boolean,
    val messageType: String = "text"
)

@Composable
private fun RoomChatScreen(english: Boolean, token: String, room: RoomEntry, onBack: () -> Unit) {
    var messages by remember(room.id) { mutableStateOf<List<RoomMessage>>(emptyList()) }
    var members by remember(room.id) { mutableStateOf<List<String>>(emptyList()) }
    var draft by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun refresh() {
        if (loading) return
        scope.launch {
            loading = true
            error = ""
            try {
                val msgResult = ApiClient.get("room_messages.php?room_id=${room.id}", token)
                if (msgResult.success) {
                    val arr = msgResult.body.optJSONArray("messages") ?: msgResult.body.optJSONArray("data")
                    val parsed = mutableListOf<RoomMessage>()
                    if (arr != null) for (i in 0 until arr.length()) {
                        val m = arr.optJSONObject(i) ?: continue
                        parsed.add(RoomMessage(m.optLong("id"), m.optString("username", m.optString("sender_username", "")), m.optString("body", ""), m.optString("created_at", ""), m.optBoolean("is_mine", false), m.optString("message_type", "text")))
                    }
                    messages = parsed
                } else error = msgResult.message.ifBlank { if (english) "Could not load messages" else "دریافت پیام‌ها ناموفق بود" }
                val memberResult = ApiClient.get("room_members.php?room_id=${room.id}", token)
                if (memberResult.success) {
                    val arr = memberResult.body.optJSONArray("members") ?: memberResult.body.optJSONArray("data")
                    val names = mutableListOf<String>()
                    if (arr != null) for (i in 0 until arr.length()) {
                        val m = arr.optJSONObject(i) ?: continue
                        names.add(m.optString("username", m.optString("name", "")))
                    }
                    members = names.filter { it.isNotBlank() }
                }
            } catch (e: Exception) { error = e.message ?: if (english) "Connection error" else "خطا در اتصال" }
            finally { loading = false }
        }
    }
    LaunchedEffect(room.id) { refresh() }
    Column(Modifier.fillMaxSize().background(Page).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Text(if (english) "Back" else "بازگشت") }
            Text(room.title, color = DeepPurple, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { refresh() }, enabled = !loading) { Text(if (english) "Refresh" else "تازه‌سازی") }
        }
        if (members.isNotEmpty()) Text((if (english) "Members: " else "اعضا: ") + members.joinToString(", "), color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
        if (error.isNotBlank()) Text(error, color = Color(0xFFB3261E), modifier = Modifier.padding(6.dp))
        if (loading && messages.isEmpty()) CircularProgressIndicator(color = Purple, modifier = Modifier.align(Alignment.CenterHorizontally).padding(12.dp))
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp), reverseLayout = false) {
            items(messages, key = { it.id }) { msg ->
                Column(Modifier.fillMaxWidth(), horizontalAlignment = if (msg.mine) Alignment.End else Alignment.Start) {
                    Text(msg.sender, color = Purple, fontSize = 11.sp)
                    Surface(color = if (msg.mine) Color(0xFFE9D9FF) else Color.White, shape = RoundedCornerShape(14.dp)) {
                        MessageBody(english, msg.body, msg.messageType)
                    }
                    if (msg.time.isNotBlank()) Text(msg.time, color = Color.Gray, fontSize = 9.sp)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            MediaUploadButton(english, token, room.id, onUploaded = { refresh() }, onError = { error = it })
            OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f), singleLine = true, label = { Text(if (english) "Message" else "پیام شما") })
            androidx.compose.material3.IconButton(onClick = {
                val text = draft.trim()
                if (text.isNotEmpty() && !sending) scope.launch {
                    sending = true
                    try {
                        val result = ApiClient.post("send_message.php", org.json.JSONObject().put("conversation_id", room.id).put("body", text), token)
                        if (result.success) { draft = ""; refresh() } else error = result.message
                    } catch (e: Exception) { error = e.message ?: if (english) "Send failed" else "ارسال ناموفق بود" }
                    finally { sending = false }
                }
            }, enabled = draft.isNotBlank() && !sending) { Icon(Icons.Default.Send, contentDescription = if (english) "Send" else "ارسال", tint = Purple) }
        }
    }
}

@Composable
private fun ConversationList(english: Boolean) {
    val conversations = if (english) listOf(
        "Public chat room" to "Welcome to Yahoo bandar",
        "Friends group" to "Your group conversations will appear here",
        "Private messages" to "Your one-to-one messages will appear here"
    ) else listOf(
        "اتاق گفتگوی عمومی" to "به Yahoo bandar خوش آمدید",
        "گروه دوستان" to "گفتگوهای گروهی شما اینجا قرار می‌گیرند",
        "پیام‌های خصوصی" to "پیام‌های دونفره در این بخش نمایش داده می‌شوند"
    )
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(if (english) "Recent conversations" else "آخرین گفتگوها", color = DeepPurple, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        items(conversations) { (title, subtitle) ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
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
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = DeepPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
    }
}
