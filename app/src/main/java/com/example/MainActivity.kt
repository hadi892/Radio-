package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.DiagnosticLog
import com.example.viewmodel.FmViewModel
import com.example.viewmodel.LogLevel
import kotlinx.coroutines.launch
import java.util.Locale

// Custom Cyber Punk Theme Colors
val CyberDarkBackground = Color(0xFF0C0E14)
val CyberSlateSurface = Color(0xFF161B26)
val CyberAccentGreen = Color(0xFF39FF14) // Hyper-neon green
val CyberAccentCyan = Color(0xFF00E5FF)  // Hologram blue
val CyberOrange = Color(0xFFFF6D00)
val CyberMutedText = Color(0xFF7E8B9E)
val CyberRed = Color(0xFFFF1744)

class MainActivity : ComponentActivity() {
    private val viewModel: FmViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    FmRadioConsoleApp(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun FmRadioConsoleApp(
    viewModel: FmViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("FM Synthesizer", "Hardware Diagnostics")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberDarkBackground)
    ) {
        // App Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF10131F), CyberDarkBackground)))
                .padding(vertical = 12.dp, horizontal = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Radio,
                        contentDescription = "Radio Icon",
                        tint = CyberAccentGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "REVAMPED FM RADIO",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 1.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Samsung Tab A9+ Qualcomm Diagnostics Console",
                            fontSize = 11.sp,
                            color = CyberAccentCyan,
                            letterSpacing = 0.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                
                // JNI Connection Indicator Badge
                val jniLoaded by viewModel.jniLoaded.collectAsState()
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (jniLoaded) Color(0x1F39FF14) else Color(0x1FFF1744))
                        .border(
                            width = 1.dp,
                            color = if (jniLoaded) CyberAccentGreen else CyberRed,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (jniLoaded) "JNI: ACTIVE" else "JNI: FAILED",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (jniLoaded) CyberAccentGreen else CyberRed,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Tab Navigation
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CyberSlateSurface,
            contentColor = Color.White,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = CyberAccentGreen
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.height(48.dp),
                    text = {
                        Text(
                            text = title,
                            fontSize = 13.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        )
                    }
                )
            }
        }

        // Screen Content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp)
        ) {
            if (selectedTab == 0) {
                RadioTunerScreen(viewModel = viewModel)
            } else {
                DiagnosticsScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun RadioTunerScreen(viewModel: FmViewModel) {
    val frequency by viewModel.currentFrequency.collectAsState()
    val isPoweredOn by viewModel.isPoweredOn.collectAsState()
    val isMuted by viewModel.isMuted.collectAsState()
    val antennaType by viewModel.antennaType.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val presets by viewModel.presets.collectAsState()

    var presetNameInput by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Dial Gauge Controller
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CyberSlateSurface),
                border = borderBrushOfState(isPoweredOn)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "CARRIER FREQUENCY",
                        fontSize = 11.sp,
                        color = CyberMutedText,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Analog Dial Graphic Canvas
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(180.dp)
                    ) {
                        TuningDialGauge(frequency = frequency, isPoweredOn = isPoweredOn)
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format(Locale.getDefault(), "%.1f", frequency),
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isPoweredOn) CyberAccentGreen else Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "MHz",
                                fontSize = 12.sp,
                                color = if (isPoweredOn) CyberAccentCyan else CyberMutedText,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Coarse/Fine tuning controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.stepFrequency(false) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("step_down_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Step frequency down",
                                tint = Color.White
                            )
                        }
                        
                        // Tune slider
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "MANUAL SYNTHESIZER",
                                fontSize = 10.sp,
                                color = CyberMutedText,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        IconButton(
                            onClick = { viewModel.stepFrequency(true) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("step_up_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Step frequency up",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 2. Hardware Operation Controllers Panel
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CyberSlateSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "TUNER HARDWARE INTERACTION",
                        fontSize = 11.sp,
                        color = CyberMutedText,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )

                    // Core controls Row 1 (Power & Mute)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.togglePower() },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("toggle_power_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPoweredOn) CyberRed else CyberAccentGreen,
                                contentColor = if (isPoweredOn) Color.White else Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PowerSettingsNew,
                                    contentDescription = "Power",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPoweredOn) "POWER OFF" else "POWER ON",
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.toggleMute() },
                            enabled = isPoweredOn,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("toggle_mute_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isMuted) CyberOrange else CyberSlateSurface,
                                contentColor = if (isMuted) Color.White else CyberAccentGreen,
                                disabledContainerColor = Color(0x33161B26),
                                disabledContentColor = Color(0x3339FF14)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            border = if (isPoweredOn && !isMuted) BorderStrokeStyleGreen else null
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
                                    contentDescription = "Mute",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isMuted) "UNMUTE" else "MUTE",
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    // Seek controls row (Seek Up / Down)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.seekFrequency(false) },
                            enabled = isPoweredOn && !isSearching,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("seek_down_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1F2433),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("SEEK DOWN <<", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.seekFrequency(true) },
                            enabled = isPoweredOn && !isSearching,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("seek_up_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1F2433),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("SEEK UP >>", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Special features row (Auto Scan, Antenna Switch)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.autoScanStations() },
                            enabled = isPoweredOn && !isSearching,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("auto_scan_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF101420),
                                contentColor = CyberAccentCyan
                            ),
                            shape = RoundedCornerShape(8.dp),
                            border = borderStrokeStyleCyan()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Refresh, contentDescription = "Scan", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AUTO SCAN", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = { viewModel.toggleAntenna() },
                            enabled = isPoweredOn,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("toggle_antenna_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF101420),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            border = borderStrokeStyleMuted()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CellTower, contentDescription = "Antenna", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (antennaType == 0) "ANTENNA: LONG" else "ANTENNA: SHORT",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Searching progress state indicator
                    if (isSearching) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = CyberAccentGreen,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Qualcomm hardware synthesizer active... Please wait.",
                                fontSize = 11.sp,
                                color = CyberAccentGreen,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // 3. Preset Channel Registry panel
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CyberSlateSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "PRESET CHANNELS REGISTRY",
                        fontSize = 11.sp,
                        color = CyberMutedText,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )

                    // Preset input text field
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = presetNameInput,
                            onValueChange = { presetNameInput = it },
                            label = { Text("Label", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("preset_name_input"),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                viewModel.savePreset(presetNameInput)
                                presetNameInput = ""
                                keyboardController?.hide()
                            }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberAccentGreen,
                                unfocusedBorderColor = Color(0xFF2C3545),
                                focusedLabelColor = CyberAccentGreen,
                                unfocusedLabelColor = CyberMutedText
                            )
                        )

                        IconButton(
                            onClick = {
                                viewModel.savePreset(presetNameInput)
                                presetNameInput = ""
                                keyboardController?.hide()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberAccentGreen)
                                .testTag("save_preset_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Preset",
                                tint = Color.Black
                            )
                        }
                    }

                    // Display saved presets list
                    if (presets.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No saved channels. Use input above to store favorites.",
                                fontSize = 11.sp,
                                color = CyberMutedText,
                                fontFamily = FontFamily.Monospace,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(presets) { preset ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF1F2433))
                                        .clickable { viewModel.tuneTo(preset.frequency) }
                                        .border(
                                            width = 1.dp,
                                            color = if (frequency == preset.frequency) CyberAccentGreen else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = String.format(Locale.getDefault(), "%.1f MHz", preset.frequency),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (frequency == preset.frequency) CyberAccentGreen else Color.White,
                                                fontFamily = FontFamily.Monospace
                                            )
                                            Text(
                                                text = preset.name,
                                                fontSize = 10.sp,
                                                color = CyberMutedText,
                                                fontFamily = FontFamily.Monospace,
                                                maxLines = 1
                                            )
                                        }

                                        IconButton(
                                            onClick = { viewModel.deletePreset(preset.frequency) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Delete preset",
                                                tint = CyberRed,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiagnosticsScreen(viewModel: FmViewModel) {
    val jniLoaded by viewModel.jniLoaded.collectAsState()
    val devFmStatus by viewModel.devFmStatus.collectAsState()
    val detectedChipId by viewModel.detectedChipId.collectAsState()
    val logs by viewModel.logs.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current

    val filteredLogs = remember(logs, searchQuery) {
        if (searchQuery.trim().isEmpty()) {
            logs
        } else {
            logs.filter { it.message.contains(searchQuery, ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hardware Status Cards Grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "QUALCOMM HARDWARE META-TELEMETRY",
                fontSize = 11.sp,
                color = CyberMutedText,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )

            // Dynamic grid layout
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // JNI Library Status
                DiagnosticStatusCard(
                    title = "JNI LINKER STATUS",
                    status = if (jniLoaded) "LOAD SUCCESS" else "LOAD FAILURE",
                    isOk = jniLoaded,
                    icon = Icons.Default.DeveloperMode,
                    modifier = Modifier.weight(1f)
                )

                // /dev/fm Status
                val devOk = devFmStatus.startsWith("Available")
                DiagnosticStatusCard(
                    title = "DRIVER DEVICE NODE",
                    status = devFmStatus,
                    isOk = devOk,
                    icon = Icons.Default.Hearing,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Detected Chip ID
                val chipOk = detectedChipId != "Not Detected"
                DiagnosticStatusCard(
                    title = "FM TRANSCEIVER ID",
                    status = detectedChipId,
                    isOk = chipOk,
                    icon = Icons.Default.CellTower,
                    modifier = Modifier.weight(1f)
                )

                // SELinux State Check Card
                DiagnosticStatusCard(
                    title = "SELINUX POLICIES",
                    status = if (devFmStatus.contains("SELinux") || devFmStatus.contains("Denied")) "RESTRICTED" else "SAFE / PASS",
                    isOk = !devFmStatus.contains("SELinux"),
                    icon = Icons.Default.Warning,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2. Telemetry Logs Scrolling Terminal Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF07090F)),
            border = BorderStrokeStyleDark
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Terminal Title Bar with controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF10131F))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CyberAccentCyan)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE SYSTEM METADATA TERMINAL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Clear log console
                        IconButton(
                            onClick = { viewModel.clearLogs() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Clear logs", tint = CyberMutedText, modifier = Modifier.size(14.dp))
                        }

                        // Copy logs to clipboard
                        IconButton(
                            onClick = {
                                val fullText = logs.joinToString("\n") { "[${it.timestamp}] [${it.level.name}] ${it.message}" }
                                if (fullText.isNotEmpty()) {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("FM Radio Log Telemetry", fullText)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Telemetry copied to clipboard!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy logs", tint = CyberAccentGreen, modifier = Modifier.size(14.dp))
                        }

                        // Recheck system driver
                        IconButton(
                            onClick = { viewModel.probeHardwareNode() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refesh hardware probe", tint = CyberAccentCyan, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                // Terminal Search Query Filter
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0A0D15))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search icon", tint = CyberMutedText, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    BasicTextFieldWrapper(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Terminal Scrolling Body
                if (filteredLogs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Log Console Empty.\nInitialize power or use tuning controls to output events.",
                            fontSize = 11.sp,
                            color = CyberMutedText,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredLogs) { log ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "[${log.timestamp}]",
                                    fontSize = 11.sp,
                                    color = Color(0xFF6B7E95),
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.width(90.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                
                                val tagColor = when (log.level) {
                                    LogLevel.INFO -> CyberAccentCyan
                                    LogLevel.SUCCESS -> CyberAccentGreen
                                    LogLevel.WARN -> CyberOrange
                                    LogLevel.ERROR -> CyberRed
                                    LogLevel.DEBUG -> Color.Magenta
                                }
                                
                                Text(
                                    text = String.format(Locale.getDefault(), "%-7s", log.level.name),
                                    fontSize = 11.sp,
                                    color = tagColor,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.width(65.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                
                                Text(
                                    text = log.message,
                                    fontSize = 11.sp,
                                    color = if (log.level == LogLevel.ERROR) CyberRed else Color.LightGray,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiagnosticStatusCard(
    title: String,
    status: String,
    isOk: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF10131F)),
        border = BorderStrokeStyleDark
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isOk) CyberAccentGreen else CyberRed,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 9.sp,
                    color = CyberMutedText,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = status,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOk) Color.White else CyberOrange,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun TuningDialGauge(
    frequency: Float,
    isPoweredOn: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedFreq by animateFloatAsState(
        targetValue = frequency,
        animationSpec = tween(durationMillis = 300),
        label = "tuner_freg_dial"
    )

    Canvas(
        modifier = modifier.size(180.dp)
    ) {
        val width = size.width
        val height = size.height
        val center = Offset(width / 2, height / 2)
        val radius = width / 2 - 12.dp.toPx()

        // 1. Draw outer dials background gauge circle arc (140 to 400 degrees)
        drawArc(
            color = Color(0xFF1B2232),
            startAngle = 135f,
            sweepAngle = 270f,
            useCenter = false,
            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
        )

        // 2. Draw glowing active sweep if powered on
        if (isPoweredOn) {
            // Percent of sweep completed
            val sweepPercent = (animatedFreq - 87.5f) / (108.0f - 87.5f)
            val activeSweep = 270f * sweepPercent
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(CyberAccentCyan, CyberAccentGreen),
                    center = center
                ),
                startAngle = 135f,
                sweepAngle = activeSweep,
                useCenter = false,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // 3. Draw tick marks
        val tickCount = 41 // Every 0.5 MHz (87.5 to 108.0)
        for (i in 0 until tickCount) {
            val angleDeg = 135f + (270f * i / (tickCount - 1))
            val angleRad = Math.toRadians(angleDeg.toDouble())
            
            val isMajor = i % 5 == 0
            val tickLength = if (isMajor) 10.dp.toPx() else 5.dp.toPx()
            val tickWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx()
            val tickColor = if (isMajor) Color.White else CyberMutedText

            val startOffset = Offset(
                x = center.x + (radius - tickLength) * Math.cos(angleRad).toFloat(),
                y = center.y + (radius - tickLength) * Math.sin(angleRad).toFloat()
            )
            val endOffset = Offset(
                x = center.x + radius * Math.cos(angleRad).toFloat(),
                y = center.y + radius * Math.sin(angleRad).toFloat()
            )

            drawLine(
                color = tickColor,
                start = startOffset,
                end = endOffset,
                strokeWidth = tickWidth
            )
        }

        // 4. Draw Dial Needle Indicator pointing to current frequency
        val needlePercent = (animatedFreq - 87.5f) / (108.0f - 87.5f)
        val needleAngleDeg = 135f + (270f * needlePercent)
        val needleAngleRad = Math.toRadians(needleAngleDeg.toDouble())
        
        val needleStart = Offset(
            x = center.x + (radius - 24.dp.toPx()) * Math.cos(needleAngleRad).toFloat(),
            y = center.y + (radius - 24.dp.toPx()) * Math.sin(needleAngleRad).toFloat()
        )
        val needleEnd = Offset(
            x = center.x + (radius - 4.dp.toPx()) * Math.cos(needleAngleRad).toFloat(),
            y = center.y + (radius - 4.dp.toPx()) * Math.sin(needleAngleRad).toFloat()
        )

        drawLine(
            color = if (isPoweredOn) CyberAccentGreen else CyberMutedText,
            start = needleStart,
            end = needleEnd,
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun BasicTextFieldWrapper(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = androidx.compose.ui.text.TextStyle(
            color = Color.White,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace
        ),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { innerTextField ->
            Box(modifier = Modifier.fillMaxWidth()) {
                if (value.isEmpty()) {
                    Text(
                        text = "filter logs...",
                        fontSize = 11.sp,
                        color = Color(0x66FFFFFF),
                        fontFamily = FontFamily.Monospace
                    )
                }
                innerTextField()
            }
        }
    )
}

// Helpers
val BorderStrokeStyleGreen = androidx.compose.foundation.BorderStroke(1.dp, CyberAccentGreen)
val BorderStrokeStyleDark = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF202636))

fun borderBrushOfState(isOn: Boolean) = if (isOn) {
    androidx.compose.foundation.BorderStroke(
        width = 1.dp,
        brush = Brush.linearGradient(listOf(CyberAccentCyan, CyberAccentGreen))
    )
} else {
    BorderStrokeStyleDark
}

fun borderStrokeStyleCyan() = androidx.compose.foundation.BorderStroke(1.dp, CyberAccentCyan)
fun borderStrokeStyleMuted() = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2A3245))
