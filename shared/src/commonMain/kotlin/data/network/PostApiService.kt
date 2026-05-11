package data.network

import data.model.Post
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class PostApiService {
    private val client = HttpClient {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            })
        }
        install(Logging) {
            level = LogLevel.BODY
        }
    }

    suspend fun getPosts(page: Int, limit: Int, userId: Int? = null): Result<List<Post>> {
        return try {
            val response = client.get("https://jsonplaceholder.typicode.com/posts") {
                parameter("_page", page)
                parameter("_limit", limit)
                if (userId != null) {
                    parameter("userId", userId)
                }
            }
            Result.success(response.body())
        } catch (e: ClientRequestException) {
            Result.failure(Exception("Erro na requisição: ${e.response.status.value}"))
        } catch (e: ServerResponseException) {
            Result.failure(Exception("Erro no servidor: ${e.response.status.value}"))
        } catch (e: io.ktor.utils.io.errors.IOException) {
            Result.failure(Exception("Sem conexão com a internet."))
        } catch (e: Exception) {
            Result.failure(Exception("Erro inesperado: ${e.message}"))
        }
    }
}
