# Architecture

We have adhered closely to established [Android "best practices"](https://developer.android.com/topic/architecture/recommendations). The application follows a layered MVVM architecture, where the data layer and the UI layer are cleanly separated and each component has a well-defined, single responsibility. 
This structure delivers high cohesion within each layer and low coupling between layers, these are the key principles for writing robust and maintainable code.

> Examples:
>> Cohesion: For example, the sole purpose of `BoatDataSource` is to get coordinates, name, shiptype etc. Thereafter fetch the data from the BarentsWatch API and deserialize it.

>> Coupling: `WeatherScreen` for example only depends on data from `WeatherViewModel`.

We have tried to deliver high cohesion and low coupling between layers throughout the whole structure and not just in the examples above.


For our architeture we have used "Unidirectional Data Flow". Which means that state flows in only one direction, every composable reads state but never mutates it directly. When the user performs an action like choosing a location from a dropdown meny, the composable then calls an intent function/method in its ViewModel.
The ViewModel then updates this chosen variable (location) by using `StateFlow`. Each time the StateFlow emits a new value, the Compose runtime automatically recomposes the UI, ensuring the screen always mirrors the current data. 

>Example:
>> Whenever the user selects a location in `WeatherScreen`, the composable calls a function in `WeatherViewModel`that updates the `chosenItem` StateFlow. Because the UI collects this flow with collectAsState(), the dropdown menu instantly reflects the new selection.

## Further Development

### API level

#### MinSDK

**minSdk = 26**

#### Target SDK
**targetSdk = 35**

### Maintenance and further development.

The application is made in Kotlin using Jetpack Compose. 
