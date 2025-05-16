package no.uio.ifi.in2000.gruppe40.prosjekt

import io.mockk.coEvery
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.AlertProperties
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.Feature
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.Geometry
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.MetalertRepository
import no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert.MetalertResponse
import no.uio.ifi.in2000.gruppe40.prosjekt.ui.weather.WeatherViewModel
import org.junit.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Before
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.After

//checks that the fetched metalerts are displayed in mapview
@ExperimentalCoroutinesApi
class WarningsMapViewTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var repository: MetalertRepository
    private lateinit var viewModel: WeatherViewModel

    @Before
    fun setUp() {
        //Override main dispatcher with test dispatcher before test
        Dispatchers.setMain(testDispatcher) // Manually set Main dispatcher for coroutines

        //create mock repository
        repository = mockk()

        //initialize viewmodel with the mock repository
        viewModel = WeatherViewModel(repository)
    }

    @After
    fun tearDown() {
        //resets main dispatcher after test
        Dispatchers.resetMain()
    }

    @Test
    fun fetchMetalerts_updates_alertPolygons_when_data_is_returned() = runTest {
        //Dummy data for testing
        val feature = Feature(
            geometry = Geometry(
                type = "Polygon",
                coordinates = listOf(
                    listOf(
                        listOf(10.0, 60.0),
                        listOf(11.0, 60.0),
                        listOf(11.0, 61.0),
                        listOf(10.0, 61.0),
                        listOf(10.0, 60.0)
                    )
                )
            ),
            properties = AlertProperties(
                riskMatrixColor = "red",
                eventAwarenessName = "Storm",
                area = "Oslofjord",
                eventEndingTime = "2025-05-20T14:00:00Z",
                severity = "High",
                certainty = "Likely",
                description = "Storm warning for coastal areas",
                consequences = "Strong winds may affect boats",
                instruction = "Avoid sailing",
                title = "Test",
                event = "test"
            )
        )

        val featureList = listOf(feature)
        val response = MetalertResponse(features = featureList)

        //fetches alerts and returns response with the dummy data
        coEvery { repository.fetchWarning("marine") } returns Result.success(response)


        viewModel.fetchMetalerts()
        advanceUntilIdle()

        //now there should be one alert in alertPolygons
        val polygons = viewModel.alertPolygons
        assertEquals(1, polygons.size)

        //checks that the polygons features matches the dummy data
        val polygon = polygons[0]
        assertEquals(feature, polygon.feature)
        assertEquals(5, polygon.coordinates.size)
    }
}