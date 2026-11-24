package com.example.taoyuangutter.map

import com.example.taoyuangutter.api.GeoFeatureCollection
import com.example.taoyuangutter.api.GutterApiService
import com.example.taoyuangutter.api.GutterRepository
import com.example.taoyuangutter.api.ScopeSearchFilters
import com.example.taoyuangutter.api.ScopeSearchResponse
import java.lang.reflect.Proxy
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class ScopeViewportLoaderQueryTest {
    @Test
    fun activeFilterQueryDoesNotRequireMapBoundsAndPassesNullBoundsToApi() = runBlocking {
        var capturedMethod: String? = null
        var capturedArgs: Array<out Any?>? = null
        val api = Proxy.newProxyInstance(
            GutterApiService::class.java.classLoader,
            arrayOf(GutterApiService::class.java)
        ) { _, method, args ->
            capturedMethod = method.name
            capturedArgs = args
            Response.success(ScopeSearchResponse(true, null, GeoFeatureCollection("FeatureCollection", emptyList()), null))
        } as GutterApiService
        val loader = ScopeViewportLoader(GutterRepository(api)) { null }
        val filters = ScopeSearchFilters(spiNum = "TY-001")

        val result = loader.load("test-token", filters)

        assertTrue(result is com.example.taoyuangutter.api.ApiResult.Success)
        assertEquals("getScopeSearch", capturedMethod)
        assertNull(capturedArgs!![0])
        assertNull(capturedArgs!![1])
        assertNull(capturedArgs!![2])
        assertNull(capturedArgs!![3])
        assertEquals(filters.toQueryMap(), capturedArgs!![4])
        assertEquals("Bearer test-token", capturedArgs!![5])
    }

    @Test
    fun unfilteredQueryStillRequiresVisibleBounds() = runBlocking {
        var apiCalled = false
        val api = Proxy.newProxyInstance(
            GutterApiService::class.java.classLoader,
            arrayOf(GutterApiService::class.java)
        ) { _, _, _ ->
            apiCalled = true
            Response.success(ScopeSearchResponse(true, null, GeoFeatureCollection("FeatureCollection", emptyList()), null))
        } as GutterApiService
        val loader = ScopeViewportLoader(GutterRepository(api)) { null }

        val result = loader.load("test-token", ScopeSearchFilters.EMPTY)

        assertTrue(result is com.example.taoyuangutter.api.ApiResult.Error)
        assertEquals(false, apiCalled)
    }
}
