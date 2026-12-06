package org.beem.tastymap.data.repository
import org.beem.tastymap.core.network.ResultWrapper
import org.beem.tastymap.core.network.safeApiCall
import org.beem.tastymap.data.model.report.CreateReportRequest
import org.beem.tastymap.data.remote.ReportDataSource

class ReportRepository(
    private val remoteDataSource: ReportDataSource
) {
    suspend fun createReport(request: CreateReportRequest): ResultWrapper<Unit> {
        val request = CreateReportRequest(
            targetId = request.targetId,
            targetType = request.targetType,
            reason = request.reason,
            description = request.description
        )
        return safeApiCall {
            remoteDataSource.addReport(request)
        }

    }
}