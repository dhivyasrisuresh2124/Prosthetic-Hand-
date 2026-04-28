package com.example.prosthetichand

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.prosthetichand.ui.theme.ProstheticHandTheme
import kotlin.math.atan2
import kotlin.math.sqrt

class MainActivity : ComponentActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var gravitySensor: Sensor? = null

    private var pitch by mutableFloatStateOf(0f)
    private var activeGrip by mutableStateOf("Hook Grip (Carrying Loads)")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        gravitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
        
        enableEdgeToEdge()
        setContent {
            ProstheticHandTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BionicDashboard(
                        activeGrip = activeGrip,
                        pitchValue = pitch,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        gravitySensor?.also { gravity ->
            sensorManager.registerListener(this, gravity, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_GRAVITY) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Calculate pitch in degrees
            // Pitch is the angle relative to the horizontal plane
            val calculatedPitch = Math.toDegrees(atan2((-x).toDouble(), sqrt((y * y + z * z).toDouble()))).toFloat()
            
            pitch = calculatedPitch
            activeGrip = determineGrip(pitch)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for this implementation
    }
}

@Composable
fun BionicDashboard(activeGrip: String, pitchValue: Float, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().padding(20.dp)) {
        Text(text = "Aero-Gesture Controller", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Tilt Pitch: ${String.format("%.1f", pitchValue)}°", style = MaterialTheme.typography.bodyMedium)
        
        Spacer(modifier = Modifier.height(20.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "CURRENT MODE:")
                Text(
                    text = activeGrip,
                    color = Color.Blue,
                    style = MaterialTheme.typography.displaySmall
                )
            }
        }
    }
}

fun determineGrip(pitch: Float): String {
    return when {
        pitch > 70f -> "Power Grip (Heavy Objects)"
        pitch in -10f..10f -> "Precision Pinch (Fine Tasks)"
        else -> "Hook Grip (Carrying Loads)"
    }
}

@Preview(showBackground = true)
@Composable
fun BionicDashboardPreview() {
    ProstheticHandTheme {
        BionicDashboard("Power Grip", 75f)
    }
}
