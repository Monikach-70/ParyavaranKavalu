package com.example.paryavarankavalu

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import coil.compose.rememberAsyncImagePainter
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class MainActivity : ComponentActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        setContent {
            ParyavaranUI(fusedLocationClient)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParyavaranUI(
    fusedLocationClient: FusedLocationProviderClient
) {

    var expanded by remember { mutableStateOf(false) }

    var selectedWaste by remember {
        mutableStateOf("Plastic Waste")
    }

    var locationText by remember {
        mutableStateOf("Fetching location...")
    }

    var imageUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var isCleaned by remember {
        mutableStateOf(false)
    }

    var ecoPoints by remember {
        mutableStateOf(120)
    }

    var reportSubmitted by remember {
        mutableStateOf(false)
    }

    val wasteTypes = listOf(
        "Plastic Waste",
        "Food Waste",
        "Medical Waste",
        "Electronic Waste",
        "Glass Waste",
        "Paper Waste",
        "Metal Waste"
    )

    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->

        if (isGranted) {

            if (
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {

                fusedLocationClient.lastLocation
                    .addOnSuccessListener { location: Location? ->

                        if (location != null) {

                            locationText =
                                "Latitude: ${location.latitude}\nLongitude: ${location.longitude}"

                        } else {

                            locationText = "Location not found"
                        }
                    }

            }

        } else {

            locationText = "Permission Denied"
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        imageUri = uri
    }

    LaunchedEffect(Unit) {

        launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF5F7FA))
            .padding(20.dp)
    ) {

        Text(
            text = "Paryavaran Kavalu 🌍",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B5E20)
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Protect Environment Together",
            fontSize = 18.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF4CAF50)
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Eco Karma Points",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = ecoPoints.toString(),
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Current Location",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE8F5E9)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = locationText,
                modifier = Modifier.padding(15.dp),
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Waste Type",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {

            TextField(
                value = selectedWaste,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {

                wasteTypes.forEach { waste ->

                    DropdownMenuItem(
                        text = { Text(waste) },
                        onClick = {
                            selectedWaste = waste
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {
                imagePicker.launch("image/*")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2E7D32)
            )
        ) {

            Text(
                text = "Upload Waste Image",
                fontSize = 18.sp
            )
        }

        imageUri?.let {

            Spacer(modifier = Modifier.height(15.dp))

            Image(
                painter = rememberAsyncImagePainter(it),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {
                reportSubmitted = true
                ecoPoints += 10
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD32F2F)
            )
        ) {

            Text(
                text = "Report Waste",
                fontSize = 18.sp
            )
        }

        if (reportSubmitted) {

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor =
                        if (isCleaned)
                            Color(0xFF4CAF50)
                        else
                            Color(0xFFD32F2F)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text =
                            if (isCleaned)
                                "Area Cleaned ✅"
                            else
                                "Waste Reported ⚠️",

                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text =
                            if (isCleaned)
                                "Status: Cleaned"
                            else
                                "Status: Pending",

                        color = Color.White,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Button(
                        onClick = {
                            isCleaned = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White
                        )
                    ) {

                        Text(
                            text = "Mark as Cleaned",
                            color =
                                if (isCleaned)
                                    Color(0xFF4CAF50)
                                else
                                    Color(0xFFD32F2F)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "Admin Dashboard",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "Total Reports: 15",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text =
                            if (isCleaned)
                                "Cleaned Reports: 10"
                            else
                                "Pending Reports: 5",

                        fontSize = 18.sp
                    )
                }
            }

            if (ecoPoints >= 130) {

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "🎁 Reward Unlocked!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "You earned a Green Reward Coupon",
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    }
}