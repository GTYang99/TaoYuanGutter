package com.example.taoyuangutter.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.taoyuangutter.MainShellActivity
import com.example.taoyuangutter.api.ScopeSearchFilters
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GutterSearchBottomSheetCrashUiTest {
    @After
    fun clearFragmentFactory() {
        MainShellActivity.fragmentFactoryForTests = null
    }

    @Test
    fun openingSheetBuildsConditionTextFields() {
        MainShellActivity.fragmentFactoryForTests = { TestSearchSheetHostFragment() }
        val scenario = ActivityScenario.launch(MainShellActivity::class.java)
        try {
            scenario.onActivity { activity ->
                val host = activity.supportFragmentManager.fragments
                    .filterIsInstance<TestSearchSheetHostFragment>()
                    .single()
                host.openSearchSheet()
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val host = activity.supportFragmentManager.fragments
                    .filterIsInstance<TestSearchSheetHostFragment>()
                    .single()
                assertNotNull(
                    "The search sheet should finish creating its condition fields",
                    host.childFragmentManager.findFragmentByTag(SEARCH_SHEET_TAG)?.view
                )
            }
        } finally {
            scenario.close()
        }
    }

    private class TestSearchSheetHostFragment : Fragment(), GutterSearchBottomSheet.Host {
        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View = FrameLayout(requireContext())

        fun openSearchSheet() {
            GutterSearchBottomSheet().show(childFragmentManager, SEARCH_SHEET_TAG)
        }

        override fun currentDraftFilters() = ScopeSearchFilters.EMPTY
        override fun currentSearchResults() = emptyList<GutterSearchResult>()
        override fun isSearchActive() = false
        override fun isSearchLoading() = false
        override fun onDraftFiltersChanged(filters: ScopeSearchFilters) = Unit
        override fun onSearchRequested(filters: ScopeSearchFilters) = Unit
        override fun onClearRequested() = Unit
        override fun onResultInspectRequested(spiNum: String) = Unit
    }

    private companion object {
        const val SEARCH_SHEET_TAG = "gutter-search-crash-regression"
    }
}
