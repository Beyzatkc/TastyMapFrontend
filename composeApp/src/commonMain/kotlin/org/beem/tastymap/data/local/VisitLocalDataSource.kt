package org.beem.tastymap.data.local

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.beem.tastymap.core.provider.DispatcherProvider
import org.beem.tastymap.data.model.visit.VisitResponse
import org.beem.tastymap.sqldelight.VisitEntity
import org.beem.tastymap.sqldelight.VisitEntityQueries

class VisitLocalDataSource(
    private val queries: VisitEntityQueries,
    private val dispatchers: DispatcherProvider
) {

    fun getVisitsFlow(): Flow<List<VisitResponse>> {
        return queries.getVisits()
            .asFlow()
            .mapToList(dispatchers.io)
            .map { list -> list.map { it.toVisitResponse() } }
            .flowOn(dispatchers.io)
    }

    fun observeVisitByPlaceId(placeId: String): Flow<VisitResponse?> {
        return queries.getVisitByPlaceId(placeId)
            .asFlow()
            .mapToOneOrNull(dispatchers.io)
            .map { entity -> entity?.toVisitResponse() }
            .flowOn(dispatchers.io)
    }

    suspend fun deleteVisit(visitId: Long) = withContext(dispatchers.io) {
        queries.softDeleteVisit(visitId = visitId)
    }

    suspend fun saveVisitLocal(visit: VisitResponse) = withContext(dispatchers.io) {
        queries.insertVisit(
            visitId = visit.visitId,
            placeId = visit.placeId,
            placeName = visit.placeName,
            categories = visit.categories,
            city = visit.city,
            district = visit.district,
            neighbourhood = visit.neighbourhood,
            formattedAddress = visit.formattedAddress,
            latitude = visit.latitude,
            longitude = visit.longitude,
            tastyMapRating = visit.tastyMapRating ?: 0.0,
            googleRating = visit.googleRating ?: 0.0,
            createdAt = visit.createdAt,
            isDelete = 0L,
            formattedAddress = ""
        )
        queries.trimOldVisits()
    }

    private fun VisitEntity.toVisitResponse() = VisitResponse(
        visitId = visitId,
        createdAt = createdAt,
        placeId = placeId,
        placeName = placeName,
        categories = categories,
        city = city,
        district = district,
        neighbourhood = neighbourhood,
        formattedAddress = formattedAddress,
        latitude = latitude,
        longitude = longitude,
        tastyMapRating = tastyMapRating,
        googleRating = googleRating,
    )
}