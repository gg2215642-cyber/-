
package dz.chu.constantine.moumougardien

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

data class Agent(
    val id: Int,
    val name: String,
    val group: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MoumouApp(this)
            }
        }
    }
}

@Composable
fun MoumouApp(context: Context) {

    val prefs = remember {
        context.getSharedPreferences("MoumouGardien", Context.MODE_PRIVATE)
    }

    var loggedIn by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }

    val agents = remember {
        mutableStateListOf<Agent>().apply {
            try {
                val json = JSONArray(prefs.getString("agents", "[]"))
                for (i in 0 until json.length()) {
                    val item = json.getJSONObject(i)
                    add(
                        Agent(
                            item.getInt("id"),
                            item.getString("name"),
                            item.getInt("group")
                        )
                    )
                }
            } catch (_: Exception) {}
        }
    }

    fun saveAgents() {
        val json = JSONArray()
        agents.forEach {
            json.put(
                JSONObject().apply {
                    put("id", it.id)
                    put("name", it.name)
                    put("group", it.group)
                }
            )
        }
        prefs.edit().putString("agents", json.toString()).apply()
    }

    var screen by remember { mutableStateOf("الرئيسية") }
    var showAdd by remember { mutableStateOf(false) }
    var agentName by remember { mutableStateOf("") }
    var agentGroup by remember { mutableStateOf("1") }

    val posts = listOf(
        "المدخل الرئيسي — 2 أعوان",
        "الاستعجالات — 2 أعوان",
        "الرواق — عون واحد",
        "السكانير — عون واحد",
        "مصلحة الأمومة — عون واحد",
        "أمراض القلب — عون واحد",
        "الطب الداخلي — عون واحد",
        "ابن سينا — عون واحد"
    )

    if (!loggedIn) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Moumou Gardien",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(20.dp))
            Text("أدخل رمز الدخول")
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it },
                label = { Text("PIN") }
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                val savedPin = prefs.getString("pin", "1234")
                if (pin == savedPin) loggedIn = true
            }) {
                Text("دخول")
            }
            Text("رمز الدخول الأولي: 1234")
        }
    } else {

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Moumou Gardien") }
                )
            }
        ) { padding ->

            Column(
                Modifier.fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {

                Text(
                    "المستشفى الجامعي الحكيم ابن باديس – قسنطينة",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("الرئيسية", "الأعوان", "الأفواج", "المناصب")
                        .forEach { item ->
                            FilterChip(
                                selected = screen == item,
                                onClick = { screen = item },
                                label = { Text(item) }
                            )
                        }
                }

                Spacer(Modifier.height(16.dp))

                when (screen) {

                    "الرئيسية" -> {
                        Text(
                            "لوحة التحكم",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(Modifier.height(16.dp))
                        Text("نظام المناوبة: 24 ساعة عمل / 96 ساعة راحة")
                        Spacer(Modifier.height(12.dp))
                        Text("عدد الأفواج: 5")
                        Text("عدد الأعوان المسجلين: ${agents.size}")
                        Text("العدد المستهدف: 50 عوناً")
                        Text("عدد مناصب الحراسة: 8")
                        Text("عدد الأعوان في الحراسة: 10")
                        Spacer(Modifier.height(20.dp))
                        Text("مرحباً بك في نظام تسيير الحراسة")
                    }

                    "الأعوان" -> {
                        Text(
                            "قائمة الأعوان",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(Modifier.height(10.dp))

                        Button(onClick = { showAdd = true }) {
                            Text("إضافة عون جديد")
                        }

                        Spacer(Modifier.height(12.dp))

                        LazyColumn {
                            items(agents, key = { it.id }) { agent ->
                                Card(
                                    Modifier.fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(
                                            agent.name,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text("الفوج ${agent.group}")
                                        TextButton(onClick = {
                                            agents.remove(agent)
                                            saveAgents()
                                        }) {
                                            Text("حذف العون")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "الأفواج" -> {
                        Text(
                            "الأفواج الخمسة",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(Modifier.height(12.dp))

                        LazyColumn {
                            items((1..5).toList()) { group ->
                                val members = agents.filter {
                                    it.group == group
                                }
                                Card(
                                    Modifier.fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(
                                            "الفوج $group",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text("عدد الأعوان: ${members.size}")
                                        members.forEach {
                                            Text("• ${it.name}")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "المناصب" -> {
                        Text(
                            "مناصب الحراسة",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(Modifier.height(12.dp))

                        LazyColumn {
                            items(posts) { post ->
                                Card(
                                    Modifier.fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        post,
                                        Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("إضافة عون") },
            text = {
                Column {
                    OutlinedTextField(
                        value = agentName,
                        onValueChange = { agentName = it },
                        label = { Text("اسم العون") }
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = agentGroup,
                        onValueChange = { agentGroup = it },
                        label = { Text("رقم الفوج من 1 إلى 5") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val group = agentGroup.toIntOrNull()
                    if (agentName.isNotBlank() && group in 1..5) {
                        agents.add(
                            Agent(
                                (agents.maxOfOrNull { it.id } ?: 0) + 1,
                                agentName.trim(),
                                group!!
                            )
                        )
                        saveAgents()
                        agentName = ""
                        agentGroup = "1"
                        showAdd = false
                    }
                }) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
