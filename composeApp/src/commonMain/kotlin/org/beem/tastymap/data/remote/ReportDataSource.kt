package org.beem.tastymap.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import org.beem.tastymap.core.network.AuthHttpClientManager
import org.beem.tastymap.data.model.report.CreateReportRequest

class ReportDataSource(private val authHttpClientManager: AuthHttpClientManager) {
    private val client: HttpClient
        get() = authHttpClientManager.getClient()

    suspend fun addReport(request: CreateReportRequest){
        client.post("api/reports"){
            setBody(request)
        }
    }
}