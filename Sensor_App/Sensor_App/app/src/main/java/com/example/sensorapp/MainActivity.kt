package com.example.sensorapp

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sensorapp.ui.theme.SensorAppTheme

// Data class for each sensor
data class SensorItem(
    val name: String,
    val type: Int,
    val iconRes: Int,
    val color: Color,
    var value: String = "Waiting...",
    var available: Boolean = false
)

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var sensors = mutableStateListOf<SensorItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extend to full screen
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Force status bar & navigation bar to black
        val insetsController = WindowInsetsControllerCompat(window, window.decorView)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        insetsController.isAppearanceLightStatusBars = false
        insetsController.isAppearanceLightNavigationBars = false

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        // List of sensors
        sensors.addAll(
            listOf(
                SensorItem("Accelerometer", Sensor.TYPE_ACCELEROMETER, R.drawable.img_2, Color(0xFF4CAF50)),
                SensorItem("Gyroscope", Sensor.TYPE_GYROSCOPE, R.drawable.img_1, Color(0xFF2196F3)),
                SensorItem("Magnetometer", Sensor.TYPE_MAGNETIC_FIELD, R.drawable.img, Color(0xFFFF9800)),
                SensorItem("Proximity", Sensor.TYPE_PROXIMITY, R.drawable.img_3, Color(0xFFE91E63)),
                SensorItem("Ambient Light", Sensor.TYPE_LIGHT, R.drawable.img_4, Color(0xFFFFEB3B)),
                SensorItem("Gravity", Sensor.TYPE_GRAVITY, R.drawable.img_5, Color(0xFF9C27B0)),
                SensorItem("Step Counter", Sensor.TYPE_STEP_COUNTER, R.drawable.img_6, Color(0xFF00BCD4), value = "Not supported on this device"),
                SensorItem("Step Detector", Sensor.TYPE_STEP_DETECTOR, R.drawable.img_7, Color(0xFF795548), value = "Not supported on this device"),
                SensorItem("Linear Acceleration", Sensor.TYPE_LINEAR_ACCELERATION, R.drawable.img_8, Color(0xFF607D8B))
            )
        )

        // Register only supported sensors
        sensors.forEachIndexed { index, item ->
            if (item.type == Sensor.TYPE_STEP_COUNTER || item.type == Sensor.TYPE_STEP_DETECTOR) {
                sensors[index] = item.copy(available = false, value = "Not supported on this device")
            } else {
                val sensor = sensorManager.getDefaultSensor(item.type)
                if (sensor != null) {
                    sensors[index] = item.copy(available = true)
                    sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
                } else {
                    sensors[index] = item.copy(available = false, value = "Not available")
                }
            }
        }

        setContent {
            SensorAppTheme {
                Navigation(sensors)
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (event.sensor.type == Sensor.TYPE_STEP_COUNTER || event.sensor.type == Sensor.TYPE_STEP_DETECTOR) return

        val index = sensors.indexOfFirst { it.type == event.sensor.type }
        if (index != -1) {
            val newValue = if (event.values.size >= 3) {
                "X: %.2f, Y: %.2f, Z: %.2f".format(
                    event.values[0], event.values[1], event.values[2]
                )
            } else {
                "Value: %.2f".format(event.values[0])
            }
            sensors[index] = sensors[index].copy(value = newValue)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }
}

@Composable
fun Navigation(sensors: List<SensorItem>) {
    val navController: NavHostController = rememberNavController()
    NavHost(navController = navController, startDestination = "getStarted") {
        composable("getStarted") {
            GetStartedScreen(navController)
        }
        composable("homeScreen") {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                containerColor = Color.Black
            ) { innerPadding ->
                DashboardScreen(
                    sensors = sensors,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
fun GetStartedScreen(navController: NavHostController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {


        Image(
            painter = painterResource(id = R.drawable.img_9),
            contentDescription = "App Logo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )


        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
        )


        Image(
            painter = painterResource(id = R.drawable.img_10),
            contentDescription = "Logo",
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp)
                .size(120.dp)
        )



        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text(
                text = "Welcome to Sensor Dashboard",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Text(
                text = "Monitor and explore your device sensors\nin real-time with clean visualization.",
                style = TextStyle(
                    color = Color.Gray,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal
                ),
                modifier = Modifier.padding(bottom = 32.dp),
                lineHeight = 20.sp
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .fillMaxWidth()
                    .background(Color(0xFF00008A))
                    .clickable {
                        navController.navigate("homeScreen") {
                            popUpTo("getStarted") { inclusive = true }
                        }
                    }
                    .padding(vertical = 14.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Get Started",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}




@Composable
fun DashboardScreen(sensors: List<SensorItem>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Text(
            text = "Sensor Dashboard",
            style = TextStyle(
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.W700,
            ),
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Text(
            text = "Monitor your device sensors in real-time",
            style = TextStyle(
                color = Color.Gray,
                fontSize = 16.sp,
                fontWeight = FontWeight.W400
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(sensors) { sensor ->
                UiCard(sensor)
            }
        }
    }
}

@Composable
fun UiCard(sensor: SensorItem) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .size(150.dp)
            .background(Color(0xFF121212), shape = RoundedCornerShape(8.dp))
            .border(
                width = 1.6.dp,
                color = Color(0xFF3A3A3A),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(sensor.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = sensor.iconRes),
                    contentDescription = sensor.name,
                    tint = sensor.color,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = sensor.name,
                style = TextStyle(
                    color = if (sensor.available) Color.White else Color.Red,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W600
                )
            )
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = sensor.value,
                style = TextStyle(
                    color = Color.Gray.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W400
                )
            )
        }
    }
}
