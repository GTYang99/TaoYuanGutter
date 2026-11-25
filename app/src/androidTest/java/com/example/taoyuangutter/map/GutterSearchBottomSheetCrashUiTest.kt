package com.example.taoyuangutter.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.taoyuangutter.MainShellActivity
import com.example.taoyuangutter.R
import com.example.taoyuangutter.api.ScopeSearchFilters
import com.google.android.material.bottomsheet.BottomSheetBehavior
import org.junit.After
import org.junit.Assert.assertEquals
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
                findHost(activity).openSearchSheet()
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val host = findHost(activity)
                assertNotNull(
                    "The search sheet should finish creating its condition fields",
                    host.searchSheet()?.view
                )
            }
        } finally {
            scenario.close()
        }
    }

    @Test
    fun submittingAndCompletingSearchKeepsExpandedSheetHeight() {
        MainShellActivity.fragmentFactoryForTests = { TestSearchSheetHostFragment() }
        val scenario = ActivityScenario.launch(MainShellActivity::class.java)
        try {
            scenario.onActivity { activity ->
                findHost(activity).openSearchSheet()
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            onView(withId(R.id.btnGutterSearchSearch)).perform(click())
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val sheet = findHost(activity).searchSheet()
                assertNotNull("The search sheet should remain open", sheet)
                sheet!!.renderSearchState(emptyList(), isLoading = false, isSearchActive = true)
                assertEquals(
                    "Submitting/completing search must not shrink an expanded sheet",
                    BottomSheetBehavior.STATE_EXPANDED,
                    sheetBehavior(sheet).state
                )
            }
        } finally {
            scenario.close()
        }
    }

    @Test
    fun reopeningActiveSearchStartsHalfExpanded() {
        MainShellActivity.fragmentFactoryForTests = {
            TestSearchSheetHostFragment().apply { searchActive = true }
        }
        val scenario = ActivityScenario.launch(MainShellActivity::class.java)
        try {
            scenario.onActivity { activity ->
                findHost(activity).openSearchSheet()
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val sheet = findHost(activity).searchSheet()
                assertNotNull("The active result sheet should be open", sheet)
                assertEquals(
                    "Reopening active search should preserve its partial-height default",
                    BottomSheetBehavior.STATE_HALF_EXPANDED,
                    sheetBehavior(sheet!!).state
                )
            }
        } finally {
            scenario.close()
        }
    }

    private fun findHost(activity: MainShellActivity): TestSearchSheetHostFragment =
        activity.supportFragmentManager.fragments
            .filterIsInstance<TestSearchSheetHostFragment>()
            .single()

    private fun sheetBehavior(sheet: GutterSearchBottomSheet): BottomSheetBehavior<FrameLayout> {
        val bottomSheet = sheet.dialog
            ?.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
        assertNotNull("The bottom sheet view should exist", bottomSheet)
        return BottomSheetBehavior.from(bottomSheet!!)
    }

    private class TestSearchSheetHostFragment : Fragment(), GutterSearchBottomSheet.Host {
        var searchActive = false

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View = FrameLayout(requireContext())

        fun openSearchSheet() {
            GutterSearchBottomSheet().show(childFragmentManager, SEARCH_SHEET_TAG)
        }

        fun searchSheet(): GutterSearchBottomSheet? =
            childFragmentManager.findFragmentByTag(SEARCH_SHEET_TAG) as? GutterSearchBottomSheet

        override fun currentDraftFilters() = ScopeSearchFilters(spiNum = "TEST-1124")
        override fun currentSearchResults() = emptyList<GutterSearchResult>()
        override fun isSearchActive() = searchActive
        override fun isSearchLoading() = false
        override fun onDraftFiltersChanged(filters: ScopeSearchFilters) = Unit
        override fun onSearchRequested(filters: ScopeSearchFilters) {
            searchActive = filters.hasAnyFilters()
        }
        override fun onClearRequested() = Unit
        override fun onResultInspectRequested(spiNum: String) = Unit
    }

    private companion object {
        const val SEARCH_SHEET_TAG = "gutter-search-crash-regression"
    }
}
