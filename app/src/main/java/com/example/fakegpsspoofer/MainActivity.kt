package com.example.fakegpsspoofer

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.LatLng

class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        setContent {
            FakeGPSTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FakeGPSScreen()
                }
            }
        }
    }
}

@Composable
fun FakeGPSTheme(content: @Composable () -> Unit) {
    val techColors = darkColorScheme(
        primary = Color(0xFF00E5FF), // Cyan
        secondary = Color(0xFF7B1FA2), // Purple
        tertiary = Color(0xFF1A237E), // Deep Blue
        background = Color(0xFF050505),
        surface = Color(0xFF101012),
        onPrimary = Color.Black,
        onSurface = Color.White,
        surfaceVariant = Color(0xFF1A1A1C)
    )

    MaterialTheme(
        colorScheme = techColors,
        typography = Typography(),
        content = content
    )
}

@Composable
fun TechLocationLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "L-SPOOFER Logo",
            modifier = Modifier.fillMaxSize()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FakeGPSScreen(viewModel: MainViewModel = viewModel()) {
    val isSpoofing by viewModel.isSpoofing.collectAsState()
    val isWalking by viewModel.isWalking.collectAsState()
    val selectedLocation by viewModel.selectedLocation.collectAsState()
    val mockAppError by viewModel.mockAppError.collectAsState()

    var latInput by remember { mutableStateOf("") }
    var lonInput by remember { mutableStateOf("") }

    // Helper function to handle smart pasting
    fun handleSmartPaste(input: String, isLatitude: Boolean) {
        if (input.contains(",")) {
            val parts = input.split(",").map { it.trim() }
            if (parts.size >= 2) {
                latInput = parts[0]
                lonInput = parts[1]
            }
        } else {
            if (isLatitude) latInput = input else lonInput = input
        }
    }

    if (mockAppError) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissError() },
            icon = { Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Configuração Necessária") },
            text = { Text("Para funcionar, você deve ir em 'Opções do Desenvolvedor' e selecionar este app em 'Local Fictício'.") },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissError() }) {
                    Text("ENTENDI")
                }
            }
        )
    }

    Scaffold(
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LargeActionButton(
                    isActive = isSpoofing,
                    onClick = {
                        val lat = latInput.toDoubleOrNull() ?: 0.0
                        val lon = lonInput.toDoubleOrNull() ?: 0.0
                        viewModel.updateLocation(LatLng(lat, lon))
                        viewModel.toggleSpoofing()
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                StatusIndicator(isActive = isSpoofing, isWalking = isWalking)
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                
                TechLocationLogo()
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "L-SPOOFER",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                
                Text(
                    text = "Tech Injection Active",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(40.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        CoordinateInput(
                            label = "LATITUDE",
                            value = latInput,
                            onValueChange = { handleSmartPaste(it, true) }
                        )
                        
                        CoordinateInput(
                            label = "LONGITUDE",
                            value = lonInput,
                            onValueChange = { handleSmartPaste(it, false) }
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.DirectionsWalk, 
                                    contentDescription = null, 
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    "MODO CAMINHADA", 
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Switch(
                                checked = isWalking,
                                onCheckedChange = { viewModel.toggleWalking() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoordinateInput(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
        ),
        singleLine = true
    )
}

@Composable
fun LargeActionButton(isActive: Boolean, onClick: () -> Unit) {
    val gradient = if (isActive) {
        Brush.linearGradient(colors = listOf(Color(0xFFD32F2F), Color(0xFFB71C1C)))
    } else {
        Brush.linearGradient(colors = listOf(Color(0xFF00E5FF), Color(0xFF1A237E)))
    }

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(gradient, shape = RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = if (isActive) Icons.Default.Settings else Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = if (isActive) "STOP INJECTION" else "INITIALIZE SPOOF",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            )
        }
    }
}

@Composable
fun StatusIndicator(isActive: Boolean, isWalking: Boolean) {
    val statusText = when {
        !isActive -> "SYSTEM READY"
        isWalking -> "PATH SIMULATION ACTIVE"
        else -> "STATIC POSITION LOCKED"
    }
    
    val statusColor = if (isActive) MaterialTheme.colorScheme.primary else Color.Gray

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(statusColor.copy(alpha = 0.15f))
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(statusColor)
        )
        Text(
            text = statusText,
            color = statusColor,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        )
    }
}
