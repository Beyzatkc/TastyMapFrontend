package org.beem.tastymap.ui.detailsheet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.beem.tastymap.core.local.UserManager
import org.beem.tastymap.core.network.ResultWrapper
import org.beem.tastymap.core.paging.TastyPagingController
import org.beem.tastymap.core.paging.TastyPagingState
import org.beem.tastymap.core.util.PlaceOpenStatus
import org.beem.tastymap.core.util.calculateTodayStatus
import org.beem.tastymap.core.util.log.AppLogger
import org.beem.tastymap.data.model.ai.summary.AiSummaryStatus
import org.beem.tastymap.data.model.visit.VisitRequest
import org.beem.tastymap.data.repository.VisitRepository
import org.beem.tastymap.place.model.review.ReviewItem
import org.beem.tastymap.place.repository.PlaceRepository
import org.beem.tastymap.place.state.PlaceDetailsUiState
import org.beem.tastymap.place.state.RestaurantDetailIntent
import org.beem.tastymap.place.util.RatingCalculator
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.ai_summary_timeout_error
import kotlin.time.Duration.Companion.milliseconds

class RestaurantDetailScreenModel(
    private val repository: PlaceRepository,
    private val visitRepository: VisitRepository,
    private val userManager: UserManager
) : ViewModel() {

    private val _reviewsPagingState = MutableStateFlow(TastyPagingState<ReviewItem>())
    val reviewsPagingState: StateFlow<TastyPagingState<ReviewItem>> = _reviewsPagingState.asStateFlow()

    private val _detailsUiState = MutableStateFlow(PlaceDetailsUiState())
    val detailsUiState: StateFlow<PlaceDetailsUiState> = _detailsUiState.asStateFlow()

    private val _event = Channel<RestaurantDetailEvent>(Channel.BUFFERED)
    val event = _event.receiveAsFlow()

    private var currentPlaceId: String? = null
    private var currentVisitId: Long? = null
    private var visitObserveJob: Job? = null
    private var pagingController: TastyPagingController<ReviewItem, Long>? = null
    private var collectJob: Job? = null
    private var aiSummaryJob: Job? = null

    init {
        initializeUser()
    }

    fun handleIntent(intent: RestaurantDetailIntent) {
        when (intent) {
            is RestaurantDetailIntent.QuickScoreChanged -> {
                _detailsUiState.update { it.copy(quickScore = intent.score) }
            }
            is RestaurantDetailIntent.OpenAddReview -> {
                _detailsUiState.update {
                    it.copy(quickScore = intent.initialScore, isAddReviewOpen = true)
                }
            }
            is RestaurantDetailIntent.DismissAddReview -> {
                _detailsUiState.update {
                    it.copy(quickScore = 0.0, isAddReviewOpen = false)
                }
            }
            is RestaurantDetailIntent.RetryDetails -> {
                currentPlaceId?.let { loadPlaceDetails(it, forceRefresh = true) }
            }
            is RestaurantDetailIntent.LoadMoreReviews -> {
                loadMoreReviews()
            }
            is RestaurantDetailIntent.DismissMainSheet -> {
                resetState()
                _event.trySend(RestaurantDetailEvent.DismissMainSheet)
            }
            is RestaurantDetailIntent.RetryAiSummary -> {
                currentPlaceId?.let { loadAiSummary(it) }
            }

            // 1. OLUŞTURULDU
            is RestaurantDetailIntent.ReviewCreatedLocally -> {
                _detailsUiState.update { state ->
                    val (newRating, newCount) = RatingCalculator.onReviewAdded(
                        currentRating = state.details?.tastyMapRating ?: 0.0,
                        currentCount = state.details?.tastyMapReviewCount ?: 0,
                        newScore = intent.review.rating
                    )

                    val updatedStats = RatingCalculator.onStatsAdded(
                        currentStats = state.details?.stats,
                        newRating = intent.review.rating,
                        newScores = intent.review.scores
                    )

                    state.copy(
                        isAddReviewOpen = false,
                        quickScore = intent.review.rating,
                        details = state.details?.copy(
                            userReview = intent.userSummary,
                            tastyMapRating = newRating,
                            tastyMapReviewCount = newCount,
                            stats = updatedStats
                        )
                    )
                }
                _reviewsPagingState.update { paging ->
                    paging.copy(items = listOf(intent.review) + paging.items)
                }
            }

            // 2. GÜNCELLENDİ
            is RestaurantDetailIntent.ReviewUpdatedLocally -> {
                _detailsUiState.update { state ->
                    val oldScore = state.details?.userReview?.rating ?: intent.review.rating
                    val oldScores = state.details?.userReview?.scores ?: emptyList()

                    val updatedRating = RatingCalculator.onReviewUpdated(
                        currentRating = state.details?.tastyMapRating ?: 0.0,
                        currentCount = state.details?.tastyMapReviewCount ?: 1,
                        oldScore = oldScore,
                        newScore = intent.review.rating
                    )

                    val updatedStats = RatingCalculator.onStatsUpdated(
                        currentStats = state.details?.stats,
                        oldRating = oldScore,
                        newRating = intent.review.rating,
                        oldScores = oldScores,
                        newScores = intent.review.scores
                    )

                    state.copy(
                        isAddReviewOpen = false,
                        quickScore = intent.review.rating,
                        details = state.details?.copy(
                            userReview = intent.userSummary,
                            tastyMapRating = updatedRating,
                            stats = updatedStats
                        )
                    )
                }
                _reviewsPagingState.update { paging ->
                    val updatedList = paging.items.map { item ->
                        if (item.id == intent.review.id) intent.review else item
                    }
                    paging.copy(items = updatedList)
                }
            }

            // 3. SİLİNDİ
            is RestaurantDetailIntent.ReviewDeletedLocally -> {
                _detailsUiState.update { state ->
                    val userReviewScores = state.details?.userReview?.scores ?: emptyList()

                    val (newRating, newCount) = RatingCalculator.onReviewDeleted(
                        currentRating = state.details?.tastyMapRating ?: 0.0,
                        currentCount = state.details?.tastyMapReviewCount ?: 0,
                        deletedScore = intent.deletedScore
                    )

                    val updatedStats = RatingCalculator.onStatsDeleted(
                        currentStats = state.details?.stats,
                        deletedRating = intent.deletedScore,
                        deletedScores = userReviewScores
                    )

                    state.copy(
                        isAddReviewOpen = false,
                        quickScore = 0.0,
                        details = state.details?.copy(
                            userReview = null,
                            tastyMapRating = newRating,
                            tastyMapReviewCount = newCount,
                            stats = updatedStats
                        )
                    )
                }
                _reviewsPagingState.update { paging ->
                    paging.copy(items = paging.items.filterNot { it.id == intent.reviewId })
                }
            }

            RestaurantDetailIntent.LoadNextReviews -> {
                loadMoreReviews()
            }
            RestaurantDetailIntent.StartDirections -> {
                resetState()
                _event.trySend(RestaurantDetailEvent.StartDirections)
            }
            RestaurantDetailIntent.ToggleVisited -> {
                toggleVisitedClick()
            }
        }
    }

    fun loadPlaceData(placeId: String, forceRefresh: Boolean = false) {
        if (currentPlaceId != placeId) {
            collectJob?.cancel()
            aiSummaryJob?.cancel()
            pagingController?.reset()
            pagingController = null
            _reviewsPagingState.value = TastyPagingState()
        }
        currentPlaceId = placeId
        observeVisitStatus(placeId)
        loadPlaceDetails(placeId, forceRefresh)
        loadAiSummary(placeId)
    }


    fun loadPlaceDetails(placeId: String, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _detailsUiState.update { state ->
                state.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }
            when (val details = repository.fetchPlaceDetails(placeId, forceRefresh)) {
                is ResultWrapper.Error -> {
                    _detailsUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = details.message
                        )
                    }
                }
                is ResultWrapper.Success -> {
                    AppLogger.d("PLACE_ADDRESS", "${details.data.name}: ${details.data.address}")
                    val (resolvedIsOpen, resolvedClosingTime) = resolveOpenState(
                        details.data.openingHours?.weekdayText
                    )
                    _detailsUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            details = details.data,
                            isOpen = resolvedIsOpen,
                            closingTime = resolvedClosingTime
                        )
                    }
                    loadReviewsForPlace(placeId)
                }
            }
        }
    }

    private fun loadAiSummary(placeId: String) {
        aiSummaryJob?.cancel()
        aiSummaryJob = viewModelScope.launch {
            _detailsUiState.update {
                it.copy(
                    isAiSummaryLoading = true,
                    aiSummaryText = null,
                    aiSummaryError = null
                )
            }

            val maxAttempts = 24
            val pollDelayMs = 2500L

            repeat(maxAttempts) { attempt ->
                when (val result = repository.getPlaceAiSummary(placeId)) {
                    is ResultWrapper.Success -> {
                        when (result.data.status) {
                            AiSummaryStatus.READY -> {
                                _detailsUiState.update {
                                    it.copy(
                                        isAiSummaryLoading = false,
                                        aiSummaryText = result.data.summaryText,
                                        aiSummaryError = null
                                    )
                                }
                                return@launch
                            }
                            AiSummaryStatus.INSUFFICIENT_DATA -> {
                                _detailsUiState.update {
                                    it.copy(
                                        isAiSummaryLoading = false,
                                        aiSummaryText = null,
                                        aiSummaryError = null
                                    )
                                }
                                return@launch
                            }
                            AiSummaryStatus.PROCESSING -> {
                                val timeoutMsg = getString(Res.string.ai_summary_timeout_error)
                                if (attempt < maxAttempts - 1) {
                                    delay(pollDelayMs)
                                } else {
                                    _detailsUiState.update {
                                        it.copy(
                                            isAiSummaryLoading = false,
                                            aiSummaryError = timeoutMsg
                                        )
                                    }
                                }
                            }
                        }
                    }
                    is ResultWrapper.Error -> {
                        _detailsUiState.update {
                            it.copy(
                                isAiSummaryLoading = false,
                                aiSummaryText = null,
                                aiSummaryError = result.message
                            )
                        }
                        return@launch
                    }
                }
            }
        }
    }

    private fun initializeUser() {
        viewModelScope.launch {
            val sessionValue = userManager.userSession.value
            val fullName = "${sessionValue?.name} ${sessionValue?.surname}".trim()
            val userProfile = sessionValue?.profile

            _detailsUiState.update { state ->
                state.copy(
                    nameAndSurname = if (fullName.isNotEmpty()) fullName else "Kullanıcı",
                    userProfile = userProfile
                )
            }
        }
    }

    private fun observeVisitStatus(placeId: String) {
        visitObserveJob?.cancel()
        visitObserveJob = viewModelScope.launch {
            visitRepository.observeVisitByPlaceId(placeId).collect { visit ->
                currentVisitId = visit?.visitId
                _detailsUiState.update { state ->
                    state.copy(isVisited = visit != null)
                }
            }
        }
    }

    fun loadReviewsForPlace(placeId: String) {
        if (currentPlaceId == placeId && pagingController != null) return

        currentPlaceId = placeId
        collectJob?.cancel()
        pagingController?.reset()
        _reviewsPagingState.value = TastyPagingState()

        pagingController = TastyPagingController(
            pageSize = 5,
            scope = viewModelScope,
            itemKeySelector = { it.id },
            fetchPage = { page, pageSize ->
                when (val response = repository.loadReviews(placeId, page, pageSize)) {
                    is ResultWrapper.Success -> {
                        response.data.data?.reviewList.orEmpty()
                    }
                    is ResultWrapper.Error -> {
                        throw Exception(response.message)
                    }
                }
            }
        )

        collectJob = viewModelScope.launch {
            pagingController?.state?.collect { newState ->
                _reviewsPagingState.value = newState
            }
        }
        pagingController?.loadNextPage()
    }

    fun loadMoreReviews() {
        pagingController?.loadNextPage()
    }

    private fun resolveOpenState(
        weekdayText: List<String>?,
        fallbackOpenNow: Boolean? = null
    ): Pair<Boolean?, String?> {
        val hoursList = weekdayText.orEmpty()
        if (hoursList.isEmpty()) return fallbackOpenNow to null

        val (status, todayHoursText) = hoursList.calculateTodayStatus()
        val isOpen: Boolean? = when (status) {
            PlaceOpenStatus.OPEN -> true
            PlaceOpenStatus.CLOSED -> false
            else -> fallbackOpenNow
        }

        val closingTime = if (isOpen == true && !todayHoursText.isNullOrBlank()) {
            val lower = todayHoursText.lowercase()
            val isOpen24Hours = lower.contains("24 saat açık") || lower.contains("open 24 hours")
            if (isOpen24Hours) {
                null
            } else {
                todayHoursText
                    .split('-', '–', '—')
                    .map { it.trim() }
                    .getOrNull(1)
                    ?.takeIf { it.isNotBlank() }
            }
        } else {
            null
        }

        return isOpen to closingTime
    }


    private fun toggleVisitedClick() {
        val state = _detailsUiState.value

        if (state.isTogglingVisited) return

        viewModelScope.launch {
            _detailsUiState.update { it.copy(isTogglingVisited = true) }

            val visitIdToDelete = currentVisitId

            if (state.isVisited && visitIdToDelete != null) {
                when (val result = visitRepository.deleteVisit(visitIdToDelete)) {
                    is ResultWrapper.Success -> {
                        currentVisitId = null
                        _detailsUiState.update {
                            it.copy(isTogglingVisited = false, isVisited = false)
                        }
                    }
                    is ResultWrapper.Error -> {
                        _detailsUiState.update { it.copy(isTogglingVisited = false) }
                        result.message.let { message ->
                            _event.send(RestaurantDetailEvent.ShowToast(message))
                        }
                    }
                }
            } else {
                val details = state.details
                val lat = details?.geometry?.location?.lat
                val lng = details?.geometry?.location?.lng

                if (details == null || lat == null || lng == null) {
                    _detailsUiState.update { it.copy(isTogglingVisited = false) }
                    return@launch
                }

                val request = VisitRequest(
                    placeId = details.placeId,
                    placeName = details.name,
                    categories = details.types.takeIf { it.isNotEmpty() }?.joinToString(", "),
                    city = details.address?.city,
                    district = details.address?.district,
                    neighbourhood = details.address?.neighborhood,
                    formattedAddress = details.formattedAddress,
                    latitude = lat,
                    longitude = lng,
                    tastyMapRating = details.tastyMapRating,
                    googleRating = details.googleRating,
                    isWantToPost = false
                )

                when (val result = visitRepository.addVisit(request)) {
                    is ResultWrapper.Success -> {
                        currentVisitId = result.data.visitId
                        _detailsUiState.update {
                            it.copy(isTogglingVisited = false, isVisited = true)
                        }
                    }
                    is ResultWrapper.Error -> {
                        _detailsUiState.update { it.copy(isTogglingVisited = false) }
                        result.message.let { message ->
                            _event.send(RestaurantDetailEvent.ShowToast(message))
                        }
                    }
                }
            }
        }
    }

    fun cancelAiSummaryPolling(){
        aiSummaryJob?.cancel()
    }

    fun resetState() {
        currentPlaceId = null
        currentVisitId = null
        visitObserveJob?.cancel()
        collectJob?.cancel()
        aiSummaryJob?.cancel()
        pagingController?.reset()
        pagingController = null
        _reviewsPagingState.value = TastyPagingState()
        _detailsUiState.value = PlaceDetailsUiState()
        initializeUser()
    }
}