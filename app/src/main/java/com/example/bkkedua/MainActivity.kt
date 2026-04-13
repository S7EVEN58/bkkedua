package com.example.bkkedua

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bkkedua.ui.theme.BkkeduaTheme
import java.util.UUID

// --- Data Models ---
data class SchoolUser(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val role: String,
    val schoolClass: String
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String,
    val message: String,
    val isMe: Boolean
)

data class Appointment(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val date: String,
    val time: String
)

data class Article(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String
)

data class Counselor(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val specialty: String
)

data class Report(
    val id: String = UUID.randomUUID().toString(),
    val category: String,
    val description: String,
    val isAnonymous: Boolean,
    val status: String = "Pending"
)

data class Announcement(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val date: String,
    val content: String
)

data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val mood: String,
    val note: String,
    val date: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BkkeduaTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var authScreen by remember { mutableStateOf("login") }
    var currentUser by remember { mutableStateOf<SchoolUser?>(null) }
    var currentScreen by remember { mutableStateOf("home") }
    
    // Global States
    var userList by remember { mutableStateOf(listOf(
        SchoolUser(name = "Budi Santoso", role = "Siswa", schoolClass = "XII-A"),
        SchoolUser(name = "Siti Aminah", role = "Siswa", schoolClass = "XI-B"),
        SchoolUser(name = "Pak Ahmad", role = "Guru BK", schoolClass = "-")
    )) }
    
    var chatMessages by remember { mutableStateOf(listOf(
        ChatMessage(sender = "Konselor", message = "Halo, ada yang bisa saya bantu?", isMe = false)
    )) }

    var appointments by remember { mutableStateOf(listOf(
        Appointment(title = "Konsultasi Rutin", date = "2024-05-20", time = "10:00")
    )) }

    var reportList by remember { mutableStateOf(listOf<Report>()) }
    var moodList by remember { mutableStateOf(listOf<MoodEntry>()) }

    var announcementList by remember { mutableStateOf(listOf(
        Announcement(title = "Seminar Kesehatan Mental", date = "25 Mei 2024", content = "Jangan lewatkan seminar penting tentang manajemen stres di Aula Sekolah."),
        Announcement(title = "Libur Layanan BK", date = "1 Juni 2024", content = "Layanan tatap muka diliburkan karena libur nasional.")
    )) }

    val articles = listOf(
        Article(title = "Mengelola Stres Ujian", description = "Tips praktis untuk tetap tenang saat menghadapi ujian akhir sekolah."),
        Article(title = "Pentingnya Self-Care", description = "Mengapa menjaga kesehatan mental sama pentingnya dengan kesehatan fisik."),
        Article(title = "Membangun Kepercayaan Diri", description = "Langkah-langkah kecil untuk merasa lebih yakin pada kemampuan diri sendiri.")
    )

    val counselors = listOf(
        Counselor(name = "Ibu Maya, S.Psi", specialty = "Psikologi Remaja"),
        Counselor(name = "Bapak Rizky, M.Pd", specialty = "Bimbingan Karir")
    )

    if (!isLoggedIn) {
        when (authScreen) {
            "login" -> LoginScreen(
                onLoginSuccess = { user ->
                    currentUser = user
                    isLoggedIn = true
                },
                onNavigateToRegister = { authScreen = "register" }
            )
            "register" -> RegisterScreen(
                onRegisterSuccess = { user ->
                    userList = userList + user
                    currentUser = user
                    isLoggedIn = true
                },
                onNavigateToLogin = { authScreen = "login" }
            )
        }
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = currentScreen == "home",
                        onClick = { currentScreen = "home" },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                        label = { Text("Beranda") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == "users",
                        onClick = { currentScreen = "users" },
                        icon = { Icon(Icons.Default.Person, contentDescription = "User") },
                        label = { Text("User") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == "profil",
                        onClick = { currentScreen = "profil" },
                        icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profil") },
                        label = { Text("Profil") }
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentScreen) {
                    "home" -> MainScreen(onNavigate = { currentScreen = it })
                    "users" -> UserManagementScreen(
                        users = userList,
                        onAddUser = { user -> userList = userList + user },
                        onDeleteUser = { id -> userList = userList.filter { it.id != id } },
                        onUpdateUser = { updatedUser -> 
                            userList = userList.map { if (it.id == updatedUser.id) updatedUser else it }
                        }
                    )
                    "chat" -> ChatScreen(
                        messages = chatMessages,
                        onSendMessage = { text -> chatMessages = chatMessages + ChatMessage(sender = "Saya", message = text, isMe = true) },
                        onBack = { currentScreen = "home" }
                    )
                    "jadwal" -> ScheduleScreen(
                        appointments = appointments,
                        onAddAppointment = { appt -> appointments = appointments + appt },
                        onDeleteAppointment = { id -> appointments = appointments.filter { it.id != id } },
                        onBack = { currentScreen = "home" }
                    )
                    "edukasi" -> EducationScreen(articles = articles, onBack = { currentScreen = "home" })
                    "konselor" -> CounselorScreen(counselors = counselors, onBack = { currentScreen = "home" })
                    "laporan" -> ReportScreen(
                        reports = reportList,
                        onAddReport = { r -> reportList = reportList + r },
                        onBack = { currentScreen = "home" }
                    )
                    "mood" -> MoodTrackerScreen(
                        moods = moodList,
                        onAddMood = { m -> moodList = listOf(m) + moodList },
                        onBack = { currentScreen = "home" }
                    )
                    "pengumuman" -> AnnouncementScreen(announcements = announcementList, onBack = { currentScreen = "home" })
                    "profil" -> ProfileScreen(
                        user = currentUser!!,
                        onLogout = { isLoggedIn = false; authScreen = "login"; currentScreen = "home" }
                    )
                }
            }
        }
    }
}

// --- Auth Screens ---

@Composable
fun LoginScreen(onLoginSuccess: (SchoolUser) -> Unit, onNavigateToRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(100.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Login BK School", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Silakan masuk untuk melanjutkan", color = MaterialTheme.colorScheme.secondary)
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email/Username") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Email, null) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Lock, null) }
        )
        
        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp), fontSize = 14.sp)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                if (email.isNotBlank() && password.isNotBlank()) {
                    onLoginSuccess(SchoolUser(name = email.substringBefore("@"), role = "Siswa", schoolClass = "XII-B"))
                } else {
                    error = "Email dan password harus diisi"
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Masuk", fontWeight = FontWeight.Bold)
        }
        
        TextButton(onClick = onNavigateToRegister, modifier = Modifier.padding(top = 16.dp)) {
            Text("Belum punya akun? Daftar di sini")
        }
    }
}

@Composable
fun RegisterScreen(onRegisterSuccess: (SchoolUser) -> Unit, onNavigateToLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var schoolClass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Daftar Akun Baru", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Lengkapi data diri Anda", color = MaterialTheme.colorScheme.secondary)
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nama Lengkap") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Person, null) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Email, null) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = schoolClass,
            onValueChange = { schoolClass = it },
            label = { Text("Kelas (Contoh: XII-A)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Home, null) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Lock, null) }
        )
        
        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp), fontSize = 14.sp)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                if (name.isNotBlank() && email.isNotBlank() && password.isNotBlank() && schoolClass.isNotBlank()) {
                    onRegisterSuccess(SchoolUser(name = name, role = "Siswa", schoolClass = schoolClass))
                } else {
                    error = "Semua field harus diisi"
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Daftar Sekarang", fontWeight = FontWeight.Bold)
        }
        
        TextButton(onClick = onNavigateToLogin, modifier = Modifier.padding(top = 16.dp)) {
            Text("Sudah punya akun? Login di sini")
        }
    }
}

// --- Main Screens ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onNavigate: (String) -> Unit) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Bimbingan Konseling", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).fillMaxSize().padding(16.dp)
        ) {
            Text("Selamat Datang!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Apa yang ingin Anda lakukan hari ini?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(bottom = 24.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item { MenuCard("Konsultasi Chat", Icons.Default.Email, MaterialTheme.colorScheme.primaryContainer) { onNavigate("chat") } }
                item { MenuCard("Jadwal Temu", Icons.Default.DateRange, MaterialTheme.colorScheme.secondaryContainer) { onNavigate("jadwal") } }
                item { MenuCard("Mood Tracker", Icons.Default.Favorite, Color(0xFFFFE0E0)) { onNavigate("mood") } }
                item { MenuCard("Lapor Masalah", Icons.Default.Warning, MaterialTheme.colorScheme.tertiaryContainer) { onNavigate("laporan") } }
                item { MenuCard("Pengumuman", Icons.Default.Notifications, MaterialTheme.colorScheme.primaryContainer) { onNavigate("pengumuman") } }
                item { MenuCard("Materi Edukasi", Icons.Default.Info, MaterialTheme.colorScheme.surfaceVariant) { onNavigate("edukasi") } }
                item { MenuCard("Profil Konselor", Icons.Default.AccountBox, MaterialTheme.colorScheme.surfaceVariant) { onNavigate("konselor") } }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodTrackerScreen(moods: List<MoodEntry>, onAddMood: (MoodEntry) -> Unit, onBack: () -> Unit) {
    var selectedMood by remember { mutableStateOf("😊") }
    var note by remember { mutableStateOf("") }
    val moodOptions = listOf("😊", "😐", "😔", "😠", "😴")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mood Tracker", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali", tint = MaterialTheme.colorScheme.onPrimary) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Bagaimana perasaanmu hari ini?", fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        moodOptions.forEach { emoji ->
                            Text(
                                text = emoji,
                                fontSize = 32.sp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selectedMood == emoji) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .clickable { selectedMood = emoji }
                                    .padding(8.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Apa yang kamu rasakan? (Opsional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onAddMood(MoodEntry(mood = selectedMood, note = note, date = "Hari ini"))
                            note = ""
                        },
                        modifier = Modifier.padding(top = 16.dp).fillMaxWidth()
                    ) {
                        Text("Simpan Mood")
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Riwayat Mood Kamu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                items(moods) { entry ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(entry.mood, fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(entry.date, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                if (entry.note.isNotBlank()) Text(entry.note)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(user: SchoolUser, onLogout: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Person, null, modifier = Modifier.size(60.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(user.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("${user.role} • ${user.schoolClass}", color = MaterialTheme.colorScheme.secondary)
        
        Spacer(modifier = Modifier.height(40.dp))
        
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProfileItem(Icons.Default.Email, "Email", "${user.name.lowercase().replace(" ", "")}@school.id")
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                ProfileItem(Icons.Default.Info, "ID Anggota", user.id.take(8).uppercase())
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.Default.ExitToApp, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Keluar Aplikasi")
        }
    }
}

@Composable
fun ProfileItem(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
            Text(value, fontWeight = FontWeight.Medium)
        }
    }
}

// --- Rest of the screens from previous implementation (Report, Announcement, User Management) ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(reports: List<Report>, onAddReport: (Report) -> Unit, onBack: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan Masalah", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali", tint = MaterialTheme.colorScheme.onPrimary) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
                Icon(Icons.Default.Add, "Buat Laporan")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            if (reports.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada laporan.", color = MaterialTheme.colorScheme.secondary)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(reports) { r ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(r.category, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(4.dp)) {
                                        Text(r.status, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 12.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(r.description)
                                if (r.isAnonymous) {
                                    Text("Dikirim sebagai: Anonim", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            var category by remember { mutableStateOf("") }
            var description by remember { mutableStateOf("") }
            var anonymous by remember { mutableStateOf(false) }
            
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Buat Laporan Baru") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Kategori (Misal: Bullying)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Deskripsi Kejadian") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = anonymous, onCheckedChange = { anonymous = it })
                            Text("Laporkan secara Anonim")
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { 
                        if (category.isNotBlank() && description.isNotBlank()) {
                            onAddReport(Report(category = category, description = description, isAnonymous = anonymous))
                            showDialog = false 
                        }
                    }) { Text("Kirim Laporan") }
                },
                dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementScreen(announcements: List<Announcement>, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengumuman", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali", tint = MaterialTheme.colorScheme.onPrimary) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(announcements) { info ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(info.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                            Text(info.date, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(info.content)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(messages: List<ChatMessage>, onSendMessage: (String) -> Unit, onBack: () -> Unit) {
    var textState by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Konsultasi Chat", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali", tint = MaterialTheme.colorScheme.onPrimary) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages) { msg ->
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start) {
                        Surface(
                            color = if (msg.isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(msg.message, modifier = Modifier.padding(12.dp), color = if (msg.isMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = textState, onValueChange = { textState = it }, modifier = Modifier.weight(1f), placeholder = { Text("Ketik pesan...") })
                IconButton(onClick = { if (textState.isNotBlank()) { onSendMessage(textState); textState = "" } }) {
                    Icon(Icons.Default.Send, "Kirim", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(appointments: List<Appointment>, onAddAppointment: (Appointment) -> Unit, onDeleteAppointment: (String) -> Unit, onBack: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jadwal Temu", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali", tint = MaterialTheme.colorScheme.onPrimary) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
                Icon(Icons.Default.Add, "Tambah Jadwal")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(appointments) { appt ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(appt.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("${appt.date} • ${appt.time}", color = MaterialTheme.colorScheme.secondary)
                        }
                        IconButton(onClick = { onDeleteAppointment(appt.id) }) {
                            Icon(Icons.Default.Delete, "Hapus", tint = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }
        }
        if (showDialog) {
            var title by remember { mutableStateOf("") }
            var date by remember { mutableStateOf("") }
            var time by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Tambah Jadwal Baru") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Keperluan") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Tanggal (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Jam") }, modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    Button(onClick = { 
                        if (title.isNotBlank() && date.isNotBlank() && time.isNotBlank()) {
                            onAddAppointment(Appointment(title = title, date = date, time = time))
                            showDialog = false 
                        }
                    }) { Text("Simpan") }
                },
                dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationScreen(articles: List<Article>, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Materi Edukasi", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali", tint = MaterialTheme.colorScheme.onPrimary) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(articles) { article ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(article.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(article.description, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselorScreen(counselors: List<Counselor>, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil Konselor", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Kembali", tint = MaterialTheme.colorScheme.onPrimary) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(counselors) { c ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(c.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(c.specialty, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementScreen(
    users: List<SchoolUser>,
    onAddUser: (SchoolUser) -> Unit,
    onDeleteUser: (String) -> Unit,
    onUpdateUser: (SchoolUser) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<SchoolUser?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manajemen User Sekolah", color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah User")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(users) { user ->
                UserItem(
                    user = user,
                    onEdit = { editingUser = user },
                    onDelete = { onDeleteUser(user.id) }
                )
            }
        }

        if (showAddDialog || editingUser != null) {
            UserDialog(
                user = editingUser,
                onDismiss = { 
                    showAddDialog = false
                    editingUser = null
                },
                onConfirm = { name, role, schoolClass ->
                    if (editingUser != null) {
                        onUpdateUser(editingUser!!.copy(name = name, role = role, schoolClass = schoolClass))
                    } else {
                        onAddUser(SchoolUser(name = name, role = role, schoolClass = schoolClass))
                    }
                    showAddDialog = false
                    editingUser = null
                }
            )
        }
    }
}

@Composable
fun UserItem(user: SchoolUser, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = user.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                Text(text = "${user.role} • ${user.schoolClass}", color = MaterialTheme.colorScheme.secondary)
            }
            Row {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary) }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.tertiary) }
            }
        }
    }
}

@Composable
fun UserDialog(
    user: SchoolUser? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(user?.name ?: "") }
    var role by remember { mutableStateOf(user?.role ?: "Siswa") }
    var schoolClass by remember { mutableStateOf(user?.schoolClass ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (user == null) "Tambah User" else "Edit User", color = MaterialTheme.colorScheme.primary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Lengkap") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Peran (Siswa/Guru)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = schoolClass, onValueChange = { schoolClass = it }, label = { Text("Kelas") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, role, schoolClass) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Text("Simpan", color = MaterialTheme.colorScheme.onPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = MaterialTheme.colorScheme.secondary) }
        }
    )
}

@Composable
fun MenuCard(title: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(140.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(imageVector = icon, contentDescription = title, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
        }
    }
}
