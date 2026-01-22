import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// 1. Modelo de datos (Ahora es común para todos)
data class Word(val term: String, val definition: String)

val vocabularyList = listOf(
    Word("Xenofobia", "Rechazo u odio hacia los extranjeros."),
    Word("Inefable", "Algo tan increíble que no puede ser explicado con palabras."),
    Word("Resiliencia", "Capacidad de adaptación frente a un agente perturbador."),
    Word("Elocuencia", "Facultad de hablar bien con fluidez, propiedad y manera efectiva."),
    Word("Perenne", "Que dura siempre o mucho tiempo."),
    Word("Efímero", "Aquello que dura por un periodo muy corto de tiempo.")
)

// 2. Definimos una navegación sencilla tipo "Estado"
enum class Screen {
    Login, Signup, Home
}

// 3. Esta es la función principal que llamarán Android y PC
@Composable
fun App() {
    var isDarkTheme by remember { mutableStateOf(false) }
    var currentScreen by remember { mutableStateOf(Screen.Login) }

    VocabAppTheme(darkTheme = isDarkTheme) {
        // Navegación simple: "Si la pantalla es X, muestra Y"
        when (currentScreen) {
            Screen.Login -> LoginScreen(
                onLoginSuccess = { currentScreen = Screen.Home },
                onNavigateToSignUp = { currentScreen = Screen.Signup }
            )
            Screen.Signup -> SignUpScreen(
                onBack = { currentScreen = Screen.Login }
            )
            Screen.Home -> HomeScreen(
                onLogout = { currentScreen = Screen.Login },
                onThemeChanged = { isDarkTheme = !isDarkTheme },
                isDarkTheme = isDarkTheme
            )
        }
    }
}

@Composable
fun VocabAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) darkColorScheme(
        primary = Color(0xFFADC6FF),
        secondary = Color(0xFFBBC6E4),
        background = Color(0xFF121212),
        surface = Color(0xFF1E1E1E),
        onBackground = Color(0xFFE2E2E6)
    ) else lightColorScheme(
        primary = Color(0xFF4C6596),
        secondary = Color(0xFF585E71),
        background = Color(0xFFF8F9FC),
        surface = Color(0xFFFFFFFF),
        onBackground = Color(0xFF191C20)
    )

    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content
    )
}

// --- PANTALLAS (Refactorizadas para no usar NavController) ---

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onNavigateToSignUp: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.MenuBook,
            contentDescription = "Logo",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(80.dp)
        )
        Spacer(Modifier.height(24.dp))
        Text("Bienvenido", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)

        Spacer(Modifier.height(32.dp))
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Usuario") }, modifier = Modifier.fillMaxWidth(), leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) })
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) })
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onLoginSuccess, // Acción abstracta
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Iniciar Sesión")
        }
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onNavigateToSignUp) {
            Text("¿No tienes cuenta? Regístrate aquí")
        }
    }
}

@Composable
fun SignUpScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Text("Crear Cuenta", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(32.dp))
        // (Campos simplificados para brevedad, son iguales que en tu código)
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Nombre Completo") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Registrarse")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onLogout: () -> Unit, onThemeChanged: () -> Unit, isDarkTheme: Boolean) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var currentWord by remember { mutableStateOf(vocabularyList.first()) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("VocabApp KMP", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Divider()
                NavigationDrawerItem(
                    label = { Text("Inicio") },
                    selected = true,
                    onClick = { scope.launch { drawerState.close() } },
                    icon = { Icon(Icons.Default.Home, null) }
                )
                NavigationDrawerItem(
                    label = { Text("Modo Noche") },
                    selected = false,
                    onClick = { onThemeChanged() },
                    icon = { Icon(if(isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode, null) },
                    badge = { Switch(checked = isDarkTheme, onCheckedChange = { onThemeChanged() }) }
                )
                Divider()
                NavigationDrawerItem(
                    label = { Text("Cerrar Sesión") },
                    selected = false,
                    onClick = onLogout, // Acción abstracta
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, null) }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Vocabulario Diario") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú")
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues).background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                WordCard(word = currentWord) {
                    currentWord = vocabularyList.random()
                }
            }
        }
    }
}

// WordCard se mantiene idéntico a tu código original, solo asegúrate de copiarlo aquí abajo en App.kt
@Composable
fun WordCard(word: Word, onNextWord: () -> Unit) {
    // ... (Copia aquí tu función WordCard original) ...
    // Por brevedad, asumo que copias el código de tu WordCard aquí.
    // Es 100% compatible.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // ... (Tu código de UI de la tarjeta)
        Text(text = word.term, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(16.dp))
        Text(text = word.definition, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(32.dp))
        Button(onClick = onNextWord) { Text("Siguiente palabra") }
    }
}