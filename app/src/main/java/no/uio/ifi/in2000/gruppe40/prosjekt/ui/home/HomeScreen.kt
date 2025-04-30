package no.uio.ifi.in2000.gruppe40.prosjekt.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import com.google.android.gms.maps.model.LatLng
import no.uio.ifi.in2000.gruppe40.prosjekt.R
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather.WeatherViewModel
import java.util.Locale

/*
@Composable
fun HomeScreen() {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf("nedbør", "vind", "strøm", "bølgehøyde")
    var selectedOption by remember { mutableStateOf("Velg visning av værforhold") }
    var searchText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Hjemskjerm", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        //søkefelt
        OutlinedTextField(
            value = searchText,
            onValueChange = {
                searchText = it
                //legg til funksjonalitet for søk
            },
            label = { Text("Søk etter sted") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            //dropdown meny
            Box(
                modifier = Modifier.weight(1f)
            ) {
                Button(onClick = { expanded = true }) {
                    Text(selectedOption)
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                selectedOption = option
                                expanded = false
                                //legg til funksjonalitet ved valg
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            MapView(selectedOption)
        }
    }
}*/

/*
@Composable
fun HomeScreen() {
    val viewModel: WeatherViewModel = viewModel() // Get ViewModel here
    var expanded by remember { mutableStateOf(false) }
    val options = listOf("nedbør", "vind", "strøm", "bølgehøyde")
    //val selectedOption by viewModel.selectedOption
    val selectedOption = viewModel.selectedOption
    var searchText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Hjemskjerm", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // Search field
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Søk etter sted") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dropdown menu
            Box(modifier = Modifier.weight(1f)) {
                Button(onClick = { expanded = true }) {
                    Text(selectedOption)
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                viewModel.updateSelectedOption(option)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            MapView(selectedOption)
        }
    }
}*/

/*
@Composable
fun HomeScreen(viewModel: WeatherViewModel) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf("nedbør", "vind", "strøm", "bølgehøyde")
    val selectedOption = viewModel.selectedOption
    var searchText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Hjemskjerm", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // Search field
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Søk etter sted") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dropdown menu
            Box(modifier = Modifier.weight(1f)) {
                Button(onClick = { expanded = true }) {
                    Text(selectedOption)
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                viewModel.updateSelectedOption(option)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.fillMaxSize().border(2.dp, Color.Black)) {
            MapView(viewModel)
        }
    }
}*/

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(weatherviewModel: WeatherViewModel) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val options = listOf("nedbør", "vind", "strøm", "bølgehøyde")
    val selectedOption = weatherviewModel.selectedOption
    var searchText by remember { mutableStateOf("") }
    var searchResultLatLng by remember { mutableStateOf<LatLng?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SEA PLANNER",
                style = MaterialTheme.typography.headlineMedium,
            )

            Spacer(modifier = Modifier.width(8.dp))

            Image(
                painter = painterResource(id = R.drawable.fishing), // your app icon
                contentDescription = "Boat icon",
                modifier = Modifier.size(50.dp)
            )
        }

        // Styled Search Field

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                //.background(Color.White)
        ) {

            MapView(weatherviewModel)

            Column(
                Modifier
                    .fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Søk etter sted") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth(),
                    //
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        weatherviewModel.settZoomPostion(searchText, context)
                    }),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = Color.Gray,
                        cursorColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                // Dropdown menu
                //Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.Black,
                        containerColor = Color.White
                    )
                ) {
                    Text(text = selectedOption.replaceFirstChar {
                        if (it.isLowerCase()) it.titlecase(
                            Locale.getDefault()
                        ) else it.toString()
                    })
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown arrow"
                    )
            }


                //}

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        //.background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, Color.Black, RoundedCornerShape(8.dp))
                ) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(option.replaceFirstChar {
                                    if (it.isLowerCase()) it.titlecase(
                                        Locale.getDefault()
                                    ) else it.toString()
                                })
                            },
                            onClick = {
                                weatherviewModel.updateSelectedOption(option)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        // Map view in card
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            //MapView(weatherviewModel)
        }
    }
}


