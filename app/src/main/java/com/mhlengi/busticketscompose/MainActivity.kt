package com.mhlengi.busticketscompose


import dagger.hilt.android.AndroidEntryPoint
import android.os.Bundle
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.material3.Button
import androidx.compose.ui.platform.LocalContext
import io.flutter.embedding.android.FlutterActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Red = Color(0xFFD9112F)
val Cream = Color(0xFFF6EFEA)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ->
            AppTheme {
                val vm: LoginViewModel = hiltViewModel()
                val state by vm.state.collectAsStateWithLifecycle()
                if (state.signedIn) Shell(onSignOut = vm::signOut) else LoginScreen(vm)
            }
        }
    }
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Red, onPrimary = Color.White),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Shell(onSignOut:() -> Unit) {
    val titles = listOf("Booking", "Tickets", "Profile")
    val icons = listOf(Icons.Default.Search, Icons.Default.DateRange, Icons.Default.Person)
    var selected by remember { mutableIntStateOf(1) } // open on Tickets

    Scaffold(
        containerColor = Red,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(titles[selected], fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {}) { Icon(Icons.Default.Menu, "Menu") }
                },
                actions = {
                    IconButton(onClick = onSignOut) { Icon(Icons.Default.Settings, "Settings") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Red,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Cream) {
                titles.forEachIndexed { i, title ->
                    NavigationBarItem(
                        selected = selected == i,
                        onClick = { selected = i },
                        icon = { Icon(icons[i], title) },
                        label = { Text(title) }
                    )
                }
            }
        }
    ) { padding ->
        when (selected) {
            1 -> TicketsScreen(modifier = Modifier.padding(padding))
            2 -> {
                val context = LocalContext.current
                val profile: ProfileViewModel = hiltViewModel()
                val p by profile.state.collectAsStateWithLifecycle()

                Column(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = when {
                            p.loading -> "Loading…"
                            else -> p.error ?: "Hello, ${p.name}"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    Button(
                        onClick = {
                            context.startActivity(
                                FlutterActivity.createDefaultIntent(
                                    context
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Red
                        ),
                        modifier = Modifier.padding(top = 16.dp)
                    ) { Text("Open Flutter Cards") }
                }
            }
        }
    }
}
