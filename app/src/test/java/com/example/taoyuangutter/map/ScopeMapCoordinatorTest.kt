package com.example.taoyuangutter.map

import com.example.taoyuangutter.api.ApiResult
import com.example.taoyuangutter.api.GeoFeature
import com.example.taoyuangutter.api.GeoGeometry
import com.example.taoyuangutter.api.GeoProperties
import com.example.taoyuangutter.api.ScopeSearchFilters
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test

class ScopeMapCoordinatorTest {
    @Test
    fun blockedDebounceDoesNotConsumeWindow() = runBlocking {
        val loadCompleted = CompletableDeferred<Unit>()
        var loadCount = 0
        val coordinator = buildCoordinator(
            loader = {
                loadCount += 1
                loadCompleted.complete(Unit)
                ApiResult.Success(ScopeViewportLoader.ScopeLoadResult(emptyList()))
            }
        )
        val hooks = noopHooks()
        val config = ScopeMapCoordinator.Config(
            isOfflineMode = false,
            isBlocked = true,
            token = "token",
            showFeedback = false
        )

        assertEquals(null, coordinator.loadDebounced(this, config, hooks, 10_000L))
        assertEquals(0, loadCount)

        val allowed = coordinator.loadDebounced(
            this,
            config.copy(isBlocked = false),
            hooks,
            10_000L
        )
        assertNotNull(allowed)
        loadCompleted.await()
        assertEquals(1, loadCount)
    }

    @Test
    fun staleResponseDoesNotRedrawLatestViewport() = runBlocking {
        val firstGate = CompletableDeferred<Unit>()
        val drawCompleted = CompletableDeferred<Unit>()
        val drawCalls = mutableListOf<List<GeoFeature>>()
        var loadCount = 0
        val featureA = feature("A")
        val featureB = feature("B")

        val coordinator = buildCoordinator(
            loader = {
                loadCount += 1
                when (loadCount) {
                    1 -> {
                        firstGate.await()
                        ApiResult.Success(ScopeViewportLoader.ScopeLoadResult(listOf(featureA)))
                    }
                    else -> ApiResult.Success(ScopeViewportLoader.ScopeLoadResult(listOf(featureB)))
                }
            },
            drawFeatures = { features, _ ->
                drawCalls += features
                drawCompleted.complete(Unit)
            }
        )
        val hooks = noopHooks()
        val config = ScopeMapCoordinator.Config(
            isOfflineMode = false,
            isBlocked = false,
            token = "token",
            showFeedback = false
        )

        coordinator.load(this, config, hooks)
        coordinator.load(this, config, hooks)
        firstGate.complete(Unit)
        drawCompleted.await()

        assertEquals(2, loadCount)
        assertEquals(1, drawCalls.size)
        assertEquals(listOf(featureB), drawCalls.single())
    }

    @Test
    fun latestVisibleRequestKeepsLoadingStateBoundToNewestExecution() = runBlocking {
        val firstGate = CompletableDeferred<Unit>()
        val drawCompleted = CompletableDeferred<Unit>()
        var loadCount = 0
        var loadingStarted = 0
        var loadingFinished = 0
        val featureA = feature("A")
        val featureB = feature("B")
        val coordinator = buildCoordinator(
            loader = {
                loadCount += 1
                when (loadCount) {
                    1 -> {
                        firstGate.await()
                        ApiResult.Success(ScopeViewportLoader.ScopeLoadResult(listOf(featureA)))
                    }
                    else -> ApiResult.Success(ScopeViewportLoader.ScopeLoadResult(listOf(featureB)))
                }
            },
            drawFeatures = { _, _ ->
                drawCompleted.complete(Unit)
            }
        )
        val hooks = ScopeMapCoordinator.Hooks(
            onBeforeDraw = { _ -> },
            onLoadingStarted = { loadingStarted += 1 },
            onLoadingFinished = { loadingFinished += 1 },
            onLoadingFailed = { _, _ -> },
            onSilentError = { _, _ -> }
        )
        val config = ScopeMapCoordinator.Config(
            isOfflineMode = false,
            isBlocked = false,
            token = "token",
            showFeedback = true
        )

        coordinator.load(this, config, hooks)
        coordinator.load(this, config, hooks)
        firstGate.complete(Unit)
        drawCompleted.await()

        assertEquals(2, loadCount)
        assertEquals(1, loadingStarted)
        assertEquals(1, loadingFinished)
    }

    @Test
    fun authExpiredErrorRoutesThroughDedicatedHook() = runBlocking {
        val authExpired = CompletableDeferred<String>()
        val loadingFailed = CompletableDeferred<Unit>()
        val coordinator = buildCoordinator(
            loader = {
                ApiResult.Error(
                    message = "尚未登入，請重新登入",
                    code = 401
                )
            }
        )
        val hooks = ScopeMapCoordinator.Hooks(
            onBeforeDraw = { _ -> },
            onLoadingStarted = { _ -> },
            onLoadingFinished = { _ -> },
            onLoadingFailed = { _, _ -> loadingFailed.complete(Unit) },
            onSilentError = { _, _ -> },
            onAuthExpired = { _, message -> authExpired.complete(message) }
        )
        val config = ScopeMapCoordinator.Config(
            isOfflineMode = false,
            isBlocked = false,
            token = "token",
            showFeedback = false
        )

        coordinator.load(this, config, hooks)
        assertEquals("尚未登入，請重新登入", authExpired.await())
        assertFalse(loadingFailed.isCompleted)
    }

    @Test
    fun failedScopeSearchDoesNotInvokeReplacementCallback() = runBlocking {
        val loadingFailed = CompletableDeferred<String>()
        var drawCallCount = 0
        val coordinator = buildCoordinator(
            loader = {
                ApiResult.Error(
                    message = "server error",
                    code = 500
                )
            },
            drawFeatures = { _, _ ->
                drawCallCount += 1
            }
        )
        val hooks = ScopeMapCoordinator.Hooks(
            onBeforeDraw = { _ -> },
            onLoadingStarted = { _ -> },
            onLoadingFinished = { _ -> },
            onLoadingFailed = { _, message -> loadingFailed.complete(message) },
            onSilentError = { _, _ -> }
        )
        val config = ScopeMapCoordinator.Config(
            isOfflineMode = false,
            isBlocked = false,
            token = "token",
            showFeedback = true
        )

        coordinator.load(this, config, hooks)

        assertEquals("server error", loadingFailed.await())
        assertEquals(0, drawCallCount)
    }

    @Test
    fun emptyFilteredResponsePreservesMapAndReportsEmptyResult() = runBlocking {
        val emptyResultPreserved = CompletableDeferred<Unit>()
        var receivedFilters: ScopeSearchFilters? = null
        var drawCallCount = 0
        val coordinator = ScopeMapCoordinator(
            loadViewport = { _, filters ->
                receivedFilters = filters
                ApiResult.Success(ScopeViewportLoader.ScopeLoadResult(emptyList()))
            },
            drawFeatures = { _, _ -> drawCallCount += 1 },
            savedGroupIdProvider = { 7 }
        )
        val filters = ScopeSearchFilters(spiNum = "TY-001")
        val hooks = ScopeMapCoordinator.Hooks(
            onBeforeDraw = { _ -> },
            onLoadingStarted = { _ -> },
            onLoadingFinished = { _ -> emptyResultPreserved.complete(Unit) },
            onLoadingFailed = { _, _ -> },
            onSilentError = { _, _ -> },
            onEmptySearchResult = { emptyResultPreserved.complete(Unit) }
        )

        coordinator.load(
            this,
            ScopeMapCoordinator.Config(
                isOfflineMode = false,
                isBlocked = false,
                token = "token",
                showFeedback = true,
                filters = filters,
                preserveEmptyResults = true
            ),
            hooks
        )
        emptyResultPreserved.await()

        assertEquals(filters, receivedFilters)
        assertEquals(0, drawCallCount)
    }

    @Test
    fun firstEmptyFilteredResponseClearsScopeAndReportsEmptyResult() = runBlocking {
        val emptyResultReported = CompletableDeferred<Unit>()
        val drawnFeatures = CompletableDeferred<List<GeoFeature>>()
        val coordinator = buildCoordinator(
            loader = { ApiResult.Success(ScopeViewportLoader.ScopeLoadResult(emptyList())) },
            drawFeatures = { features, _ -> drawnFeatures.complete(features) }
        )
        val hooks = ScopeMapCoordinator.Hooks(
            onBeforeDraw = { _ -> },
            onLoadingStarted = { _ -> },
            onLoadingFinished = { _ -> },
            onLoadingFailed = { _, _ -> },
            onSilentError = { _, _ -> },
            onEmptySearchResult = { emptyResultReported.complete(Unit) }
        )

        coordinator.load(
            this,
            ScopeMapCoordinator.Config(
                isOfflineMode = false,
                isBlocked = false,
                token = "token",
                showFeedback = true,
                filters = ScopeSearchFilters(spiNum = "TY-001"),
                isFilterOperation = true,
                updateSearchResults = true
            ),
            hooks
        )

        assertEquals(emptyList<GeoFeature>(), drawnFeatures.await())
        emptyResultReported.await()
    }

    @Test
    fun responseFromExpiredFilterSessionDoesNotCommitAndFinishesLoading() = runBlocking {
        val loadingFinished = CompletableDeferred<Unit>()
        var drawCallCount = 0
        val coordinator = ScopeMapCoordinator(
            loadViewport = { _, _ ->
                ApiResult.Success(ScopeViewportLoader.ScopeLoadResult(listOf(feature("OLD-SESSION"))))
            },
            drawFeatures = { _, _ -> drawCallCount += 1 },
            savedGroupIdProvider = { 7 },
            isTokenCurrent = { false }
        )
        val hooks = ScopeMapCoordinator.Hooks(
            onBeforeDraw = { _ -> },
            onLoadingStarted = { _ -> },
            onLoadingFinished = { loadingFinished.complete(Unit) },
            onLoadingFailed = { _, _ -> },
            onSilentError = { _, _ -> }
        )

        coordinator.load(
            this,
            ScopeMapCoordinator.Config(
                isOfflineMode = false,
                isBlocked = false,
                token = "expired-token",
                showFeedback = true,
                filters = ScopeSearchFilters(spiNum = "TY-001"),
                isFilterOperation = true
            ),
            hooks
        )

        loadingFinished.await()
        assertEquals(0, drawCallCount)
    }

    @Test
    fun emptyUnfilteredResponseStillClearsTheMap() = runBlocking {
        val drawCompleted = CompletableDeferred<List<GeoFeature>>()
        val coordinator = buildCoordinator(
            loader = { ApiResult.Success(ScopeViewportLoader.ScopeLoadResult(emptyList())) },
            drawFeatures = { features, _ -> drawCompleted.complete(features) }
        )

        coordinator.load(
            this,
            ScopeMapCoordinator.Config(
                isOfflineMode = false,
                isBlocked = false,
                token = "token",
                showFeedback = false
            ),
            noopHooks()
        )

        assertEquals(emptyList<GeoFeature>(), drawCompleted.await())
    }

    private fun buildCoordinator(
        loader: suspend (String) -> ApiResult<ScopeViewportLoader.ScopeLoadResult>,
        drawFeatures: (List<GeoFeature>, Int) -> Unit = { _, _ -> }
    ): ScopeMapCoordinator {
        return ScopeMapCoordinator(
            loadViewport = { token, _ -> loader(token) },
            drawFeatures = drawFeatures,
            savedGroupIdProvider = { 7 }
        )
    }

    private fun noopHooks(): ScopeMapCoordinator.Hooks {
        return ScopeMapCoordinator.Hooks(
            onBeforeDraw = { _ -> },
            onLoadingStarted = { _ -> },
            onLoadingFinished = { _ -> },
            onLoadingFailed = { _, _ -> },
            onSilentError = { _, _ -> }
        )
    }

    private fun feature(spiNum: String): GeoFeature {
        return GeoFeature(
            type = "Feature",
            geometry = GeoGeometry(
                type = "LineString",
                coordinates = listOf(
                    listOf(121.0, 24.9),
                    listOf(121.1, 25.0)
                )
            ),
            properties = GeoProperties(
                spiNum = spiNum,
                groupId = "7",
                spiState = 1
            )
        )
    }
}
