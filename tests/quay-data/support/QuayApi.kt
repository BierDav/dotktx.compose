/** The two calls of core/api that the data module makes. The real client is generated and has tests of its own. */
package quay.api

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.request.post
import io.ktor.client.request.put
import quay.api.generated.models.PutProfileSettingsInputBody
import quay.api.generated.models.UploadSyncInputBody

class Answer(val status: Int) { val success: Boolean get() = status in 200..299 }

class QuayApiClient(private val baseUrl: String, private val token: suspend () -> String?, engine: HttpClientEngine) {
    private val client = HttpClient(engine)
    val sync = Sync()
    val auth = Auth()

    inner class Sync {
        suspend fun uploadSyncTransaction(body: UploadSyncInputBody): Answer {
            check(body.operations.isNotEmpty() && token() != null)
            return Answer(client.post("$baseUrl/sync").status.value)
        }
    }

    inner class Auth {
        suspend fun putProfileSettings(body: PutProfileSettingsInputBody): Answer = Answer(client.put("$baseUrl/${body.enabled}").status.value)
    }

    fun close() = client.close()
}
