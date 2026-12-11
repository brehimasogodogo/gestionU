package com.example.gestionu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.gestionu.ui.theme.GestionUTheme

data class Student(
    val id: Int,
    val matricule: String,
    val nom: String,
    val prenom: String,
    val email: String,
    val filiere: String,
    val niveau: String,
    val telephone: String
)

private val initialStudents = listOf(
    Student(1, "GU2024001", "Traoré", "Aminata", "aminata.traore@email.com", "Informatique", "Licence 2", "70000001"),
    Student(2, "GU2024002", "Diallo", "Moussa", "moussa.diallo@email.com", "Gestion", "Licence 1", "70000002"),
    Student(3, "GU2024003", "Coulibaly", "Fatoumata", "fatoumata.c@email.com", "Réseaux", "Licence 3", "70000003")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GestionUTheme { GestionUApp() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionUApp() {
    val navController = rememberNavController()
    val students = remember { mutableStateListOf<Student>().apply { addAll(initialStudents) } }
    var selectedStudent by remember { mutableStateOf<Student?>(null) }

    val navItems = listOf(
        Triple("Accueil", "home", Icons.Filled.Home),
        Triple("Connexion", "login", Icons.Filled.Login),
        Triple("Inscriptions", "register", Icons.Filled.PersonAdd),
        Triple("Recherche", "search", Icons.Filled.Search)
    )
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("gestionU", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    Icon(Icons.Filled.School, contentDescription = null,
                        modifier = Modifier.padding(start = 16.dp).size(27.dp))
                },
                actions = {
                    Text("Gestion des étudiants", style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(end = 16.dp))
                }
            )
        },
        bottomBar = {
            NavigationBar {
                navItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.second,
                        onClick = {
                            navController.navigate(item.second) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.third, contentDescription = item.first) },
                        label = { Text(item.first) }
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("register") }) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter un étudiant")
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") {
                HomeScreen(students.size, onSeeStudents = { navController.navigate("students") })
            }
            composable("login") { LoginScreen() }
            composable("register") {
                StudentFormScreen(
                    title = "Inscrire un étudiant",
                    onSave = { student ->
                        students.add(student.copy(id = (students.maxOfOrNull { it.id } ?: 0) + 1))
                        navController.navigate("students")
                    }
                )
            }
            composable("search") {
                SearchScreen(students) { student ->
                    selectedStudent = student
                    navController.navigate("detail/${student.id}")
                }
            }
            composable("students") {
                StudentListScreen(students) { student -> navController.navigate("detail/${student.id}") }
            }
            composable(
                "detail/{studentId}",
                arguments = listOf(navArgument("studentId") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("studentId")
                val student = students.firstOrNull { it.id == id }
                if (student != null) {
                    StudentDetailScreen(
                        student = student,
                        onEdit = { navController.navigate("edit/${student.id}") },
                        onDelete = {
                            students.remove(student)
                            navController.navigate("students") {
                                popUpTo("detail/${student.id}") { inclusive = true }
                            }
                        }
                    )
                } else EmptyState("Étudiant introuvable")
            }
            composable(
                "edit/{studentId}",
                arguments = listOf(navArgument("studentId") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("studentId")
                val student = students.firstOrNull { it.id == id }
                if (student != null) {
                    StudentFormScreen("Modifier l'étudiant", student) { updated ->
                        val index = students.indexOfFirst { it.id == student.id }
                        if (index >= 0) students[index] = updated.copy(id = student.id)
                        navController.navigate("detail/${student.id}") {
                            popUpTo("edit/${student.id}") { inclusive = true }
                        }
                    }
                } else EmptyState("Étudiant introuvable")
            }
        }
    }
}

@Composable
fun HomeScreen(count: Int, onSeeStudents: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Bienvenue sur gestionU", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Une solution simple pour gérer les informations des étudiants.")
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Étudiants enregistrés", style = MaterialTheme.typography.titleMedium)
                Text("$count", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Button(onClick = onSeeStudents) { Text("Voir les étudiants") }
            }
        }
        Text("Fonctionnalités", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        FeatureRow(Icons.Filled.PersonAdd, "Inscription", "Ajouter un nouvel étudiant")
        FeatureRow(Icons.Filled.Search, "Recherche", "Retrouver rapidement un étudiant")
        FeatureRow(Icons.Filled.Edit, "Mise à jour", "Modifier les informations")
    }
}

@Composable
fun FeatureRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun LoginScreen() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Connexion", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        OutlinedTextField(email, { email = it }, label = { Text("Adresse e-mail") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true)
        OutlinedTextField(password, { password = it }, label = { Text("Mot de passe") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), singleLine = true)
        Button(onClick = {
            message = if (email == "admin@gestionu.com" && password == "123456") "Connexion réussie (mode démonstration)." else "Identifiants incorrects. Consulte le README."
        }, modifier = Modifier.fillMaxWidth()) { Text("Se connecter") }
        if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.primary)
        Text("Compte démo : admin@gestionu.com / 123456", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun StudentFormScreen(
    title: String,
    existing: Student? = null,
    onSave: (Student) -> Unit
) {
    var matricule by remember { mutableStateOf(existing?.matricule ?: "") }
    var nom by remember { mutableStateOf(existing?.nom ?: "") }
    var prenom by remember { mutableStateOf(existing?.prenom ?: "") }
    var email by remember { mutableStateOf(existing?.email ?: "") }
    var filiere by remember { mutableStateOf(existing?.filiere ?: "") }
    var niveau by remember { mutableStateOf(existing?.niveau ?: "") }
    var telephone by remember { mutableStateOf(existing?.telephone ?: "") }
    var error by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            item { FormField(matricule, { matricule = it }, "Matricule") }
            item { FormField(nom, { nom = it }, "Nom") }
            item { FormField(prenom, { prenom = it }, "Prénom") }
            item { FormField(email, { email = it }, "E-mail", KeyboardType.Email) }
            item { FormField(filiere, { filiere = it }, "Filière") }
            item { FormField(niveau, { niveau = it }, "Niveau (ex. Licence 2)") }
            item { FormField(telephone, { telephone = it }, "Téléphone", KeyboardType.Phone) }
            item {
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
                Button(
                    onClick = {
                        if (listOf(matricule, nom, prenom, email, filiere, niveau).any { it.isBlank() }) {
                            error = "Remplis tous les champs obligatoires."
                        } else {
                            onSave(Student(existing?.id ?: 0, matricule, nom, prenom, email, filiere, niveau, telephone))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (existing == null) "Enregistrer l'inscription" else "Enregistrer les modifications") }
            }
        }
    }
}

@Composable
fun FormField(value: String, onValueChange: (String) -> Unit, label: String, keyboard: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label) },
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard)
    )
}

@Composable
fun SearchScreen(students: List<Student>, onSelect: (Student) -> Unit) {
    var query by remember { mutableStateOf("") }
    val results = students.filter {
        listOf(it.nom, it.prenom, it.matricule).any { value -> value.contains(query, ignoreCase = true) }
    }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("Recherche", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(query, { query = it }, label = { Text("Nom, prénom ou matricule") }, modifier = Modifier.fillMaxWidth(), leadingIcon = { Icon(Icons.Filled.Search, null) }, singleLine = true)
        Spacer(Modifier.height(12.dp))
        Text("${results.size} résultat(s)", style = MaterialTheme.typography.labelLarge)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results) { StudentCard(it, onSelect) }
        }
    }
}

@Composable
fun StudentListScreen(students: List<Student>, onSelect: (Student) -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("Liste des étudiants", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        if (students.isEmpty()) EmptyState("Aucun étudiant enregistré")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(students) { StudentCard(it, onSelect) }
        }
    }
}

@Composable
fun StudentCard(student: Student, onSelect: (Student) -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onSelect(student) }) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.AccountCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(42.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${student.prenom} ${student.nom}", fontWeight = FontWeight.SemiBold)
                Text("${student.matricule} • ${student.filiere}", style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = "Voir le détail")
        }
    }
}

@Composable
fun StudentDetailScreen(student: Student, onEdit: () -> Unit, onDelete: () -> Unit) {
    var showDelete by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Détails de l'étudiant", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text("${student.prenom} ${student.nom}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                HorizontalDivider()
                DetailLine("Matricule", student.matricule)
                DetailLine("Nom", student.nom)
                DetailLine("Prénom", student.prenom)
                DetailLine("E-mail", student.email)
                DetailLine("Filière", student.filiere)
                DetailLine("Niveau", student.niveau)
                DetailLine("Téléphone", student.telephone.ifBlank { "Non renseigné" })
            }
        }
        Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Edit, null); Spacer(Modifier.width(8.dp)); Text("Modifier les informations")
        }
        OutlinedButton(onClick = { showDelete = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Delete, null); Spacer(Modifier.width(8.dp)); Text("Supprimer")
        }
    }
    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Supprimer cet étudiant ?") },
            text = { Text("Cette action ne peut pas être annulée.") },
            confirmButton = { TextButton(onClick = { showDelete = false; onDelete() }) { Text("Supprimer") } },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Annuler") } }
        )
    }
}

@Composable
fun DetailLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun EmptyState(message: String) {
    Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
