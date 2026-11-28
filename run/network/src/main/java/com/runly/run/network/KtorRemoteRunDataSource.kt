package com.runly.run.network

import android.os.Build
import androidx.annotation.RequiresApi
import com.runly.core.data.network.constructRoute
import com.runly.core.data.network.delete
import com.runly.core.data.network.get
import com.runly.core.data.network.safeCall
import com.runly.core.domain.run.RemoteRunDataSource
import com.runly.core.domain.run.Run
import com.runly.core.domain.utils.DataError
import com.runly.core.domain.utils.EmptyDataResult
import com.runly.core.domain.utils.Result
import com.runly.core.domain.utils.map
import com.runly.run.network.mappers.toCreateRunRequest
import com.runly.run.network.mappers.toRun
import com.runly.run.network.models.RunDto
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.serialization.json.Json

class KtorRemoteRunDataSource(
    private val httpClient: HttpClient

) : RemoteRunDataSource {
    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getRuns(): Result<List<Run>, DataError.Network> {
        return httpClient.get<List<RunDto>>(
            route = "/runs",
        ).map { runDtos ->
            runDtos.map { it.toRun() }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun postRun(
        run: Run,
        mapPicture: ByteArray
    ): Result<Run, DataError.Network> {
        val createRunRequestJson = Json.encodeToString(run.toCreateRunRequest())
        val result = safeCall<RunDto> {
            httpClient.submitFormWithBinaryData(
                url = constructRoute("/run"),
                formData = formData {
                    append("MAP_PICTURE", mapPicture, Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=mappicture.jpg")
                    })
                    append("RUN_DATA", createRunRequestJson, Headers.build {
                        append(HttpHeaders.ContentType, "text/plain")
                        append(HttpHeaders.ContentDisposition, "form-data; name=\"RUN_DATA\"")
                    })
                }
            )
        }
        return result.map {
            it.toRun()
        }
    }

    override suspend fun deleteRun(runId: String): EmptyDataResult<DataError.Network> {
        return httpClient.delete(
            route = "/run",
            queryParameters = mapOf(
                "id" to runId
            )
        )
    }
}