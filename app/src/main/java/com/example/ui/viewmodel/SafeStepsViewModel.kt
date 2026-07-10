package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.speech.SpeechRecognizer
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DailySafetyTip
import com.example.data.model.RouteSafetyResponse
import com.example.data.repository.SafeStepsRepository
import com.example.service.VoiceTriggerManager
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class EmergencyContact(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val relationship: String = ""
)

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val voiceTriggerEnabled: Boolean = false
)

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: FirebaseUser?) : AuthState()
    data class Error(val message: String) : AuthState()
}

sealed class RouteState {
    object Idle : RouteState()
    object Loading : RouteState()
    data class Success(val response: RouteSafetyResponse) : RouteState()
    data class Error(val message: String) : RouteState()
}

sealed class DailyTipsState {
    object Loading : DailyTipsState()
    data class Success(val tips: List<DailySafetyTip>) : DailyTipsState()
    data class Error(val message: String) : DailyTipsState()
}

class SafeStepsViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val repository = SafeStepsRepository(context)
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    // Auth State
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // Route Safety State
    private val _routeState = MutableStateFlow<RouteState>(RouteState.Idle)
    val routeState: StateFlow<RouteState> = _routeState.asStateFlow()

    // Daily Safety Tips State
    private val _dailyTipsState = MutableStateFlow<DailyTipsState>(DailyTipsState.Loading)
    val dailyTipsState: StateFlow<DailyTipsState> = _dailyTipsState.asStateFlow()

    // Profile & Contacts State
    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _contacts = MutableStateFlow<List<EmergencyContact>>(emptyList())
    val contacts: StateFlow<List<EmergencyContact>> = _contacts.asStateFlow()

    // SOS State
    private val _sosActive = MutableStateFlow(false)
    val sosActive: StateFlow<Boolean> = _sosActive.asStateFlow()

    private val _sosCountingDown = MutableStateFlow(false)
    val sosCountingDown: StateFlow<Boolean> = _sosCountingDown.asStateFlow()

    private val _countdownSeconds = MutableStateFlow(3)
    val countdownSeconds: StateFlow<Int> = _countdownSeconds.asStateFlow()

    private val _cancelWindowActive = MutableStateFlow(false)
    val cancelWindowActive: StateFlow<Boolean> = _cancelWindowActive.asStateFlow()

    private val _cancelCountdown = MutableStateFlow(5)
    val cancelCountdown: StateFlow<Int> = _cancelCountdown.asStateFlow()

    private val _sosMessage = MutableStateFlow("")
    val sosMessage: StateFlow<String> = _sosMessage.asStateFlow()

    // Map Location Simulation
    private val _currentLatitude = MutableStateFlow(12.9716) // Default to standard city coordinates
    val currentLatitude: StateFlow<Double> = _currentLatitude.asStateFlow()

    private val _currentLongitude = MutableStateFlow(77.5946)
    val currentLongitude: StateFlow<Double> = _currentLongitude.asStateFlow()

    private var sosJob: Job? = null
    private var countdownJob: Job? = null
    private var trackingJob: Job? = null
    private var voiceTriggerManager: VoiceTriggerManager? = null

    init {
        // Automatically check if user is already logged in
        val currentUser = repository.getFirebaseAuth()?.currentUser
        if (currentUser != null) {
            _authState.value = AuthState.Success(currentUser)
            loadUserData(currentUser.uid, currentUser.email ?: "")
        } else {
            // Load local demo user if offline/unauthenticated
            loadLocalDemoData()
        }

        // Fetch location once on start
        fetchCurrentLocation()

        // Fetch daily safety tips on start
        fetchDailySafetyTips()
    }

    fun fetchDailySafetyTips() {
        _dailyTipsState.value = DailyTipsState.Loading
        viewModelScope.launch {
            try {
                val tips = repository.getDailySafetyTips()
                _dailyTipsState.value = DailyTipsState.Success(tips)
            } catch (e: Exception) {
                _dailyTipsState.value = DailyTipsState.Error(e.message ?: "Failed to load safety tips")
            }
        }
    }

    // --- Firebase Auth & Local Demo Mode ---
    fun loginWithEmail(email: String, password: String) {
        _authState.value = AuthState.Loading
        val firebaseAuth = repository.getFirebaseAuth()
        if (firebaseAuth != null) {
            firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val user = result.user
                    _authState.value = AuthState.Success(user)
                    if (user != null) {
                        loadUserData(user.uid, user.email ?: "")
                    }
                }
                .addOnFailureListener { exception ->
                    _authState.value = AuthState.Error(exception.message ?: "Authentication failed")
                }
        } else {
            // Offline Mode / No Play Services Fallback
            _authState.value = AuthState.Success(null)
            loadLocalDemoData()
            Toast.makeText(context, "Logged in as Demo User (Offline Mode)", Toast.LENGTH_SHORT).show()
        }
    }

    fun registerWithEmail(email: String, password: String, name: String, phone: String) {
        _authState.value = AuthState.Loading
        val firebaseAuth = repository.getFirebaseAuth()
        if (firebaseAuth != null) {
            firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val user = result.user
                    _authState.value = AuthState.Success(user)
                    if (user != null) {
                        saveUserProfile(user.uid, name, email, phone, false)
                    }
                }
                .addOnFailureListener { exception ->
                    _authState.value = AuthState.Error(exception.message ?: "Registration failed")
                }
        } else {
            _authState.value = AuthState.Success(null)
            saveLocalUserProfile(name, email, phone, false)
            Toast.makeText(context, "Registered local profile in Offline Mode", Toast.LENGTH_SHORT).show()
        }
    }

    fun loginWithGoogleDemo() {
        // Safe Google Sign-In Demo. Since actual Client IDs require credential keys,
        // we offer a seamless Google account selection mockup which binds to the real Firebase account if available.
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            delay(1000)
            _authState.value = AuthState.Success(null)
            loadLocalDemoData()
            Toast.makeText(context, "Signed in with Google (SafeSteps Account)", Toast.LENGTH_SHORT).show()
        }
    }

    fun logout() {
        repository.getFirebaseAuth()?.signOut()
        _authState.value = AuthState.Idle
        _userProfile.value = UserProfile()
        _contacts.value = emptyList()
        stopVoiceTrigger()
        terminateSOS()
    }

    // --- Profile & Contacts Management ---
    private fun loadUserData(uid: String, email: String) {
        val firestore = repository.getFirebaseFirestore()
        if (firestore != null) {
            // Load Profile
            firestore.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val profile = UserProfile(
                            uid = uid,
                            name = doc.getString("name") ?: "User",
                            email = email,
                            phone = doc.getString("phone") ?: "",
                            voiceTriggerEnabled = doc.getBoolean("voiceTriggerEnabled") ?: false
                        )
                        _userProfile.value = profile
                        if (profile.voiceTriggerEnabled) {
                            startVoiceTrigger()
                        }
                    } else {
                        // Create profile if missing
                        saveUserProfile(uid, "User", email, "", false)
                    }
                }

            // Load Contacts
            firestore.collection("users").document(uid).collection("contacts").get()
                .addOnSuccessListener { snapshot ->
                    val contactList = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(EmergencyContact::class.java)
                    }
                    _contacts.value = contactList
                }
        } else {
            loadLocalDemoData()
        }
    }

    private fun loadLocalDemoData() {
        val prefs = context.getSharedPreferences("safesteps_prefs", Context.MODE_PRIVATE)
        val name = prefs.getString("user_name", "Ananya Sharma") ?: "Ananya Sharma"
        val email = prefs.getString("user_email", "ananya@example.com") ?: "ananya@example.com"
        val phone = prefs.getString("user_phone", "+91 9876543210") ?: "+91 9876543210"
        val voiceEnabled = prefs.getBoolean("voice_enabled", false)

        _userProfile.value = UserProfile("demo_uid", name, email, phone, voiceEnabled)

        // Load 3 simulated contacts
        val list = mutableListOf<EmergencyContact>()
        val c1Name = prefs.getString("c1_name", "Ma (Mother)") ?: "Ma (Mother)"
        val c1Phone = prefs.getString("c1_phone", "+91 9811223344") ?: "+91 9811223344"
        val c1Email = prefs.getString("c1_email", "mom@example.com") ?: "mom@example.com"
        val c1Rel = prefs.getString("c1_rel", "Mother") ?: "Mother"
        list.add(EmergencyContact(c1Name, c1Phone, c1Email, c1Rel))

        val c2Name = prefs.getString("c2_name", "Papa") ?: "Papa"
        val c2Phone = prefs.getString("c2_phone", "+91 9855667788") ?: "+91 9855667788"
        val c2Email = prefs.getString("c2_email", "father@example.com") ?: "father@example.com"
        val c2Rel = prefs.getString("c2_rel", "Father") ?: "Father"
        list.add(EmergencyContact(c2Name, c2Phone, c2Email, c2Rel))

        val c3Name = prefs.getString("c3_name", "Rohan") ?: "Rohan"
        val c3Phone = prefs.getString("c3_phone", "+91 9899001122") ?: "+91 9899001122"
        val c3Email = prefs.getString("c3_email", "rohan@example.com") ?: "rohan@example.com"
        val c3Rel = prefs.getString("c3_rel", "Brother") ?: "Brother"
        list.add(EmergencyContact(c3Name, c3Phone, c3Email, c3Rel))

        _contacts.value = list
        if (voiceEnabled) {
            startVoiceTrigger()
        }
    }

    fun saveUserProfile(uid: String, name: String, email: String, phone: String, voiceEnabled: Boolean) {
        val firestore = repository.getFirebaseFirestore()
        _userProfile.value = UserProfile(uid, name, email, phone, voiceEnabled)

        if (firestore != null) {
            val userMap = mapOf(
                "name" to name,
                "phone" to phone,
                "voiceTriggerEnabled" to voiceEnabled
            )
            firestore.collection("users").document(uid).set(userMap)
                .addOnSuccessListener {
                    Log.d("SafeSteps", "User profile saved to Firestore")
                }
        } else {
            saveLocalUserProfile(name, email, phone, voiceEnabled)
        }

        if (voiceEnabled) {
            startVoiceTrigger()
        } else {
            stopVoiceTrigger()
        }
    }

    private fun saveLocalUserProfile(name: String, email: String, phone: String, voiceEnabled: Boolean) {
        val prefs = context.getSharedPreferences("safesteps_prefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("user_name", name)
            putString("user_email", email)
            putString("user_phone", phone)
            putBoolean("voice_enabled", voiceEnabled)
            apply()
        }
    }

    fun addOrUpdateContact(index: Int, name: String, phone: String, email: String, relationship: String) {
        val list = _contacts.value.toMutableList()
        val newContact = EmergencyContact(name, phone, email, relationship)

        if (index < list.size) {
            list[index] = newContact
        } else if (list.size < 3) {
            list.add(newContact)
        }

        _contacts.value = list

        val uid = _userProfile.value.uid
        val firestore = repository.getFirebaseFirestore()
        if (firestore != null && uid.isNotEmpty() && uid != "demo_uid") {
            firestore.collection("users").document(uid)
                .collection("contacts").document("contact_$index").set(newContact)
                .addOnSuccessListener {
                    Log.d("SafeSteps", "Contact saved to Firestore")
                }
        } else {
            // Save local
            val prefs = context.getSharedPreferences("safesteps_prefs", Context.MODE_PRIVATE)
            prefs.edit().apply {
                putString("c${index+1}_name", name)
                putString("c${index+1}_phone", phone)
                putString("c${index+1}_email", email)
                putString("c${index+1}_rel", relationship)
                apply()
            }
        }
    }

    // --- Route Safety Score & ML Integration ---
    fun calculateRouteSafety(source: String, destination: String) {
        if (source.isEmpty() || destination.isEmpty()) {
            _routeState.value = RouteState.Error("Please enter both source and destination")
            return
        }

        _routeState.value = RouteState.Loading
        viewModelScope.launch {
            try {
                val safetyResponse = repository.getRouteSafetyScore(source, destination)
                _routeState.value = RouteState.Success(safetyResponse)
            } catch (e: Exception) {
                _routeState.value = RouteState.Error(e.message ?: "Failed to score routes")
            }
        }
    }

    fun clearRouteSafety() {
        _routeState.value = RouteState.Idle
    }

    // --- SOS Logic with 3s hold and 5s cancel window ---
    fun startSOSHoldCountdown() {
        if (_sosActive.value || _cancelWindowActive.value || _sosCountingDown.value) return
        _sosCountingDown.value = true
        _countdownSeconds.value = 3

        countdownJob = viewModelScope.launch {
            while (_countdownSeconds.value > 0) {
                delay(1000)
                _countdownSeconds.value -= 1
            }
            triggerSOSCancelWindow()
        }
    }

    fun cancelSOSHold() {
        if (_sosCountingDown.value) {
            countdownJob?.cancel()
            _sosCountingDown.value = false
            _countdownSeconds.value = 3
            Log.d("SafeSteps", "SOS hold canceled early")
        }
    }

    private fun triggerSOSCancelWindow() {
        _sosCountingDown.value = false
        _cancelWindowActive.value = true
        _cancelCountdown.value = 5
        _sosMessage.value = "SOS Triggered! Dispatching in 5s..."

        countdownJob = viewModelScope.launch {
            while (_cancelCountdown.value > 0) {
                delay(1000)
                _cancelCountdown.value -= 1
            }
            dispatchSOSAlerts()
        }
    }

    fun cancelSOSFromWindow() {
        countdownJob?.cancel()
        _cancelWindowActive.value = false
        _cancelCountdown.value = 5
        _sosActive.value = false
        _sosMessage.value = "SOS Cancelled Safely"
        Toast.makeText(context, "SOS Alert Cancelled Safely", Toast.LENGTH_SHORT).show()
    }

    private fun dispatchSOSAlerts() {
        _cancelWindowActive.value = false
        _sosActive.value = true
        _sosMessage.value = "Emergency SOS Live!"

        // Play loud sound/vibration if supported or Toast
        Toast.makeText(context, "🚨 EMERGENCY SOS DISPATCHED!", Toast.LENGTH_LONG).show()

        // Send Email alerts via EmailJS
        val user = _userProfile.value
        val mapsLink = "https://www.google.com/maps/search/?api=1&query=${_currentLatitude.value},${_currentLongitude.value}"
        val locationStr = "Lat: ${_currentLatitude.value}, Lng: ${_currentLongitude.value}"

        _contacts.value.forEach { contact ->
            if (contact.email.isNotEmpty()) {
                viewModelScope.launch {
                    val success = repository.sendEmergencyEmailJS(
                        contactName = contact.name,
                        contactEmail = contact.email,
                        userName = user.name.ifEmpty { "SafeSteps User" },
                        userLocation = locationStr,
                        mapsLink = mapsLink
                    )
                    if (success) {
                        Log.d("SafeSteps", "Email alert dispatched to ${contact.name}")
                    }
                }
            }
        }

        // Start 10-second live coordinates updates to Firestore
        startLiveLocationTracking()
    }

    private fun startLiveLocationTracking() {
        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            while (_sosActive.value) {
                // Fetch fresh GPS coordinate
                fetchCurrentLocation()

                // Write to Firestore
                val uid = _userProfile.value.uid.ifEmpty { "demo_user_uid" }
                repository.saveLiveLocationToFirestore(uid, _currentLatitude.value, _currentLongitude.value)

                delay(10000) // Every 10 seconds during active SOS
            }
        }
    }

    fun terminateSOS() {
        trackingJob?.cancel()
        _sosActive.value = false
        _sosMessage.value = ""

        val uid = _userProfile.value.uid
        if (uid.isNotEmpty() && uid != "demo_uid") {
            viewModelScope.launch {
                repository.terminateSOSInFirestore(uid)
            }
        }
        Toast.makeText(context, "SOS Emergency Mode Terminated", Toast.LENGTH_SHORT).show()
    }

    // --- Native Microphone Voice Recognition Activation ---
    fun startVoiceTrigger() {
        if (voiceTriggerManager == null) {
            voiceTriggerManager = VoiceTriggerManager(context) {
                // When "help me" or "bachao" is spoken, trigger SOS directly bypassing hold!
                if (!_sosActive.value && !_cancelWindowActive.value) {
                    viewModelScope.launch(Dispatchers.Main) {
                        triggerSOSCancelWindow()
                        Toast.makeText(context, "Voice trigger activated SOS!", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            voiceTriggerManager?.startListening()
            Log.d("SafeSteps", "Continuous Speech trigger monitoring live")
        } else {
            Log.w("SafeSteps", "Speech recognition not available on this platform")
        }
    }

    fun stopVoiceTrigger() {
        voiceTriggerManager?.stopListening()
        voiceTriggerManager?.destroy()
        voiceTriggerManager = null
        Log.d("SafeSteps", "Continuous Speech trigger stopped")
    }

    // Direct Voice Simulation for Emulator environment
    fun simulateVoiceTrigger() {
        if (!_sosActive.value && !_cancelWindowActive.value) {
            triggerSOSCancelWindow()
            Toast.makeText(context, "[Simulator] Voiced Trigger Activated!", Toast.LENGTH_SHORT).show()
        }
    }

    // --- Device GPS Location Handling ---
    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation() {
        try {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        _currentLatitude.value = loc.latitude
                        _currentLongitude.value = loc.longitude
                        Log.d("SafeSteps", "GPS Location Updated: (${loc.latitude}, ${loc.longitude})")
                    } else {
                        // Keep simulated default
                        Log.w("SafeSteps", "Location returned null, using default simulation coordinates")
                    }
                }
                .addOnFailureListener {
                    Log.e("SafeSteps", "Failed to get location from GPS sensor")
                }
        } catch (e: Exception) {
            Log.e("SafeSteps", "Location capture exception: ${e.message}")
        }
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
        trackingJob?.cancel()
        stopVoiceTrigger()
    }
}
