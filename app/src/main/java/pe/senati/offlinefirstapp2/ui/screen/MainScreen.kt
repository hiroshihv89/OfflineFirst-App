package pe.senati.offlinefirstapp2.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pe.senati.offlinefirstapp2.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    
    val tabs = listOf("📋 DATOS", "📸 CÁMARA")
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OfflineFirst - Captura Rápida") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tabs
            TabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }
            
            // Content
            when (selectedTabIndex) {
                0 -> DatosCompactScreen(viewModel)
                1 -> CamaraRapidaScreen(viewModel)
            }
        }
    }
}
