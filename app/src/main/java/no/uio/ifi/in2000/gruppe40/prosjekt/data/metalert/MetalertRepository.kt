package no.uio.ifi.in2000.gruppe40.prosjekt.data.metalert


class MetalertRepository(private val api: MetalertAPI) {
    suspend fun fetchWarning(domain: String): Result<MetalertResponse> {
        return try {
            val response = api.getMetalerts(domain = domain)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}