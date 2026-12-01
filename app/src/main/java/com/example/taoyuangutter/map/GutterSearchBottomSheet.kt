package com.example.taoyuangutter.map

import android.app.DatePickerDialog
import android.content.DialogInterface
import android.graphics.Rect
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.TouchDelegate
import android.view.View
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.taoyuangutter.R
import com.example.taoyuangutter.api.ScopeSearchFilters
import com.example.taoyuangutter.databinding.SheetGutterSearchBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class GutterSearchBottomSheet : BottomSheetDialogFragment() {
    interface Host {
        fun currentDraftFilters(): ScopeSearchFilters
        fun currentSearchResults(): List<GutterSearchResult>
        fun isSearchActive(): Boolean
        fun isSearchLoading(): Boolean
        fun onDraftFiltersChanged(filters: ScopeSearchFilters)
        fun currentDistrictNames(): Set<String> = GutterSearchOptions.districtNamesForCodes(currentDraftFilters().townCodes)
        fun onDistrictNamesChanged(names: Set<String>): Long = 0L
        fun restoreDistrictNames(names: Set<String>, expectedRevision: Long) = Unit
        fun onSearchRequested(filters: ScopeSearchFilters)
        fun onClearRequested()
        fun onResultInspectRequested(spiNum: String)
    }

    private var _binding: SheetGutterSearchBinding? = null
    private val binding get() = _binding!!
    private var draft = ScopeSearchFilters.EMPTY
    private lateinit var resultAdapter: GutterSearchResultAdapter
    private var conditionsExpanded = true
    private var resultsExpanded = false

    override fun getTheme(): Int = R.style.TransparentBottomSheetDialog

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SheetGutterSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val host = host() ?: return
        draft = host.currentDraftFilters().normalized()
        resultAdapter = GutterSearchResultAdapter(host::onResultInspectRequested)
        binding.rvResults.layoutManager = LinearLayoutManager(requireContext())
        binding.rvResults.adapter = resultAdapter
        binding.btnClose.setOnClickListener { dismissAllowingStateLoss() }
        binding.conditionsHeader.setOnClickListener {
            val expand = !conditionsExpanded
            setConditionsExpanded(expand)
            if (expand) setResultsExpanded(false)
        }
        binding.resultsHeader.setOnClickListener {
            val expand = !resultsExpanded
            setResultsExpanded(expand)
            if (expand) setConditionsExpanded(false)
        }
        binding.btnGutterSearchClear.setOnClickListener {
            draft = ScopeSearchFilters.EMPTY
            buildConditionFields()
            host.onClearRequested()
            renderDraftFilters(host.currentDraftFilters())
        }
        binding.btnGutterSearchSearch.setOnClickListener {
            draft = draft.normalized()
            publishDraft()
            setConditionsExpanded(false)
            setResultsExpanded(true)
            host.onSearchRequested(draft)
        }
        buildConditionFields()
        setConditionsExpanded(!host.isSearchActive())
        setResultsExpanded(host.isSearchActive())
        renderSearchState(host.currentSearchResults(), host.isSearchLoading(), host.isSearchActive())
    }

    override fun onStart() {
        super.onStart()
        isCancelable = true
        (dialog as? BottomSheetDialog)?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)?.let { sheet ->
            sheet.layoutParams = sheet.layoutParams.apply { height = ViewGroup.LayoutParams.MATCH_PARENT }
            sheet.requestLayout()
            BottomSheetBehavior.from(sheet).apply {
                isFitToContents = false
                halfExpandedRatio = ACTIVE_RESULTS_HALF_EXPANDED_RATIO
                isDraggable = true
                skipCollapsed = false
                state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
    }

    override fun onDestroyView() {
        binding.rvResults.adapter = null
        super.onDestroyView()
        _binding = null
    }

    fun renderSearchState(
        results: List<GutterSearchResult>,
        isLoading: Boolean,
        isSearchActive: Boolean
    ) {
        val currentBinding = _binding ?: return
        if (!::resultAdapter.isInitialized) return
        resultAdapter.submitList(results)
        currentBinding.tvResultsEmpty.visibility = if (results.isEmpty()) View.VISIBLE else View.GONE
        currentBinding.rvResults.visibility = if (results.isEmpty()) View.GONE else View.VISIBLE
        currentBinding.tvResultsHeader.text = getString(R.string.gutter_search_results, results.size)
        currentBinding.btnGutterSearchSearch.isEnabled = !isLoading
        currentBinding.btnGutterSearchClear.isEnabled = !isLoading
        currentBinding.btnGutterSearchSearch.text = getString(
            if (isLoading) R.string.gutter_search_loading else R.string.gutter_search_search
        )
        if (isSearchActive && !resultsExpanded && isLoading) setResultsExpanded(true)
    }

    fun renderDraftFilters(filters: ScopeSearchFilters) {
        if (_binding == null) return
        draft = filters.copy(
            townCodes = GutterSearchOptions.districtCodesForNames(host()?.currentDistrictNames().orEmpty())
        ).normalized()
        buildConditionFields()
    }

    private fun buildConditionFields() {
        val fields = binding.llConditionFields
        fields.removeAllViews()
        addTextField(
            label = getString(R.string.gutter_search_spi_number),
            value = draft.spiNum,
            hint = getString(R.string.input_hint)
        ) { draft = draft.copy(spiNum = it); publishDraft() }
        addTextField(
            label = getString(R.string.gutter_search_xy_number),
            value = draft.xyNum,
            hint = getString(R.string.input_hint)
        ) { draft = draft.copy(xyNum = it); publishDraft() }
        addDateField()
        addMultiChoiceField(getString(R.string.gutter_search_status), GutterSearchOptions.states, draft.spiStates) {
            draft = draft.copy(spiStates = it); publishDraft(); rebuildChoiceFields()
        }
        addMultiChoiceField(getString(R.string.gutter_search_type), GutterSearchOptions.types, draft.spiTypes) {
            draft = draft.copy(spiTypes = it); publishDraft(); rebuildChoiceFields()
        }
        addMultiChoiceField(getString(R.string.gutter_search_district), GutterSearchOptions.districts, draft.townCodes) {
            draft = draft.copy(townCodes = it); publishDraft(); rebuildChoiceFields()
        }
        addMultiChoiceField(getString(R.string.gutter_search_urban_planning), GutterSearchOptions.urbanPlanningAreas, draft.urbanPlanningCodes) {
            draft = draft.copy(urbanPlanningCodes = it); publishDraft(); rebuildChoiceFields()
        }
        addMultiChoiceField(getString(R.string.gutter_search_material), GutterSearchOptions.materials, draft.materialTypes) {
            draft = draft.copy(materialTypes = it); publishDraft(); rebuildChoiceFields()
        }
        addSingleChoiceField(getString(R.string.gutter_search_silt), GutterSearchOptions.silt, draft.isSilt) {
            draft = draft.copy(isSilt = it); publishDraft(); rebuildChoiceFields()
        }
        addSingleChoiceField(getString(R.string.gutter_search_broken), GutterSearchOptions.isBroken, draft.isBroken) {
            draft = draft.copy(isBroken = it); publishDraft(); rebuildChoiceFields()
        }
        addSingleChoiceField(getString(R.string.gutter_search_hanging), GutterSearchOptions.hanging, draft.isHanging) {
            draft = draft.copy(isHanging = it); publishDraft(); rebuildChoiceFields()
        }
    }

    private fun rebuildChoiceFields() {
        val scrollY = binding.scrollConditions.scrollY
        buildConditionFields()
        binding.scrollConditions.post { binding.scrollConditions.scrollTo(0, scrollY) }
    }

    private fun addTextField(label: String, value: String, hint: String, onChanged: (String) -> Unit) {
        val context = requireContext()
        val title = TextView(context).apply {
            text = label
            textSize = 13f
            setTextColor(context.getColor(R.color.textColorSecondary))
            layoutParams = verticalLayoutParams(top = 4, bottom = 2)
        }
        binding.llConditionFields.addView(title)

        val inputLayout = TextInputLayout(requireContext()).apply {
            boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
            setBoxBackgroundColor(android.graphics.Color.WHITE)
            setBoxCornerRadii(0f, 0f, 0f, 0f)
            isHintEnabled = false
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(40),
                Gravity.CENTER_VERTICAL
            )
        }
        val editText = TextInputEditText(inputLayout.context).apply {
            setText(value)
            this.hint = hint
            setSingleLine(true)
            textSize = 14f
            includeFontPadding = false
            gravity = Gravity.CENTER_VERTICAL
            setPaddingRelative(dp(12), 0, dp(12), 0)
            minHeight = 0
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_DONE
        }
        inputLayout.addView(
            editText,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        )
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = onChanged(s?.toString().orEmpty())
            override fun afterTextChanged(s: Editable?) = Unit
        })
        val touchTarget = FrameLayout(context).apply {
            minimumHeight = dp(48)
            layoutParams = verticalLayoutParams(bottom = 8)
            addView(inputLayout)
            post {
                touchDelegate = TouchDelegate(Rect(0, 0, width, height), inputLayout)
            }
        }
        binding.llConditionFields.addView(touchTarget)
    }

    private fun addDateField() {
        val context = requireContext()
        val label = TextView(context).apply {
            text = "${getString(R.string.gutter_search_start_date)}／${getString(R.string.gutter_search_end_date)}"
            textSize = 13f
            setTextColor(context.getColor(R.color.textColorSecondary))
            layoutParams = verticalLayoutParams(top = 4, bottom = 4)
        }
        binding.llConditionFields.addView(label)
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = verticalLayoutParams(bottom = 4)
        }
        val start = outlinedButton(dateLabel(getString(R.string.gutter_search_start_date), draft.startDate)).apply {
            layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(6) }
            setOnClickListener { pickDate(isStartDate = true) }
        }
        val end = outlinedButton(dateLabel(getString(R.string.gutter_search_end_date), draft.endDate)).apply {
            layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginStart = dp(6) }
            setOnClickListener { pickDate(isStartDate = false) }
        }
        row.addView(start)
        row.addView(end)
        binding.llConditionFields.addView(row)
    }

    private fun dateLabel(label: String, date: LocalDate?): String =
        if (date == null) label else "$label：${GutterSearchDateLabelFormatter.format(date)}"

    private fun pickDate(isStartDate: Boolean) {
        val initial = (if (isStartDate) draft.startDate else draft.endDate)
            ?: LocalDate.now(TAIWAN_ZONE)
        DatePickerDialog(
            requireContext(),
            R.style.ThemeOverlay_TaoYuanGutter_DatePicker,
            { _, year, month, day ->
                val selected = LocalDate.of(year, month + 1, day)
                val behavior = sheetBehavior()
                val previousState = behavior?.state
                draft = if (isStartDate) draft.copy(startDate = selected) else draft.copy(endDate = selected)
                draft = draft.normalized()
                publishDraft()
                rebuildChoiceFields()
                if (previousState != null && (
                        previousState == BottomSheetBehavior.STATE_EXPANDED ||
                            previousState == BottomSheetBehavior.STATE_HALF_EXPANDED
                        )
                ) {
                    binding.root.post { behavior?.state = previousState }
                }
            },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth
        ).show()
    }

    private fun addMultiChoiceField(
        label: String,
        options: List<GutterSearchOption>,
        selectedCodes: List<String>,
        onSelected: (List<String>) -> Unit
    ) {
        addChoiceButton(label, GutterSearchOptions.summary(selectedCodes, options)) {
            showMultiChoiceDialog(label, options, selectedCodes, onSelected)
        }
    }

    private fun addSingleChoiceField(
        label: String,
        options: List<GutterSearchOption>,
        selectedCode: String?,
        onSelected: (String?) -> Unit
    ) {
        val selectedLabel = options.firstOrNull { it.code == selectedCode }?.label ?: getString(R.string.gutter_search_unlimited)
        addChoiceButton(label, selectedLabel) {
            val labels = listOf(getString(R.string.gutter_search_unlimited)) + options.map { it.label }
            val selectedIndex = options.indexOfFirst { it.code == selectedCode }.let { if (it < 0) 0 else it + 1 }
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(label)
                .setSingleChoiceItems(labels.toTypedArray(), selectedIndex) { dialog, which ->
                    onSelected(if (which == 0) null else options[which - 1].code)
                    dialog.dismiss()
                }
                .setNegativeButton(R.string.gutter_search_cancel, null)
                .show()
        }
    }

    private fun addChoiceButton(label: String, value: String, onClick: () -> Unit) {
        val context = requireContext()
        val title = TextView(context).apply {
            text = label
            textSize = 13f
            setTextColor(context.getColor(R.color.textColorSecondary))
            layoutParams = verticalLayoutParams(top = 4, bottom = 2)
        }
        val button = outlinedButton(value).apply {
            gravity = android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            contentDescription = "$label：$value"
            setOnClickListener { onClick() }
            layoutParams = verticalLayoutParams(bottom = 6)
        }
        binding.llConditionFields.addView(title)
        binding.llConditionFields.addView(button)
    }

    private fun showMultiChoiceDialog(
        label: String,
        options: List<GutterSearchOption>,
        selectedCodes: List<String>,
        onSelected: (List<String>) -> Unit
    ) {
        val selected = selectedCodes.toMutableSet()
        val isDistrictSelector = options === GutterSearchOptions.districts
        val openingDistricts = host()?.currentDistrictNames().orEmpty()
        var districtRevision = -1L
        var confirmed = false
        var allToggleUsed = false
        val checked = BooleanArray(options.size) { options[it].code in selected }
        val allSelected = { selected.size == options.size }
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(label)
            .setMultiChoiceItems(options.map { it.label }.toTypedArray(), checked) { _, which, isChecked ->
                checked[which] = isChecked
                if (isChecked) selected += options[which].code else selected -= options[which].code
                if (isDistrictSelector) {
                    draft = draft.copy(townCodes = options.map { it.code }.filter { it in selected })
                    districtRevision = host()?.onDistrictNamesChanged(GutterSearchOptions.districtNamesForCodes(selected)) ?: districtRevision
                }
                val alert = dialogOrNull
                alert?.getButton(DialogInterface.BUTTON_NEUTRAL)?.text = getString(
                    if (allSelected()) R.string.gutter_search_deselect_all else R.string.gutter_search_all
                )
            }
            .setPositiveButton(R.string.gutter_search_confirm) { _, _ ->
                confirmed = true
                onSelected(options.map { it.code }.filter { it in selected })
            }
            .setNegativeButton(R.string.gutter_search_cancel, null)
            .setNeutralButton(
                if (allSelected()) R.string.gutter_search_deselect_all else R.string.gutter_search_all,
                null
            )
            .create()
        dialogOrNull = dialog
        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_NEUTRAL).setOnClickListener {
                allToggleUsed = true
                if (allSelected()) selected.clear() else selected.addAll(options.map { it.code })
                if (isDistrictSelector) {
                    draft = draft.copy(townCodes = options.map { it.code }.filter { it in selected })
                    districtRevision = host()?.onDistrictNamesChanged(GutterSearchOptions.districtNamesForCodes(selected)) ?: districtRevision
                }
                dialog.listView.clearChoices()
                options.indices.forEach { index ->
                    val isChecked = options[index].code in selected
                    checked[index] = isChecked
                    dialog.listView.setItemChecked(index, isChecked)
                }
                dialog.listView.invalidateViews()
                dialog.getButton(DialogInterface.BUTTON_NEUTRAL).text = getString(
                    if (allSelected()) R.string.gutter_search_deselect_all else R.string.gutter_search_all
                )
            }
        }
        dialog.setOnDismissListener {
            if (isDistrictSelector && !confirmed && !allToggleUsed) {
                val currentHost = host()
                currentHost?.restoreDistrictNames(openingDistricts, districtRevision)
                val currentDistricts = currentHost?.currentDistrictNames() ?: openingDistricts
                draft = draft.copy(townCodes = GutterSearchOptions.districtCodesForNames(currentDistricts))
                rebuildChoiceFields()
            } else if (isDistrictSelector) {
                draft = draft.copy(townCodes = GutterSearchOptions.districtCodesForNames(host()?.currentDistrictNames().orEmpty()))
                rebuildChoiceFields()
            }
        }
        dialog.show()
    }

    private var dialogOrNull: androidx.appcompat.app.AlertDialog? = null

    internal fun visibleChoiceCheckedCountForTesting(): Int? = dialogOrNull?.listView?.checkedItemCount

    private fun outlinedButton(text: String): MaterialButton =
        MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            this.text = text
            isAllCaps = false
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            minHeight = dp(48)
            insetTop = 0
            insetBottom = 0
        }

    private fun sheetBehavior(): BottomSheetBehavior<View>? {
        val sheet = (dialog as? BottomSheetDialog)
            ?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            ?: return null
        return BottomSheetBehavior.from(sheet)
    }

    private fun verticalLayoutParams(top: Int = 0, bottom: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(top)
            bottomMargin = dp(bottom)
        }

    private fun setConditionsExpanded(expanded: Boolean) {
        conditionsExpanded = expanded
        binding.conditionsContent.visibility = if (expanded) View.VISIBLE else View.GONE
        binding.ivConditionsToggle.setImageResource(
            if (expanded) R.drawable.ic_section_collapse else R.drawable.ic_section_expand
        )
        binding.conditionsHeader.contentDescription = getString(
            if (expanded) R.string.gutter_search_collapse_conditions else R.string.gutter_search_expand_conditions
        )
        updateSectionWeight(binding.conditionsSection, expanded)
    }

    private fun setResultsExpanded(expanded: Boolean) {
        resultsExpanded = expanded
        binding.resultsContent.visibility = if (expanded) View.VISIBLE else View.GONE
        binding.ivResultsToggle.setImageResource(
            if (expanded) R.drawable.ic_section_collapse else R.drawable.ic_section_expand
        )
        binding.resultsHeader.contentDescription = getString(
            if (expanded) R.string.gutter_search_collapse_results else R.string.gutter_search_expand_results
        )
        updateSectionWeight(binding.resultsSection, expanded)
    }

    private fun updateSectionWeight(section: View, expanded: Boolean) {
        val params = section.layoutParams as? LinearLayout.LayoutParams ?: return
        params.height = if (expanded) 0 else ViewGroup.LayoutParams.WRAP_CONTENT
        params.weight = if (expanded) 1f else 0f
        section.layoutParams = params
    }

    private fun publishDraft() {
        host()?.onDraftFiltersChanged(draft)
    }

    private fun host(): Host? = parentFragment as? Host

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val TAG = "GutterSearchBottomSheet"
        private const val ACTIVE_RESULTS_HALF_EXPANDED_RATIO = 0.82f
        private val TAIWAN_ZONE: ZoneId = ZoneId.of("Asia/Taipei")
    }
}

internal object GutterSearchDateLabelFormatter {
    private val formatter = DateTimeFormatter.ofPattern("uuuu/MM/dd", Locale.ROOT)

    fun format(date: LocalDate): String = formatter.format(date)
}
