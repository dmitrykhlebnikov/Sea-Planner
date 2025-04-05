package no.uio.ifi.in2000.gruppe40.prosjekt.data.boat

class BoatRepository() {
    private var boatRepository: List<Boat> = emptyList()

    suspend fun createRepository() {
        boatRepository = getBoatAPI()
    }

    fun getBoatList(): List<Boat> {
        return boatRepository
    }


}