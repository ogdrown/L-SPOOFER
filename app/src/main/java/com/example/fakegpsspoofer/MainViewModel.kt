package com.example.fakegpsspoofer

import android.app.Application
import android.content.Intent
import android.location.LocationManager
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.google.android.gms.maps.model.LatLng

class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val _isSpoofing = MutableStateFlow(false)
    val isSpoofing: StateFlow<Boolean> = _isSpoofing.asStateFlow()

    private val _selectedLocation = MutableStateFlow(LatLng(0.0, 0.0))
    val selectedLocation: StateFlow<LatLng> = _selectedLocation.asStateFlow()

    private val _mockAppError = MutableStateFlow(false)
    val mockAppError: StateFlow<Boolean> = _mockAppError.asStateFlow()

    private val _isWalking = MutableStateFlow(false)
    val isWalking: StateFlow<Boolean> = _isWalking.asStateFlow()

    fun updateLocation(latLng: LatLng) {
        _selectedLocation.value = latLng
        if (_isSpoofing.value) {
            startSpoofService(latLng.latitude, latLng.longitude, _isWalking.value)
        }
    }

    fun toggleWalking() {
        _isWalking.value = !_isWalking.value
        if (_isSpoofing.value) {
            startSpoofService(_selectedLocation.value.latitude, _selectedLocation.value.longitude, _isWalking.value)
        }
    }

    fun toggleSpoofing() {
        if (_isSpoofing.value) {
            stopSpoofService()
            _isSpoofing.value = false
        } else {
            val success = startSpoofService(_selectedLocation.value.latitude, _selectedLocation.value.longitude, _isWalking.value)
            if (success) {
                _isSpoofing.value = true
                _mockAppError.value = false
            } else {
                _mockAppError.value = true
            }
        }
    }
    
    fun dismissError() {
        _mockAppError.value = false
    }

    private fun startSpoofService(lat: Double, lon: Double, isWalking: Boolean): Boolean {
        val app = getApplication<Application>()
        
        val locationManager = app.getSystemService(Application.LOCATION_SERVICE) as LocationManager
        try {
            locationManager.addTestProvider(
                LocationManager.GPS_PROVIDER, false, false, false, false, true, true, true, 0, 5
            )
            locationManager.removeTestProvider(LocationManager.GPS_PROVIDER)
        } catch (e: SecurityException) {
            return false 
        } catch (e: Exception) {
        }

        val intent = Intent(app, SpooferService::class.java).apply {
            action = SpooferService.ACTION_START
            putExtra(SpooferService.EXTRA_LAT, lat)
            putExtra(SpooferService.EXTRA_LON, lon)
            putExtra(SpooferService.EXTRA_WALK, isWalking)
        }
        app.startForegroundService(intent)
        return true
    }

    private fun stopSpoofService() {
        val app = getApplication<Application>()
        val intent = Intent(app, SpooferService::class.java).apply {
            action = SpooferService.ACTION_STOP
        }
        app.startService(intent)
    }

    companion object {
        const val EXTRA_WALK = "EXTRA_WALK"
    }
}
