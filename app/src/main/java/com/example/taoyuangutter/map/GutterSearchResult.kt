package com.example.taoyuangutter.map

import com.example.taoyuangutter.api.GeoFeature

data class GutterSearchResult(
    val sourceIndex: Int,
    val spiNum: String,
    val spiState: Int?,
    val canInspect: Boolean,
    val inspectUnavailableReason: String? = null
) {
    val stateLabel: String get() = GutterSearchOptions.stateLabel(spiState)
}

object GutterSearchResultMapper {
    const val INSPECT_UNAVAILABLE_REASON = "缺少可用的地圖線段，無法檢視"

    fun fromFeatures(features: List<GeoFeature>): List<GutterSearchResult> =
        features.mapIndexedNotNull { index, feature ->
            val spiNum = feature.properties?.spiNum?.trim()?.takeIf(String::isNotEmpty)
                ?: return@mapIndexedNotNull null
            val canInspect = ScopeFeatureGeometry.isDrawable(feature)
            GutterSearchResult(
                sourceIndex = index,
                spiNum = spiNum,
                spiState = feature.properties?.spiState,
                canInspect = canInspect,
                inspectUnavailableReason = if (canInspect) null else INSPECT_UNAVAILABLE_REASON
            )
        }
}
