package com.runly.core.domain.run

import com.runly.core.domain.utils.DataError
import com.runly.core.domain.utils.EmptyDataResult
import com.runly.core.domain.utils.Result

interface RemoteRunDataSource {
    suspend fun getRuns(): Result<List<Run>, DataError.Network>
    suspend fun postRun(run: Run, mapPicture: ByteArray): Result<Run, DataError.Network>
    suspend fun deleteRun(runId: String): EmptyDataResult<DataError.Network>
}