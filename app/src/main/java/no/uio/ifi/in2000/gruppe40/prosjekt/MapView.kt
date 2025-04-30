package no.uio.ifi.in2000.gruppe40.prosjekt

/*
fun bitmapDescriptorFromVector(context: Context, @DrawableRes vectorResId: Int): BitmapDescriptor {
    val vectorDrawable = ContextCompat.getDrawable(context, vectorResId)!!
    val width = 50
    val height = 50

    vectorDrawable.setBounds(0, 0, width, height)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    vectorDrawable.draw(canvas)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}


@Composable
fun MapView(
    weatherViewModel: WeatherViewModel,
    boatViewModel: BoatViewModel
) {
    val context = LocalContext.current

    val allBoats        by boatViewModel.allBoats.collectAsState()
    val fishingBoats    by boatViewModel.fishingBoats.collectAsState()
    val towingBoats     by boatViewModel.towingBoats.collectAsState()
    val sailingBoats    by boatViewModel.sailingBoats.collectAsState()
    val enforcementBoats by boatViewModel.enforcementBoats.collectAsState()
    val commercialBoats by boatViewModel.commercialBoats.collectAsState()
    val medicalBoats    by boatViewModel.medicalBoats.collectAsState()
    val divingBoats     by boatViewModel.divingBoats.collectAsState()

    val mapStyle = loadMapStyle()
    val boundsNorge = LatLngBounds(
        LatLng(57.9, 4.0),
        LatLng(71.3, 31.0)
    )

    var mapProperties by remember {
        mutableStateOf(
            MapProperties(
                isMyLocationEnabled = false,
                latLngBoundsForCameraTarget = boundsNorge,
                minZoomPreference = 7f,
                maxZoomPreference = 15f,
                mapStyleOptions = mapStyle
            )
        )
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(60.405892, 5.273913), 12f)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) mapProperties = mapProperties.copy(isMyLocationEnabled = true)
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            mapProperties = mapProperties.copy(isMyLocationEnabled = true)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    var menuExpanded     by remember { mutableStateOf(false) }
    var showAll          by remember { mutableStateOf(false) }
    var showFishing      by remember { mutableStateOf(false) }
    var showTowing       by remember { mutableStateOf(false) }
    var showSailing      by remember { mutableStateOf(false) }
    var showEnforcement  by remember { mutableStateOf(false) }
    var showCommercial   by remember { mutableStateOf(false) }
    var showMedical      by remember { mutableStateOf(false) }
    var showDiving       by remember { mutableStateOf(false) }

    val boatsToShow = when {
        showAll         -> allBoats
        showFishing     -> fishingBoats
        showTowing      -> towingBoats
        showSailing     -> sailingBoats
        showEnforcement -> enforcementBoats
        showCommercial  -> commercialBoats
        showMedical     -> medicalBoats
        showDiving      -> divingBoats
        else            -> emptyList()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            properties = mapProperties,
            cameraPositionState = cameraPositionState
        ) {
            ShowBoats(context = context, boats = boatsToShow)
        }

        // --- Vis båter-knapp + Dropdown ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Column {
                Button(
                    onClick = { menuExpanded = !menuExpanded },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2))
                ) {
                    Text("Vis båter", color = Color.White)
                }
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier
                    .width(220.dp)
                    .background(Color.White, RoundedCornerShape(8.dp))
            ) {
                @Composable
                fun FilterRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = checked, onCheckedChange = null)
                                Spacer(Modifier.width(8.dp))
                                Text(label)
                            }
                        },
                        onClick = { onToggle(!checked) }
                    )
                }

                FilterRow("Vis alle båter", showAll) {
                    showAll = it
                    if (it) {
                        showFishing = false; showTowing = false
                        showSailing = false; showEnforcement = false
                        showCommercial = false; showMedical = false
                        showDiving = false
                    }
                }

                Divider()
                FilterRow("Fiskebåter", showFishing)         { showFishing = it; if (it) showAll = false }
                FilterRow("Slepebåter", showTowing)          { showTowing = it; if (it) showAll = false }
                FilterRow("Seilbåter", showSailing)          { showSailing = it; if (it) showAll = false }
                FilterRow("Patrulje/militære", showEnforcement) { showEnforcement = it; if (it) showAll = false }
                FilterRow("Kommersielle", showCommercial)    { showCommercial = it; if (it) showAll = false }
                FilterRow("Medisinske", showMedical)         { showMedical = it; if (it) showAll = false }
                FilterRow("Dykkebåter", showDiving)          { showDiving = it; if (it) showAll = false }
            }
        }
    }
}




fun generateRandomWeatherData(option: String): WeatherData {
    val points = mutableListOf<WeatherPoint>()
    val arrows = mutableListOf<WeatherArrow>()

    for (i in 1..10) {
        val latLng = LatLng(60.40 + Random.nextDouble(-0.05, 0.05), 5.27 + Random.nextDouble(-0.05, 0.05))

        if (option == "nedbør" || option == "bølgehøyde") {
            points.add(WeatherPoint(latLng, Random.nextDouble(5.0, 10.0)))
        }

        if (option == "vind" || option == "strøm") {
            val direction = Random.nextDouble(0.0, 360.0)
            val strength = Random.nextDouble(1.0, 10.0)
            val endLatLng = LatLng(
                latLng.latitude + 0.01 * cos(Math.toRadians(direction)),
                latLng.longitude + 0.01 * sin(Math.toRadians(direction))
            )
            arrows.add(WeatherArrow(listOf(latLng, endLatLng), strength))
        }
    }

    return WeatherData(points, arrows)
}

*/




