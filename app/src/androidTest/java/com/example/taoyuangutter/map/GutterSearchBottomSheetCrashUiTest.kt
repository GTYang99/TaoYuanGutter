package com.example.taoyuangutter.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.taoyuangutter.MainShellActivity
import com.example.taoyuangutter.R
import com.example.taoyuangutter.api.ScopeSearchFilters
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.button.MaterialButton
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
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
            onView(withId(R.id.btnGutterSearchSearch)).inRoot(isDialog()).perform(click())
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
    fun reopeningActiveSearchStartsFullyExpanded() {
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
                    "Reopening active search should start fully expanded",
                    BottomSheetBehavior.STATE_EXPANDED,
                    sheetBehavior(sheet!!).state
                )
            }
        } finally {
            scenario.close()
        }
    }

    @Test
    fun expandingOneSectionCollapsesTheOther() {
        MainShellActivity.fragmentFactoryForTests = { TestSearchSheetHostFragment().apply { searchActive = true } }
        val scenario = ActivityScenario.launch(MainShellActivity::class.java)
        try {
            scenario.onActivity { findHost(it).openSearchSheet() }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val sheet = findHost(activity).searchSheet()!!
                assertFalse(sheet.requireView().findViewById<View>(R.id.conditionsContent).isShown)
                assertTrue(sheet.requireView().findViewById<View>(R.id.resultsContent).isShown)
            }
            scenario.onActivity { activity ->
                val sheet = findHost(activity).searchSheet()!!
                sheet.requireView().findViewById<View>(R.id.conditionsHeader).performClick()
                assertTrue(sheet.requireView().findViewById<View>(R.id.conditionsContent).isShown)
                assertFalse(sheet.requireView().findViewById<View>(R.id.resultsContent).isShown)
            }
            scenario.onActivity { activity ->
                val sheet = findHost(activity).searchSheet()!!
                sheet.requireView().findViewById<View>(R.id.resultsHeader).performClick()
                assertFalse(sheet.requireView().findViewById<View>(R.id.conditionsContent).isShown)
                assertTrue(sheet.requireView().findViewById<View>(R.id.resultsContent).isShown)
            }
        } finally {
            scenario.close()
        }
    }

    @Test
    fun deselectAllPersistsWhenDistrictDialogClosesWithBack() {
        MainShellActivity.fragmentFactoryForTests = { TestSearchSheetHostFragment().apply { selectAllDistricts() } }
        val scenario = ActivityScenario.launch(MainShellActivity::class.java)
        try {
            scenario.onActivity { findHost(it).openSearchSheet() }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val sheet = findHost(activity).searchSheet()!!
                val fields = sheet.requireView().findViewById<android.widget.LinearLayout>(R.id.llConditionFields)
                val districtButton = (0 until fields.childCount)
                    .map { fields.getChildAt(it) }
                    .filterIsInstance<com.google.android.material.button.MaterialButton>()
                    .first { it.contentDescription.toString().startsWith(activity.getString(R.string.gutter_search_district)) }
                districtButton.performClick()
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            onView(withText(R.string.gutter_search_deselect_all)).inRoot(isDialog()).perform(click())
            scenario.onActivity { activity ->
                val host = findHost(activity)
                assertTrue("The shared selection should clear immediately", host.districtNames.isEmpty())
                assertEquals("The dialog must immediately clear every district check", 0,
                    host.searchSheet()!!.visibleChoiceCheckedCountForTesting())
            }
            pressBack()
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                assertTrue("Explicit deselect-all should persist after Back", findHost(activity).districtNames.isEmpty())
            }
        } finally {
            scenario.close()
        }
    }

    @Test
    fun ordinaryDistrictEditStillRollsBackWhenDialogIsCanceled() {
        MainShellActivity.fragmentFactoryForTests = { TestSearchSheetHostFragment().apply { selectAllDistricts() } }
        val scenario = ActivityScenario.launch(MainShellActivity::class.java)
        try {
            scenario.onActivity { activity ->
                val sheetHost = findHost(activity)
                sheetHost.openSearchSheet()
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val sheet = findHost(activity).searchSheet()!!
                val fields = sheet.requireView().findViewById<android.widget.LinearLayout>(R.id.llConditionFields)
                val districtButton = (0 until fields.childCount)
                    .map { fields.getChildAt(it) }
                    .filterIsInstance<com.google.android.material.button.MaterialButton>()
                    .first { it.contentDescription.toString().startsWith(activity.getString(R.string.gutter_search_district)) }
                districtButton.performClick()
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            onView(withText("桃園區")).inRoot(isDialog()).perform(click())
            onView(withText(R.string.gutter_search_cancel)).inRoot(isDialog()).perform(click())
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                assertEquals(
                    GutterSearchOptions.districts.mapTo(linkedSetOf()) { it.label },
                    findHost(activity).districtNames
                )
            }
        } finally {
            scenario.close()
        }
    }

    @Test
    fun staleDistrictDialogDismissalKeepsNewerExternalSelectionVisible() {
        val newerSelection = setOf("中壢區")
        MainShellActivity.fragmentFactoryForTests = {
            TestSearchSheetHostFragment().apply { selectAllDistricts() }
        }
        val scenario = ActivityScenario.launch(MainShellActivity::class.java)
        try {
            scenario.onActivity { findHost(it).openSearchSheet() }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                openDistrictSelector(
                    findHost(activity).searchSheet()!!,
                    activity.getString(R.string.gutter_search_district)
                )
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()

            // Ordinary live edit advances the dialog's revision; a later external selection advances it again.
            onView(withText("桃園區")).inRoot(isDialog()).perform(click())
            scenario.onActivity { activity -> findHost(activity).onDistrictNamesChanged(newerSelection) }
            onView(withText(R.string.gutter_search_cancel)).inRoot(isDialog()).perform(click())
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()

            scenario.onActivity { activity ->
                val host = findHost(activity)
                val sheet = host.searchSheet()!!
                assertEquals("The newer external selection remains canonical", newerSelection, host.districtNames)
                val fields = sheet.requireView().findViewById<android.widget.LinearLayout>(R.id.llConditionFields)
                assertTrue(
                    "The sheet summary must reflect the newer selection",
                    fields.findChoiceButton(activity.getString(R.string.gutter_search_district))
                        .contentDescription.toString().contains("中壢區")
                )
                openDistrictSelector(sheet, activity.getString(R.string.gutter_search_district))
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val sheet = findHost(activity).searchSheet()!!
                assertEquals("The next district dialog must use the newer selection", 1,
                    sheet.visibleChoiceCheckedCountForTesting())
            }
        } finally {
            scenario.close()
        }
    }

    @Test
    fun clearWhenDistrictsAlreadyAllSelectedRebindsAllSelectionAndClearsDraft() {
        assertClearRebindsFinalState(selectAllInitially = true)
    }

    @Test
    fun clearFromPartialSelectionRebindsFinalStateAndDropsOldCriteria() {
        assertClearRebindsFinalState(selectAllInitially = false)
    }

    private fun assertClearRebindsFinalState(selectAllInitially: Boolean) {
        MainShellActivity.fragmentFactoryForTests = {
            TestSearchSheetHostFragment().apply {
                if (selectAllInitially) selectAllDistricts() else selectOneDistrict()
            }
        }
        val scenario = ActivityScenario.launch(MainShellActivity::class.java)
        try {
            scenario.onActivity { findHost(it).openSearchSheet() }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            onView(withId(R.id.btnGutterSearchClear)).inRoot(isDialog()).perform(click())
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()

            scenario.onActivity { activity ->
                val host = findHost(activity)
                val sheet = host.searchSheet()!!
                assertEquals("Clear should restore every district", GutterSearchOptions.districts
                    .mapTo(linkedSetOf()) { it.label }, host.districtNames)
                assertEquals("Clear should issue one unfiltered reload", 1, host.clearRequestCount)
                assertEquals(ScopeSearchFilters.EMPTY, host.lastClearRequestFilters)
                assertEquals(ScopeSearchFilters.EMPTY, host.currentDraftFilters().copy(townCodes = emptyList()))
                val inputs = findTextInputs(sheet.requireView())
                assertTrue("Clear should empty visible text criteria", inputs.all { it.text.isNullOrEmpty() })
                openDistrictSelector(sheet, activity.getString(R.string.gutter_search_district))
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                assertEquals("The open selector should show all 13 districts checked", 13,
                    findHost(activity).searchSheet()!!.visibleChoiceCheckedCountForTesting())
            }
        } finally {
            scenario.close()
        }
    }

    private fun openDistrictSelector(sheet: GutterSearchBottomSheet, districtLabel: String) {
        val fields = sheet.requireView().findViewById<android.widget.LinearLayout>(R.id.llConditionFields)
        fields.findChoiceButton(districtLabel).performClick()
    }

    private fun findTextInputs(view: View): List<android.widget.EditText> {
        if (view is android.widget.EditText) return listOf(view)
        if (view !is ViewGroup) return emptyList()
        return (0 until view.childCount).flatMap { findTextInputs(view.getChildAt(it)) }
    }

    private fun android.widget.LinearLayout.findChoiceButton(label: String): MaterialButton =
        (0 until childCount).map { getChildAt(it) }
            .filterIsInstance<MaterialButton>()
            .first { it.contentDescription.toString().startsWith(label) }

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

    class TestSearchSheetHostFragment : Fragment(), GutterSearchBottomSheet.Host {
        var searchActive = false
        var districtNames: Set<String> = emptySet()
        private var districtRevision = 0L
        private var draftFilters = ScopeSearchFilters(spiNum = "TEST-1124")
        var clearRequestCount = 0
            private set
        var lastClearRequestFilters: ScopeSearchFilters? = null
            private set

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

        override fun currentSearchResults() = emptyList<GutterSearchResult>()
        override fun isSearchActive() = searchActive
        override fun isSearchLoading() = false
        override fun onDraftFiltersChanged(filters: ScopeSearchFilters) = Unit
        override fun currentDraftFilters(): ScopeSearchFilters = draftFilters.copy(
            townCodes = GutterSearchOptions.districtCodesForNames(districtNames)
        )
        override fun currentDistrictNames() = districtNames
        override fun onDistrictNamesChanged(names: Set<String>): Long {
            if (names != districtNames) {
                districtRevision++
                districtNames = names
                draftFilters = draftFilters.copy(townCodes = GutterSearchOptions.districtCodesForNames(names))
                searchSheet()?.renderDraftFilters(currentDraftFilters())
            }
            return districtRevision
        }
        override fun restoreDistrictNames(names: Set<String>, expectedRevision: Long) {
            if (expectedRevision >= 0L && districtRevision == expectedRevision) onDistrictNamesChanged(names)
        }
        override fun onSearchRequested(filters: ScopeSearchFilters) {
            searchActive = filters.hasAnyFilters()
        }
        override fun onClearRequested() {
            onDistrictNamesChanged(GutterSearchOptions.districts.mapTo(linkedSetOf()) { it.label })
            draftFilters = ScopeSearchFilters.EMPTY
            clearRequestCount++
            lastClearRequestFilters = ScopeSearchFilters.EMPTY
        }
        override fun onResultInspectRequested(spiNum: String) = Unit

        fun selectAllDistricts() {
            districtNames = GutterSearchOptions.districts.mapTo(linkedSetOf()) { it.label }
        }

        fun selectOneDistrict() {
            districtNames = setOf(GutterSearchOptions.districts.first().label)
        }
    }

    private companion object {
        const val SEARCH_SHEET_TAG = "gutter-search-crash-regression"
    }
}
