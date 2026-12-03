package ir.farhadkamali.yahoobandar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Purple = Color(0xFF7200D8)
private val DeepPurple = Color(0xFF190044)
private val Page = Color(0xFFF7F4FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { YahooBandarApp() }
    }
}

@Composable
private fun YahooBandarApp() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            var selectedTab by remember { mutableIntStateOf(0) }
            Scaffold(
                containerColor = Page,
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Icon(Icons.Default.ChatBubble, contentDescription = "گفتگوها") },
                            label = { Text("گفتگوها") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Default.People, contentDescription = "دوستان") },
                            label = { Text("دوستان") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(Icons.Default.Groups, contentDescription = "اتاق‌ها") },
                            label = { Text("اتاق‌ها") }
                        )
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding)
                ) {
                    Surface(color = DeepPurple, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(horizontal = 22.dp, vertical = 24.dp)) {
                            Text("Yahoo bandar", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text("پیام‌رسان دوستان و گروه‌ها", color = Color(0xFFE2D4FF), fontSize = 14.sp)
                        }
                    }
                    when (selectedTab) {
                        0 -> ConversationList()
                        1 -> EmptyState("دوستان", "فهرست دوستان اینجا نمایش داده می‌شود")
                        else -> EmptyState("اتاق‌های گفتگو", "اتاق‌های عمومی و خصوصی اینجا نمایش داده می‌شوند")
                    }
                }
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
        item {
            Text("آخرین گفتگوها", color = DeepPurple, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp))
        }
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
                        BoxIcon()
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
private fun BoxIcon() {
    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
        Icon(Icons.Default.ChatBubble, contentDescription = null, tint = Purple)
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
