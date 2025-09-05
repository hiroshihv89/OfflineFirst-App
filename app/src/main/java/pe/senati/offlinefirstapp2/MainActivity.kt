package pe.senati.offlinefirstapp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.senati.offlinefirstapp2.data.AppDatabase
import pe.senati.offlinefirstapp2.data.repository.PriconsaRepository
import pe.senati.offlinefirstapp2.service.CameraService
import pe.senati.offlinefirstapp2.service.LocationService
import pe.senati.offlinefirstapp2.service.FirebaseService
import pe.senati.offlinefirstapp2.ui.screen.MainScreen
import pe.senati.offlinefirstapp2.ui.theme.OfflineFirstTheme
import pe.senati.offlinefirstapp2.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    
    private lateinit var database: AppDatabase
    private lateinit var repository: PriconsaRepository
    private lateinit var locationService: LocationService
    private lateinit var cameraService: CameraService
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // Permisos manejados automáticamente
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Cambiar al tema normal después del splash screen
        setTheme(R.style.Theme_OfflineFirst)
        
        // Inicializar servicios
        database = AppDatabase.getDatabase(this)
        val firebaseService = FirebaseService(this)
        repository = PriconsaRepository(
            database.localidadDao(),
            database.loteDao(),
            database.fotoDao(),
            firebaseService
        )
        locationService = LocationService(this)
        cameraService = CameraService(this)
        
        // Solicitar permisos necesarios
        requestPermissions()
        
        setContent {
            OfflineFirstTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: MainViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return MainViewModel(
                                    repository,
                                    locationService,
                                    cameraService
                                ) as T
                            }
                        }
                    )
                    
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
    
    private fun requestPermissions() {
        val permissions = arrayOf(
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.READ_EXTERNAL_STORAGE,
            android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
        
        requestPermissionLauncher.launch(permissions)
    }
}
