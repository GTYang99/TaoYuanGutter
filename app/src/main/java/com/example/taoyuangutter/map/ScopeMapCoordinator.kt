package com.example.taoyuangutter.map

import com.example.taoyuangutter.api.ApiResult
import com.example.taoyuangutter.api.GeoFeature
import com.example.taoyuangutter.api.ScopeSearchFilters
import com.example.taoyuangutter.api.isAuthExpired
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class ScopeMapCoordinator(
    private val loadViewport: suspend (String, ScopeSearchFilters) -> ApiResult<ScopeViewportLoader.ScopeLoadResult>,
    private val drawFeatures: (List<GeoFeature>, Int) -> Unit,
    private val savedGroupIdProvider: () -> Int,
    private val isTokenCurrent: (String) -> Boolean = { true }
) {
    data class Config(
        val isOfflineMode: Boolean,
        val isBlocked: Boolean,
        val token: String?,
        val showFeedback: Boolean,
        val filters: ScopeSearchFilters = ScopeSearchFilters.EMPTY,
        val preserveEmptyResults: Boolean = false,
        val isFilterOperation: Boolean = false,
        val updateSearchResults: Boolean = false
    )

    data class Hooks(
        val onBeforeDraw: (Long) -> Unit,
        val onLoadingStarted: (Long) -> Unit,
        val onLoadingFinished: (Long) -> Unit,
        val onLoadingFailed: (Long, String) -> Unit,
        val onSilentError: (Long, String) -> Unit,
        val onAuthExpired: (Long, String) -> Unit = { _, _ -> },
        val onResultsCommitted: (Long, List<GeoFeature>, Boolean) -> Unit = { _, _, _ -> },
        val onEmptySearchResult: (Long) -> Unit = {},
        val onFilterRequestFailed: (Long, String) -> Unit = { _, _ -> }
    )

    private var lastLoadTime = 0L
    private var isFeedbackPending = false
    private var nextExecutionId = 0L
    private var latestExecutionId = 0L
    private var latestFeedbackExecutionId = 0L

    fun loadDebounced(
        scope: CoroutineScope,
        config: Config,
        hooks: Hooks,
        debounceMs: Long
    ): Long? {
        if (config.isOfflineMode || config.isBlocked || config.token.isNullOrBlank()) return null
        val now = System.currentTimeMillis()
        if (now - lastLoadTime < debounceMs) return null
        lastLoadTime = now
        return load(scope, config, hooks)
    }

    fun load(
        scope: CoroutineScope,
        config: Config,
        hooks: Hooks
    ): Long? {
        if (config.isOfflineMode || config.isBlocked) return null
        val token = config.token ?: return null

        val executionId = ++nextExecutionId
        latestExecutionId = executionId
        if (config.showFeedback) {
            val shouldNotifyStart = !isFeedbackPending
            isFeedbackPending = true
            latestFeedbackExecutionId = executionId
            if (shouldNotifyStart) {
                hooks.onLoadingStarted(executionId)
            }
        } else if (isFeedbackPending) {
            // A newer silent viewport request supersedes the visible request, so it must
            // own the pending indicator's completion callback as well.
            latestFeedbackExecutionId = executionId
        }

        scope.launch {
            when (val result = loadViewport(token, config.filters)) {
                is ApiResult.Success -> {
                    if (executionId != latestExecutionId) return@launch
                    if (!isCurrentToken(token)) {
                        finishFeedbackIfPending(executionId, hooks)
                        return@launch
                    }
                    val isEmptyResult = result.data.features.isEmpty()
                    val shouldNotifyEmpty = config.isFilterOperation || config.filters.hasAnyFilters()
                    if (result.data.features.isEmpty() && config.preserveEmptyResults) {
                        if (shouldNotifyEmpty) hooks.onEmptySearchResult(executionId)
                    } else {
                        hooks.onBeforeDraw(executionId)
                        drawFeatures(result.data.features, savedGroupIdProvider())
                        hooks.onResultsCommitted(
                            executionId,
                            result.data.features,
                            config.updateSearchResults
                        )
                        if (isEmptyResult && shouldNotifyEmpty) hooks.onEmptySearchResult(executionId)
                    }
                    if (isFeedbackPending && latestFeedbackExecutionId == executionId) {
                        isFeedbackPending = false
                        latestFeedbackExecutionId = 0L
                        hooks.onLoadingFinished(executionId)
                    }
                }
                is ApiResult.Error -> {
                    if (executionId != latestExecutionId) return@launch
                    if (!isCurrentToken(token)) {
                        finishFeedbackIfPending(executionId, hooks)
                        return@launch
                    }
                    if (result.isAuthExpired()) {
                        hooks.onAuthExpired(executionId, result.message)
                        return@launch
                    }
                    if (config.isFilterOperation || config.filters.hasAnyFilters()) {
                        hooks.onFilterRequestFailed(executionId, result.message)
                    }
                    if (isFeedbackPending && latestFeedbackExecutionId == executionId) {
                        isFeedbackPending = false
                        latestFeedbackExecutionId = 0L
                        hooks.onLoadingFailed(executionId, result.message)
                    } else {
                        hooks.onSilentError(executionId, result.message)
                    }
                }
            }
        }
        return executionId
    }

    private fun isCurrentToken(token: String): Boolean =
        runCatching { isTokenCurrent(token) }.getOrDefault(false)

    private fun finishFeedbackIfPending(executionId: Long, hooks: Hooks) {
        if (isFeedbackPending && latestFeedbackExecutionId == executionId) {
            isFeedbackPending = false
            latestFeedbackExecutionId = 0L
            hooks.onLoadingFinished(executionId)
        }
    }
}
