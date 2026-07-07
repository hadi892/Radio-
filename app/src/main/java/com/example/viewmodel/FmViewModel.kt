package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.android.fmradio.FmNative
import com.example.data.FmDatabase
import com.example.data.FmPreset
import com.example.data.FmPresetRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DiagnosticLog(
    val timestamp: String,
    val level: LogLevel,
    val message: String
)

enum class LogLevel {
    INFO, SUCCESS, WARN, ERROR, DEBUG
}

class FmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FmPresetRepository

    // Native FM Radio States
    private val _currentFrequency = MutableStateFlow(87.5f)
    val currentFrequency: StateFlow<Float> = _currentFrequency.asStateFlow()

    private val _isPoweredOn = MutableStateFlow(false)
    val isPoweredOn: StateFlow<Boolean> = _isPoweredOn.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _antennaType = MutableStateFlow(0) // 0: Long, 1: Short
    val antennaType: StateFlow<Int> = _antennaType.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Hardware Telemetry & Diagnostics
    private val _logs = MutableStateFlow<List<DiagnosticLog>>(emptyList())
    val logs: StateFlow<List<DiagnosticLog>> = _logs.asStateFlow()

    private val _jniLoaded = MutableStateFlow(FmNative.isLibraryLoaded)
    val jniLoaded: StateFlow<Boolean> = _jniLoaded.asStateFlow()

    private val _devFmStatus = MutableStateFlow("Unchecked")
    val devFmStatus: StateFlow<String> = _devFmStatus.asStateFlow()

    private val _detectedChipId = MutableStateFlow("Not Detected")
    val detectedChipId: StateFlow<String> = _detectedChipId.asStateFlow()

    init {
        val database = FmDatabase.getDatabase(application)
        repository = FmPresetRepository(database.fmPresetDao())

        addLog(LogLevel.INFO, "Initialising Revamped FM Radio application.")
        addLog(LogLevel.INFO, "Target SDK: 36 (Android 16), JDK 21.")
        
        verifyJniStatus()
        probeHardwareNode()
    }

    val presets: StateFlow<List<FmPreset>> = repository.allPresets
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private fun addLog(level: LogLevel, message: String) {
        val time = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date())
        val newLog = DiagnosticLog(time, level, message)
        _logs.value = _logs.value + newLog
    }

    fun clearLogs() {
        _logs.value = emptyList()
        addLog(LogLevel.INFO, "Telemetry console logs cleared.")
    }

    private fun verifyJniStatus() {
        if (FmNative.isLibraryLoaded) {
            addLog(LogLevel.SUCCESS, "Qualcomm JNI Library (libfmjni.so) LOADED successfully.")
        } else {
            val error = FmNative.loadError
            val errMsg = error?.localizedMessage ?: error?.message ?: "Unknown dynamic linker issue"
            addLog(LogLevel.ERROR, "CRITICAL: Qualcomm JNI library load FAILED!")
            addLog(LogLevel.ERROR, "Exception trace: $errMsg")
            if (error != null) {
                error.stackTrace.take(3).forEach {
                    addLog(LogLevel.ERROR, "  at ${it.className}.${it.methodName}(${it.fileName}:${it.lineNumber})")
                }
            }
        }
    }

    fun probeHardwareNode() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                addLog(LogLevel.INFO, "Probing system hardware interface node...")
                val fmDevFile = File("/dev/fm")
                val exists = fmDevFile.exists()
                if (exists) {
                    val readable = fmDevFile.canRead()
                    val writable = fmDevFile.canWrite()
                    val details = "Exists: YES, Read: ${if (readable) "YES" else "NO"}, Write: ${if (writable) "YES" else "NO"}"
                    _devFmStatus.value = "Available ($details)"
                    addLog(LogLevel.SUCCESS, "Qualcomm FM device node found: /dev/fm")
                    addLog(LogLevel.INFO, "File permissions: readable=$readable, writable=$writable")
                } else {
                    _devFmStatus.value = "Node /dev/fm Not Found"
                    addLog(LogLevel.WARN, "Warning: Hardware node '/dev/fm' not found on this system.")
                    addLog(LogLevel.INFO, "Checking alternative radio device paths...")
                    
                    // Check other potential radio driver nodes
                    val alternatives = listOf("/dev/radio0", "/dev/fmradio", "/dev/tuner")
                    var foundAlternative = false
                    for (alt in alternatives) {
                        if (File(alt).exists()) {
                            addLog(LogLevel.SUCCESS, "Found alternative radio node: $alt")
                            foundAlternative = true
                        }
                    }
                    if (!foundAlternative) {
                        addLog(LogLevel.WARN, "No Qualcomm FM hardware interface files found in /dev/.")
                    }
                }
            } catch (e: SecurityException) {
                _devFmStatus.value = "Permission Denied (SELinux)"
                addLog(LogLevel.ERROR, "SELinux or Permission exception checking /dev/fm: ${e.message}")
            } catch (e: Exception) {
                _devFmStatus.value = "Error: ${e.message}"
                addLog(LogLevel.ERROR, "Error probing hardware interface: ${e.message}")
            }
        }
    }

    // --- Native Qualcomm FM operations ---

    fun togglePower() {
        if (_isPoweredOn.value) {
            powerOff()
        } else {
            powerOn()
        }
    }

    private fun powerOn() {
        if (!FmNative.isLibraryLoaded) {
            addLog(LogLevel.ERROR, "Cannot power on: libfmjni.so is not loaded!")
            return
        }
        _isSearching.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                addLog(LogLevel.INFO, "FmNative.openDev() - Opening FM hardware device...")
                val openSuccess = FmNative.openDev()
                addLog(LogLevel.INFO, "FmNative.openDev() returned: $openSuccess")

                if (openSuccess) {
                    addLog(LogLevel.SUCCESS, "FmNative.openDev() SUCCESS. Initialising power-up...")
                    addLog(LogLevel.INFO, "FmNative.powerUp(${_currentFrequency.value}) - Powering on Qualcomm tuner...")
                    val pwrSuccess = FmNative.powerUp(_currentFrequency.value)
                    addLog(LogLevel.INFO, "FmNative.powerUp() returned: $pwrSuccess")

                    if (pwrSuccess) {
                        _isPoweredOn.value = true
                        addLog(LogLevel.SUCCESS, "Tuner powered up successfully at ${_currentFrequency.value} MHz.")
                        
                        // Probe for chip id
                        addLog(LogLevel.INFO, "FmNative.isRdsSupport() - Querying RDS capability...")
                        val rdsSupport = FmNative.isRdsSupport()
                        addLog(LogLevel.INFO, "FmNative.isRdsSupport() returned: $rdsSupport")

                        addLog(LogLevel.INFO, "Probing chip version metadata...")
                        try {
                            val chipId = FmNative.isRdsSupport() // Proxy check or alternative
                            _detectedChipId.value = "Qualcomm (RDS=$rdsSupport)"
                        } catch (e: Throwable) {
                            addLog(LogLevel.WARN, "Failed to read specific chip version: ${e.message}")
                        }
                    } else {
                        addLog(LogLevel.ERROR, "FmNative.powerUp() FAILED! Driver refused to power up.")
                        FmNative.closeDev()
                    }
                } else {
                    addLog(LogLevel.ERROR, "FmNative.openDev() FAILED! Driver node inaccessible (Permission or SELinux constraint).")
                }
            } catch (e: UnsatisfiedLinkError) {
                addLog(LogLevel.ERROR, "JNI Linkage Error calling openDev: ${e.message}")
            } catch (e: Exception) {
                addLog(LogLevel.ERROR, "Error during power on operation: ${e.message}")
            } finally {
                _isSearching.value = false
            }
        }
    }

    private fun powerOff() {
        if (!FmNative.isLibraryLoaded) return
        _isSearching.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                addLog(LogLevel.INFO, "FmNative.powerDown(0) - Powering down tuner...")
                val pwrDownSuccess = FmNative.powerDown(0)
                addLog(LogLevel.INFO, "FmNative.powerDown() returned: $pwrDownSuccess")

                addLog(LogLevel.INFO, "FmNative.closeDev() - Releasing FM device lock...")
                val closeSuccess = FmNative.closeDev()
                addLog(LogLevel.INFO, "FmNative.closeDev() returned: $closeSuccess")

                _isPoweredOn.value = false
                addLog(LogLevel.SUCCESS, "Tuner powered off and device closed.")
            } catch (e: Exception) {
                addLog(LogLevel.ERROR, "Error during power down: ${e.message}")
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun tuneTo(frequency: Float) {
        val roundedFreq = Math.round(frequency * 10f) / 10f
        if (roundedFreq < 87.5f || roundedFreq > 108.0f) {
            addLog(LogLevel.WARN, "Frequency $roundedFreq MHz is outside standard FM band (87.5 - 108.0 MHz).")
            return
        }

        _currentFrequency.value = roundedFreq
        if (!_isPoweredOn.value) {
            addLog(LogLevel.INFO, "Tuned frequency set to $roundedFreq MHz (Tuner is currently standby).")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                addLog(LogLevel.INFO, "FmNative.tune($roundedFreq) - Tuning hardware synthesizer...")
                val tuneSuccess = FmNative.tune(roundedFreq)
                addLog(LogLevel.INFO, "FmNative.tune() returned: $tuneSuccess")
                if (tuneSuccess) {
                    addLog(LogLevel.SUCCESS, "Successfully tuned to $roundedFreq MHz.")
                } else {
                    addLog(LogLevel.WARN, "Tuning synthesizer returned failure code.")
                }
            } catch (e: Exception) {
                addLog(LogLevel.ERROR, "Error tuning: ${e.message}")
            }
        }
    }

    fun stepFrequency(isUp: Boolean) {
        val increment = if (isUp) 0.1f else -0.1f
        var nextFreq = _currentFrequency.value + increment
        if (nextFreq < 87.5f) nextFreq = 108.0f
        if (nextFreq > 108.0f) nextFreq = 87.5f
        tuneTo(nextFreq)
    }

    fun seekFrequency(isUp: Boolean) {
        if (!FmNative.isLibraryLoaded || !_isPoweredOn.value) {
            addLog(LogLevel.WARN, "Standby: Cannot seek. Tuner power is offline.")
            return
        }
        _isSearching.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                addLog(LogLevel.INFO, "FmNative.seek(${_currentFrequency.value}, isUp=$isUp) - Seeking next valid frequency...")
                val retFreq = FmNative.seek(_currentFrequency.value, isUp)
                addLog(LogLevel.INFO, "FmNative.seek() returned frequency: $retFreq MHz")
                
                if (retFreq >= 87.5f && retFreq <= 108.0f) {
                    _currentFrequency.value = retFreq
                    addLog(LogLevel.SUCCESS, "Seek found active carrier at $retFreq MHz.")
                } else {
                    addLog(LogLevel.WARN, "Seek finished but did not find an active carrier.")
                }
            } catch (e: Exception) {
                addLog(LogLevel.ERROR, "Error seeking: ${e.message}")
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun autoScanStations() {
        if (!FmNative.isLibraryLoaded || !_isPoweredOn.value) {
            addLog(LogLevel.WARN, "Standby: Cannot scan. Tuner power is offline.")
            return
        }
        _isSearching.value = true
        addLog(LogLevel.INFO, "Starting full band scan (87.5 MHz - 108.0 MHz)...")
        viewModelScope.launch(Dispatchers.IO) {
            try {
                addLog(LogLevel.INFO, "FmNative.autoScan() - Interrogating Qualcomm driver scanner...")
                val results = FmNative.autoScan()
                if (results != null && results.isNotEmpty()) {
                    addLog(LogLevel.SUCCESS, "Scan COMPLETE. Found ${results.size} carrier frequencies.")
                    for (chan in results) {
                        val freqMHz = chan / 10f // Convert to MHz if returned as integer steps
                        addLog(LogLevel.INFO, " -> Detected channel at $freqMHz MHz")
                    }
                } else {
                    addLog(LogLevel.WARN, "Scan complete: No channels detected. Verify antenna connection.")
                }
            } catch (e: Exception) {
                addLog(LogLevel.ERROR, "Error scanning band: ${e.message}")
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun toggleMute() {
        if (!FmNative.isLibraryLoaded) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val nextMute = !_isMuted.value
                addLog(LogLevel.INFO, "FmNative.setMute($nextMute) - Setting audio routing mute state...")
                val retCode = FmNative.setMute(nextMute)
                addLog(LogLevel.INFO, "FmNative.setMute() returned status code: $retCode")
                _isMuted.value = nextMute
                addLog(LogLevel.SUCCESS, "Audio routing state: ${if (nextMute) "MUTED" else "UNMUTED"}")
            } catch (e: Exception) {
                addLog(LogLevel.ERROR, "Error changing mute state: ${e.message}")
            }
        }
    }

    fun toggleAntenna() {
        if (!FmNative.isLibraryLoaded) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val nextAntenna = if (_antennaType.value == 0) 1 else 0
                addLog(LogLevel.INFO, "FmNative.switchAntenna($nextAntenna) - Switching antenna mode...")
                val retCode = FmNative.switchAntenna(nextAntenna)
                addLog(LogLevel.INFO, "FmNative.switchAntenna() returned status code: $retCode")
                if (retCode == 0) {
                    _antennaType.value = nextAntenna
                    addLog(LogLevel.SUCCESS, "Tuner antenna set to: ${if (nextAntenna == 0) "Long (Wired Headset)" else "Short (Internal Antenna)"}")
                } else {
                    addLog(LogLevel.WARN, "Antenna switch failed or not supported by this hardware driver.")
                }
            } catch (e: Exception) {
                addLog(LogLevel.ERROR, "Error setting antenna: ${e.message}")
            }
        }
    }

    // --- Preset Database Operations ---

    fun savePreset(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val preset = FmPreset(_currentFrequency.value, name.trim().ifEmpty { "Station ${_currentFrequency.value}" })
            repository.insert(preset)
            addLog(LogLevel.SUCCESS, "Saved preset: ${preset.name} (${preset.frequency} MHz)")
        }
    }

    fun deletePreset(frequency: Float) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.delete(frequency)
            addLog(LogLevel.INFO, "Removed preset channel at $frequency MHz")
        }
    }
}
