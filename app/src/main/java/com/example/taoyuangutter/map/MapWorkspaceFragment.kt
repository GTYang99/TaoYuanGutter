package com.example.taoyuangutter.map

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import android.net.Uri
import com.example.taoyuangutter.R
import com.example.taoyuangutter.api.ApiResult
import com.example.taoyuangutter.api.DitchNode
import com.example.taoyuangutter.api.GeoFeature
import com.example.taoyuangutter.api.GutterApiClient
import com.example.taoyuangutter.api.GutterRepository
import com.example.taoyuangutter.api.NoDitchPoint
import com.example.taoyuangutter.api.ScopeSearchFilters
import com.example.taoyuangutter.common.LocationPickEvents
import com.example.taoyuangutter.common.PhotoImgIdTraceDebugger
import com.example.taoyuangutter.common.PhotoUriStore
import com.example.taoyuangutter.common.UploadFailureClassifier
import com.example.taoyuangutter.databinding.ActivityMainBinding
import com.example.taoyuangutter.gutter.AddGutterBottomSheet
import com.example.taoyuangutter.gutter.AddGutterListBottomSheet
import com.example.taoyuangutter.gutter.GutterFormActivity
import com.example.taoyuangutter.gutter.GutterFormContract
import com.example.taoyuangutter.gutter.GutterFormNavigator
import com.example.taoyuangutter.gutter.GutterInspectActivity
import com.example.taoyuangutter.gutter.GutterSheetSessionBinder
import com.example.taoyuangutter.gutter.GutterSessionFlowCoordinator
import com.example.taoyuangutter.gutter.GutterSessionUiCoordinator
import com.example.taoyuangutter.gutter.MultiGutterSessionCoordinator
import com.example.taoyuangutter.gutter.InspectFlowCoordinator
import com.example.taoyuangutter.gutter.PhotoUploadManager
import com.example.taoyuangutter.gutter.PhotoUploadCandidateResolver
import com.example.taoyuangutter.gutter.StoreDitchResponseWaypointMapper
import com.example.taoyuangutter.gutter.Waypoint
import com.example.taoyuangutter.gutter.WaypointType
import com.example.taoyuangutter.login.AuthExpiredHandler
import com.example.taoyuangutter.login.AuthNavigator
import com.example.taoyuangutter.login.LoginActivity
import com.example.taoyuangutter.main.MainBlockingUiController
import com.example.taoyuangutter.main.MAIN_MAP_SCOPE_SEARCH_MIN_ZOOM
import com.example.taoyuangutter.main.MainMapLoadIndicatorController
import com.example.taoyuangutter.main.MainViewModel
import com.example.taoyuangutter.main.MeasureModeUiController
import com.example.taoyuangutter.main.NoDitchModeUiController
import com.example.taoyuangutter.pending.GutterDraftCoordinator
import com.example.taoyuangutter.pending.GutterSessionDraft
import com.example.taoyuangutter.pending.GutterSessionRepository
import com.example.taoyuangutter.pending.PendingDraftSheetNavigator
import com.example.taoyuangutter.pending.WaypointSnapshot
import com.example.taoyuangutter.pending.WORKFLOW_MULTI_GUTTER
import com.example.taoyuangutter.pending.WORKFLOW_LEGACY_SINGLE
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.math.max

class MapWorkspaceFragment : Fragment(),
    OnMapReadyCallback,
    AddGutterBottomSheet.LocationPickerHost,
    LayersBottomSheet.Host,
    AddGutterListBottomSheet.Host,
    GutterSearchBottomSheet.Host {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!
    private val mainViewModel: MainViewModel by activityViewModels()

    private var googleMap: GoogleMap? = null
    private var isOfflineMainMode: Boolean = false
    private var draftSearchFilters: ScopeSearchFilters = ScopeSearchFilters.EMPTY
    private var appliedSearchFilters: ScopeSearchFilters = ScopeSearchFilters.EMPTY
    private var searchResults: List<GutterSearchResult> = emptyList()
    private var searchFeatures: List<GeoFeature> = emptyList()
    private var hasRetainedSearchSnapshot = false
    private var isFilterSearchLoading = false
    private var filterSearchSessionToken: String? = null
    private var hasInitializedFilterSearchSession = false
    private var filterSheet: GutterSearchBottomSheet? = null
    private var districtSelectionRevision: Long = 0L
    private data class PendingFilterRequest(
        val previousAppliedFilters: ScopeSearchFilters,
        val previousDraftFilters: ScopeSearchFilters,
        val isClear: Boolean
    )
    private var pendingFilterRequest: PendingFilterRequest? = null
    private data class PendingSearchInspect(
        val spiNum: String,
        val layerWasVisible: Boolean,
        val previousColor: Int,
        val temporaryLine: Boolean
    )
    private var pendingSearchInspect: PendingSearchInspect? = null
    private var currentSheetBottomInsetPx: Int = 0
    private var lastInspectRouteRefitInsetPx: Int = -1
    private var addGutterBaseBottomMarginPx: Int? = null
    private var pickerBarBaseBottomMarginPx: Int? = null

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationPermissionLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var gutterFormLauncher: ActivityResultLauncher<Intent>
    private lateinit var inspectLauncher: ActivityResultLauncher<Intent>

    private lateinit var mainBlockingUiController: MainBlockingUiController
    private lateinit var mainMapLoadIndicatorController: MainMapLoadIndicatorController
    private lateinit var measureModeUiController: MeasureModeUiController
    private lateinit var noDitchModeUiController: NoDitchModeUiController

    private val gutterRepository = GutterRepository()
    private val photoUploadManager by lazy { PhotoUploadManager(requireContext(), gutterRepository) }
    private val sessionDraftRepository by lazy { GutterSessionRepository(requireContext()) }
    private val draftCoordinator by lazy { GutterDraftCoordinator(requireContext(), sessionDraftRepository) }
    private val pendingDraftSheetNavigator by lazy { PendingDraftSheetNavigator(childFragmentManager) }
    private val gutterSheetSessionBinder = GutterSheetSessionBinder()
    private val gutterSessionFlowCoordinator = GutterSessionFlowCoordinator()
    private val gutterSessionUiCoordinator by lazy {
        GutterSessionUiCoordinator(
            flowCoordinator = gutterSessionFlowCoordinator,
            pendingDraftSheetNavigator = pendingDraftSheetNavigator
        )
    }
    private val multiGutterSessionCoordinator by lazy { MultiGutterSessionCoordinator(sessionDraftRepository) }
    private val authNavigator by lazy { AuthNavigator(requireContext()) }
    private val authExpiredHandler by lazy(LazyThreadSafetyMode.NONE) { AuthExpiredHandler(requireActivity()) }
    private val gutterFormNavigator by lazy { GutterFormNavigator(requireContext()) }
    private val markerIconFactory by lazy { MarkerIconFactory(requireContext()) }
    private val inspectFlowCoordinator by lazy {
        InspectFlowCoordinator(
            context = requireContext(),
            repository = gutterRepository
        )
    }
    private val gutterMapController by lazy {
        GutterMapController(
            mapProvider = { googleMap },
            markerIconProvider = { type, isPending, isVirtual ->
                markerIconFactory.icon(type, isPending, isVirtual)
            },
            polylineColorProvider = { isCurve -> resolveGutterPolylineColor() },
            pendingFlagParser = ::parseLooseBoolean
        )
    }
    private val mapCameraController by lazy {
        MapCameraController(
            context = requireContext(),
            mapProvider = { googleMap }
        )
    }
    private val myLocationController by lazy {
        MyLocationController(
            context = requireContext(),
            fusedLocationClient = fusedLocationClient,
            mapProvider = { googleMap }
        )
    }
    private val inspectMarkerController by lazy {
        InspectMarkerController(
            mapProvider = { googleMap },
            markerIconProvider = { type, isPending, isVirtual ->
                markerIconFactory.icon(type, isPending, isVirtual)
            },
            enlargedMarkerIconProvider = { type, isPending, isVirtual ->
                markerIconFactory.enlargedIcon(type, isPending, isVirtual)
            },
            pendingFlagParser = ::parseLooseBoolean,
            virtualFlagParser = ::parseLooseBoolean
        )
    }
    private val scopeGutterPolylineController by lazy {
        ScopeGutterPolylineController(mapProvider = { googleMap })
    }
    private val scopeViewportLoader by lazy {
        ScopeViewportLoader(
            repository = gutterRepository,
            mapProvider = { googleMap }
        )
    }
    private val scopeMapCoordinator by lazy {
        ScopeMapCoordinator(
            loadViewport = { token, filters -> scopeViewportLoader.load(token, filters) },
            drawFeatures = { features, savedGroupId ->
                val mapFeatures = if (appliedSearchFilters.hasAnyFilters()) {
                    ScopeFeatureViewportSelector.select(features, scopeViewportLoader.visibleBoundsOrNull())
                } else {
                    features
                }
                scopeGutterPolylineController.replaceFeatures(mapFeatures, savedGroupId)
            },
            savedGroupIdProvider = { LoginActivity.getSavedGroupId(requireContext()) },
            isTokenCurrent = { token ->
                isAdded && LoginActivity.getSavedToken(requireContext()) == token
            }
        )
    }
    private val mapOverlayController by lazy {
        MapOverlayController(
            context = requireContext(),
            mapProvider = { googleMap },
            onNoDitchPointsLayerChanged = { enabled ->
                if (!enabled) clearNoDitchPointsMarkers()
            }
        )
    }

    private var currentSessionDraftId: Long? = null
    private var pendingEditOriginalWaypoints: List<WaypointSnapshot>? = null
    private var currentSessionResumedFromDraft: Boolean = false
    private var currentSessionIsOffline: Boolean = false
    private var isMultiGutterSession: Boolean = false
    /** True while an add-list sheet is temporarily hidden behind GutterFormActivity. */
    private var isAddFormHandoffActive: Boolean = false
    private var addGutterListSheet: AddGutterListBottomSheet? = null
    private var initialSpiState: String? = null
    private var activeSheet: AddGutterBottomSheet? = null
    private var pickingIndex: Int = -1
    private var pendingWaypointFormIndex: Int = -1
    private var inspectSheet: AddGutterBottomSheet? = null
    private var inspectWaypoints: List<Waypoint> = emptyList()
    private var inspectPreviewIntent: Intent? = null
    private var shouldReturnToInspectPreview = false
    private data class PendingInspectPreviewReload(
        val spiNum: String,
        val waypoints: List<Waypoint>,
        val token: String
    )
    private var pendingInspectPreviewReload: PendingInspectPreviewReload? = null
    private var isInspecting = false
    private var isInspectUiLocked = false
    private var isInEditingMode = false
    private var isMainMapGestureActive = false
    private var pendingUserLocationRecenter = false
    private var pendingLocationRecenterReload = false
    private data class PendingForceReload(
        val id: Long,
        val reason: String
    )
    private var pendingForceReload: PendingForceReload? = null
    private var forceReloadInFlightId: Long? = null
    private var nextForceReloadId = 0L
    private var isReferenceRouteActive = false
    private var referenceRoutePoints: List<LatLng> = emptyList()
    private var editLatLngSnapshot: List<Pair<Long, Long>>? = null
    private var hasShownEditPolyline: Boolean = false
    private val submittedPolylines = mutableListOf<Polyline>()
    private var currentWaypoints: List<Waypoint> = emptyList()
    private var measureManager: DistanceMeasureManager? = null
    private enum class MeasureSource { LIST, EDIT }
    private var measureSource: MeasureSource? = null
    private var measureSourceList: AddGutterListBottomSheet? = null
    private var measureSourceEdit: AddGutterBottomSheet? = null
    private lateinit var measureBackCallback: OnBackPressedCallback
    private lateinit var measureConfig: MeasureConfig
    private var noDitchMarker: com.google.android.gms.maps.model.Marker? = null
    private var noDitchPickedLatLng: LatLng? = null
    private var isNoDitchPickMode: Boolean = false
    private var isNoDitchPickClickEnabled: Boolean = false
    private var noDitchPointsMarkers = mutableListOf<com.google.android.gms.maps.model.Marker>()
    private var noDitchPoints = mutableListOf<NoDitchPoint>()
    private var lastKnownLocation: Location? = null

    private val waypointLocationChangedReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: android.content.Context?, intent: Intent?) {
            if (intent?.action != LocationPickEvents.ACTION_WAYPOINT_LOCATION_CHANGED) return
            val draftId = intent.getLongExtra(LocationPickEvents.EXTRA_SESSION_DRAFT_ID, 0L)
            val index = intent.getIntExtra(LocationPickEvents.EXTRA_WAYPOINT_INDEX, -1)
            val lat = intent.getDoubleExtra(LocationPickEvents.EXTRA_LATITUDE, Double.NaN)
            val lng = intent.getDoubleExtra(LocationPickEvents.EXTRA_LONGITUDE, Double.NaN)
            if (draftId <= 0L || draftId != currentSessionDraftId || index < 0 || lat.isNaN() || lng.isNaN()) return
            val sheet = activeSheet ?: return
            sheet.updateWaypointLocation(index, LatLng(lat, lng))
            mapCameraController.fitCameraToWaypoints(
                sheet.getWaypoints(),
                bottomOffsetRatio = 0.8,
                resetPaddingAfter = false,
                maxZoom = 19f,
                paddingDp = 24
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainViewModel.overlayState = mainViewModel.loadOverlayState(requireContext())
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())

        locationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (granted) {
                myLocationController.enableMyLocationAndMove(
                    onLocationUpdated = ::handleMainMapLocationUpdated,
                    onCameraMoveFinished = ::handleMainMapLocationRecenterFinished,
                    preferFreshLocation = true
                )
            } else {
                pendingUserLocationRecenter = false
            }
        }

        gutterFormLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            isAddFormHandoffActive = false
            binding.btnAddGutter.visibility = View.VISIBLE
            renderReferenceRouteIfActive()
            when {
                activeSheet != null -> handleAddSheetActivityResult(result)
                inspectSheet != null -> handleInspectSheetActivityResult(result)
            }
        }

        inspectLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            isInspecting = false
            restoreSearchInspectState()
            if (result.resultCode == GutterInspectActivity.RESULT_EDIT_DITCH) {
                handleInspectEditResult(result.data)
            } else {
                isInEditingMode = false
                inspectPreviewIntent = null
                shouldReturnToInspectPreview = false
                restoreMainMapViewport()
                unlockInspectUiIfIdle()
                clearReferenceRoute()
                gutterMapController.clearPreviewLayer()
                clearWorkingMarkers()
                loadGuttersByViewport(showFeedback = true)
                if (isMultiGutterSession && isAdded) {
                    showAddGutterList()
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        applySystemBarInsets()

        mainBlockingUiController = MainBlockingUiController(
            context = requireContext(),
            binding = binding,
            isMeasuring = { measureManager?.isMeasuring == true },
            isSheetActive = { addGutterListSheet != null || activeSheet != null || inspectSheet != null || isInspecting || isInspectUiLocked }
        )
        mainMapLoadIndicatorController = MainMapLoadIndicatorController(requireContext(), binding)
        measureConfig = MeasureConfig()
        measureModeUiController = MeasureModeUiController(
            context = requireContext(),
            binding = binding,
            measureConfig = measureConfig,
            onMainButtonsEnabledChanged = { enabled ->
                mainBlockingUiController.setMainButtonsEnabledDuringMeasureMode(enabled)
            }
        )
        measureModeUiController.setupPanelInsets()
        noDitchModeUiController = NoDitchModeUiController(
            context = requireContext(),
            binding = binding,
            onMainButtonsEnabledChanged = { enabled ->
                mainBlockingUiController.setMainButtonsEnabledDuringNoDitchMode(enabled)
            },
            onExitRequested = { exitNoDitchMode() },
            onResetRequested = { resetNoDitchPick() },
            onSubmitRequested = { note -> submitNoDitch(note) }
        )
        noDitchModeUiController.setupPanelInsets()
        noDitchModeUiController.bind()
        measureBackCallback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() { exitMeasureMode() }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, measureBackCallback)
        mainMapLoadIndicatorController.setBottomInset(currentSheetBottomInsetPx)
        isOfflineMainMode = false

        ContextCompat.registerReceiver(
            requireContext(),
            waypointLocationChangedReceiver,
            android.content.IntentFilter(LocationPickEvents.ACTION_WAYPOINT_LOCATION_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        setupButtons()
        setupLocationPickerOverlay()
        initializeMap()
        if (savedInstanceState != null) {
            restoreStateAfterRecreation(savedInstanceState)
        }
    }

    override fun onDestroyView() {
        myLocationController.cancelPendingLocationRequest()
        authExpiredHandler.reset()
        mapOverlayController.releaseOfflineOverlays()
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null && ensureFilterSearchSession() && !LoginActivity.getSavedToken(requireContext()).isNullOrBlank()) {
            requestBackgroundScopeRefresh()
        }
    }

    override fun onDestroy() {
        runCatching { requireContext().unregisterReceiver(waypointLocationChangedReceiver) }
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_PENDING_WP_INDEX, pendingWaypointFormIndex)
        outState.putBoolean(KEY_MULTI_GUTTER_SESSION, isMultiGutterSession)
        if (isMultiGutterSession) {
            outState.putLongArray(
                KEY_MULTI_GUTTER_DRAFT_IDS,
                multiGutterSessionCoordinator.items().map { it.draftId }.toLongArray()
            )
        }
        currentSessionDraftId?.let { outState.putLong("saved_session_draft_id", it) }
        outState.putBoolean("saved_session_resumed_from_draft", currentSessionResumedFromDraft)
        outState.putBoolean("saved_session_is_offline", currentSessionIsOffline)
        outState.putBoolean("saved_is_inspecting", isInspecting)
        outState.putBoolean("saved_is_in_editing_mode", isInEditingMode)
        outState.putString("saved_initial_spi_state", initialSpiState)
        outState.putString("saved_current_waypoints_json", Gson().toJson(currentWaypoints.map { wp ->
            WaypointSnapshot(type = wp.type.name, label = wp.label, latitude = wp.latLng?.latitude, longitude = wp.latLng?.longitude, basicData = wp.basicData, uid = wp.uid)
        }))
        val inspectWpsSnapshots = inspectWaypoints.map { wp ->
            WaypointSnapshot(type = wp.type.name, label = wp.label, latitude = wp.latLng?.latitude, longitude = wp.latLng?.longitude, basicData = wp.basicData, uid = wp.uid)
        }
        outState.putString("saved_inspect_waypoints_json", Gson().toJson(inspectWpsSnapshots))
        outState.putBoolean("saved_is_reference_route_active", isReferenceRouteActive)
        if (referenceRoutePoints.isNotEmpty()) {
            outState.putDoubleArray("saved_reference_route_lats", referenceRoutePoints.map { it.latitude }.toDoubleArray())
            outState.putDoubleArray("saved_reference_route_lngs", referenceRoutePoints.map { it.longitude }.toDoubleArray())
        }
        outState.putBoolean("saved_has_shown_edit_polyline", hasShownEditPolyline)
        if (editLatLngSnapshot != null) {
            outState.putString("saved_edit_lat_lng_snapshot_json", Gson().toJson(editLatLngSnapshot))
        }
    }

    private fun initializeMap() {
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment ?: return
        mapFragment.getMapAsync(this)
    }

    private fun restoreStateAfterRecreation(savedState: Bundle) {
        pendingWaypointFormIndex = savedState.getInt(KEY_PENDING_WP_INDEX, -1)
        isMultiGutterSession = savedState.getBoolean(KEY_MULTI_GUTTER_SESSION, false)
        if (isMultiGutterSession) {
            multiGutterSessionCoordinator.restoreItems(
                savedState.getLongArray(KEY_MULTI_GUTTER_DRAFT_IDS)?.toList().orEmpty()
            )
        }
        currentSessionDraftId = if (savedState.containsKey("saved_session_draft_id")) {
            savedState.getLong("saved_session_draft_id")
        } else {
            null
        }
        currentSessionResumedFromDraft = savedState.getBoolean("saved_session_resumed_from_draft", false)
        currentSessionIsOffline = savedState.getBoolean("saved_session_is_offline", false)
        isInspecting = savedState.getBoolean("saved_is_inspecting", false)
        isInEditingMode = savedState.getBoolean("saved_is_in_editing_mode", false)
        initialSpiState = savedState.getString("saved_initial_spi_state")

        savedState.getString("saved_current_waypoints_json")?.takeIf { it.isNotBlank() }?.let { json ->
            val type = object : com.google.gson.reflect.TypeToken<List<WaypointSnapshot>>() {}.type
            val snapshots: List<WaypointSnapshot> = try { Gson().fromJson(json, type) } catch (_: Exception) { emptyList() }
            currentWaypoints = snapshots.map { snap ->
                val wpType = WaypointType.entries.firstOrNull { it.name == snap.type } ?: WaypointType.NODE
                val latLng = if (snap.latitude != null && snap.longitude != null) LatLng(snap.latitude, snap.longitude) else null
                Waypoint(wpType, snap.label, latLng, snap.basicData, snap.uid.ifBlank { snap.basicData["_nodeId"] ?: "${wpType.name}_${snap.label}" })
            }
        }

        savedState.getString("saved_inspect_waypoints_json")?.takeIf { it.isNotBlank() }?.let { json ->
            val type = object : com.google.gson.reflect.TypeToken<List<WaypointSnapshot>>() {}.type
            val snapshots: List<WaypointSnapshot> = try { Gson().fromJson(json, type) } catch (_: Exception) { emptyList() }
            inspectWaypoints = snapshots.map { snap ->
                val wpType = WaypointType.entries.firstOrNull { it.name == snap.type } ?: WaypointType.NODE
                val latLng = if (snap.latitude != null && snap.longitude != null) LatLng(snap.latitude, snap.longitude) else null
                Waypoint(wpType, snap.label, latLng, snap.basicData, snap.uid.ifBlank { snap.basicData["_nodeId"] ?: "${wpType.name}_${snap.label}" })
            }
        }

        isReferenceRouteActive = savedState.getBoolean("saved_is_reference_route_active", false)
        val refLats = savedState.getDoubleArray("saved_reference_route_lats")
        val refLngs = savedState.getDoubleArray("saved_reference_route_lngs")
        if (refLats != null && refLngs != null && refLats.size == refLngs.size) {
            referenceRoutePoints = refLats.indices.map { LatLng(refLats[it], refLngs[it]) }
        }

        hasShownEditPolyline = savedState.getBoolean("saved_has_shown_edit_polyline", false)
        savedState.getString("saved_edit_lat_lng_snapshot_json")?.takeIf { it.isNotBlank() }?.let { json ->
            val type = object : com.google.gson.reflect.TypeToken<List<Pair<Long, Long>>>() {}.type
            editLatLngSnapshot = try { Gson().fromJson(json, type) } catch (_: Exception) { null }
        }

        val restoredList = childFragmentManager.findFragmentByTag("AddGutterListBottomSheet") as? AddGutterListBottomSheet
        if (restoredList != null) {
            addGutterListSheet = restoredList
            mainBlockingUiController.setTargetPanelVisible(true)
        }
        val restoredSheet = childFragmentManager.findFragmentByTag(AddGutterBottomSheet.TAG) as? AddGutterBottomSheet ?: return
        if (restoredSheet.isAddMode()) {
            activeSheet = restoredSheet
            mainBlockingUiController.setTargetPanelVisible(true)
            bindAddGutterSheet(restoredSheet)
        } else {
            inspectSheet = restoredSheet
            restoredSheet.onWaypointsChanged = {
                if (it == null) {
                    isInEditingMode = false
                    clearWorkingMarkers()
                    inspectSheet = null
                    loadGuttersByViewport(showFeedback = true)
                }
            }
        }
    }

    private fun applySystemBarInsets() {
        val addFab = binding.btnAddGutter
        if (addGutterBaseBottomMarginPx == null) {
            val lp = addFab.layoutParams as? ViewGroup.MarginLayoutParams
            addGutterBaseBottomMarginPx = lp?.bottomMargin ?: 0
        }
        val bottomPickerBar = binding.root.findViewById<View>(R.id.bottomPickerBar)
        if (pickerBarBaseBottomMarginPx == null) {
            val lp = bottomPickerBar?.layoutParams as? ViewGroup.MarginLayoutParams
            pickerBarBaseBottomMarginPx = lp?.bottomMargin ?: 0
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
            val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            val bottomInset = max(systemBottom, imeBottom)

            val addBase = addGutterBaseBottomMarginPx ?: 0
            addFab.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = addBase + bottomInset
            }

            val pickerBase = pickerBarBaseBottomMarginPx ?: 0
            bottomPickerBar?.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = pickerBase + bottomInset
            }
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap?.mapType = GoogleMap.MAP_TYPE_NONE
        mainViewModel.overlayState?.let { savedState ->
            mapOverlayController.applyState(savedState)
            scopeGutterPolylineController.setVisible(savedState.showPlan)
        } ?: run {
            mapOverlayController.setBaseLayer(LayersBottomSheet.LAYER_EMAP)
            mapOverlayController.applyWmsOverlays()
            scopeGutterPolylineController.setVisible(mapOverlayController.currentState().showPlan)
        }
        mapOverlayController.ensureMeasureLabelsOverlay()
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(24.9929, 121.3011), 16f))

        myLocationController.requestLocationAndMove(
            requestPermission = {
                locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION))
            },
            onLocationUpdated = ::handleMainMapLocationUpdated,
            onCameraMoveFinished = ::handleMainMapLocationRecenterFinished,
            preferFreshLocation = true
        )

        googleMap?.uiSettings?.apply {
            isZoomControlsEnabled = false
            isCompassEnabled = true
            isMapToolbarEnabled = false
        }

        map.setOnCameraMoveStartedListener { reason -> handleMainMapCameraMoveStarted(reason) }
        map.setOnMarkerClickListener { marker ->
            if (measureManager?.isMeasuring == true) {
                measureManager?.setStartPoint(marker.position)
                return@setOnMarkerClickListener true
            }
            if (marker.tag is NoDitchPoint) {
                if (!mapOverlayController.currentState().showNoDitchPoints) {
                    return@setOnMarkerClickListener true
                }
                fetchAndShowNoDitchPointNote(marker)
                return@setOnMarkerClickListener true
            }
            val wpIndex = marker.tag as? Int ?: return@setOnMarkerClickListener false
            if (inspectSheet != null) {
                val wp = inspectWaypoints.getOrNull(wpIndex) ?: return@setOnMarkerClickListener false
                val latLng = wp.latLng ?: return@setOnMarkerClickListener false
                openInspectForm(wpIndex, wp, latLng)
            } else {
                val wp = currentWaypoints.getOrNull(wpIndex) ?: return@setOnMarkerClickListener false
                val latLng = wp.latLng ?: return@setOnMarkerClickListener false
                pendingWaypointFormIndex = wpIndex
                openAddForm(wpIndex, wp, latLng)
            }
            true
        }
        map.setOnPolylineClickListener { polyline ->
            if (measureManager?.isMeasuring == true) return@setOnPolylineClickListener
            if (!mapOverlayController.currentState().showPlan) return@setOnPolylineClickListener
            openInspectBottomSheet(polyline)
        }
        installNormalMapClickListener()
        map.setOnCameraIdleListener {
            handleMainMapCameraIdle()
            if (mapOverlayController.currentState().showNoDitchPoints) {
                loadNoDitchPointsForVisibleArea()
            }
        }

        measureConfig = MeasureConfig(startMarkerIcon = BitmapDescriptorFactory.defaultMarker(256f))
        measureManager = DistanceMeasureManager(map, measureConfig) { meters ->
            updateMeasureDistanceDisplay(meters)
        }

        renderReferenceRouteIfActive()
        if (isInEditingMode) {
            if (activeSheet != null) {
                refreshWorkingLayer(currentWaypoints)
                mainBlockingUiController.setMainButtonsEnabled(false)
            } else if (inspectSheet != null) {
                refreshWorkingLayer(inspectWaypoints, inspectSheet?.isCurveMode() == true)
                mainBlockingUiController.setMainButtonsEnabled(false)
            }
        }

        requestBackgroundScopeRefresh()
    }

    private fun setupButtons() {
        mainBlockingUiController.setFilterButtonAvailable(!isOfflineMainMode)
        binding.btnFilter.setOnClickListener { showGutterSearchSheet() }
        binding.btnLogout.setOnClickListener {
            if (isOfflineMainMode) {
                authNavigator.clearAuthAndGoLogin()
                return@setOnClickListener
            }
            val token = LoginActivity.getSavedToken(requireContext())
            if (token.isNullOrEmpty()) {
                authNavigator.goToLogin()
                return@setOnClickListener
            }
            binding.btnLogout.isEnabled = false
            lifecycleScope.launch {
                when (val result = gutterRepository.logout(token)) {
                    is ApiResult.Success -> authNavigator.clearAuthAndGoLogin()
                    is ApiResult.Error -> {
                        if (result.code == 401) {
                            authNavigator.clearAuthAndGoLogin()
                            return@launch
                        }
                        binding.btnLogout.isEnabled = true
                        Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        binding.btnViewDrafts.setOnClickListener { showPendingDraftsSheet() }
        binding.btnLegend.setOnClickListener { LegendBottomSheet().show(childFragmentManager, "LegendBottomSheet") }
        binding.btnLayers.setOnClickListener {
            val state = mapOverlayController.currentState()
            LayersBottomSheet.newInstance(
                selectedLayer = state.selectedLayer,
                showPlan = state.showPlan,
                showWaterOld = state.showWaterOld,
                showPossible = state.showPossible,
                showRegion = state.showRegion,
                showNoDitchPoints = state.showNoDitchPoints,
                showDeletedArea = state.showDeletedArea,
                selectedDistricts = state.selectedDistricts
            ).show(childFragmentManager, "LayersBottomSheet")
        }
        binding.btnMyLocation.setOnClickListener {
            pendingUserLocationRecenter = true
            myLocationController.requestLocationAndMove(
                requestPermission = {
                    locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION))
                },
                onLocationUpdated = { location ->
                    handleMainMapLocationUpdated(location)
                },
                onCameraMoveFinished = ::handleMainMapLocationRecenterFinished,
                preferFreshLocation = true
            )
        }
        binding.btnReportNoDitch.setOnClickListener { openNoDitchReport() }
        binding.btnMeasureDistance.setOnClickListener { toggleMeasureMode() }
        binding.measurePanel.btnMeasureReset.setOnClickListener { measureManager?.reset() }
        binding.measurePanel.btnMeasureClose.setOnClickListener { exitMeasureMode() }
        binding.btnAddGutter.setOnClickListener { openAddGutterFlow() }
    }

    override fun currentDraftFilters(): ScopeSearchFilters {
        ensureFilterSearchSession()
        return draftSearchFilters.copy(townCodes = selectedDistrictCodes())
    }

    private fun selectedDistrictNames(): Set<String> = mapOverlayController.currentState().selectedDistricts

    private fun selectedDistrictCodes(): List<String> = GutterSearchOptions.districtCodesForNames(selectedDistrictNames())

    override fun currentDistrictNames(): Set<String> = selectedDistrictNames()

    override fun onDistrictNamesChanged(names: Set<String>): Long {
        val validNames = GutterSearchOptions.districtNamesForCodes(
            GutterSearchOptions.districtCodesForNames(names)
        )
        if (validNames != selectedDistrictNames()) {
            val state = mapOverlayController.currentState()
            districtSelectionRevision++
            mapOverlayController.updateOverlayToggles(
                state.showPlan, state.showWaterOld, state.showPossible, state.showRegion,
                state.showNoDitchPoints, state.showDeletedArea, validNames
            )
            mainViewModel.overlayState = mapOverlayController.currentState()
            mainViewModel.saveOverlayState(requireContext(), mapOverlayController.currentState())
            draftSearchFilters = draftSearchFilters.copy(townCodes = selectedDistrictCodes())
            filterSheet?.renderDraftFilters(draftSearchFilters)
            (childFragmentManager.findFragmentByTag("LayersBottomSheet") as? LayersBottomSheet)
                ?.renderDistrictSelection(validNames)
        }
        return districtSelectionRevision
    }

    override fun restoreDistrictNames(names: Set<String>, expectedRevision: Long) {
        if (expectedRevision >= 0L && districtSelectionRevision == expectedRevision) onDistrictNamesChanged(names)
    }

    override fun onLayerDistrictNamesChanged(names: Set<String>): Boolean {
        onDistrictNamesChanged(names)
        return true
    }

    override fun currentSearchResults(): List<GutterSearchResult> = searchResults

    override fun isSearchActive(): Boolean = appliedSearchFilters.hasAnyFilters()

    override fun isSearchLoading(): Boolean = isFilterSearchLoading

    override fun onDraftFiltersChanged(filters: ScopeSearchFilters) {
        draftSearchFilters = filters.copy(townCodes = selectedDistrictCodes()).normalized()
    }

    override fun onSearchRequested(filters: ScopeSearchFilters) {
        requestFilterSearch(filters.copy(townCodes = selectedDistrictCodes()).normalized(), isClear = false)
    }

    override fun onClearRequested() {
        onDistrictNamesChanged(GutterSearchOptions.districts.mapTo(linkedSetOf()) { it.label })
        draftSearchFilters = ScopeSearchFilters.EMPTY
        requestFilterSearch(ScopeSearchFilters.EMPTY, isClear = true)
    }

    override fun onResultInspectRequested(spiNum: String) {
        inspectSearchResult(spiNum)
    }

    private fun showGutterSearchSheet() {
        if (isOfflineMainMode) return
        ensureFilterSearchSession()
        val current = childFragmentManager.findFragmentByTag(GutterSearchBottomSheet.TAG) as? GutterSearchBottomSheet
        if (current != null) {
            filterSheet = current
            return
        }
        GutterSearchBottomSheet().also {
            filterSheet = it
            it.show(childFragmentManager, GutterSearchBottomSheet.TAG)
        }
    }

    private fun requestFilterSearch(filters: ScopeSearchFilters, isClear: Boolean) {
        if (isFilterSearchLoading) return
        ensureFilterSearchSession()
        val token = LoginActivity.getSavedToken(requireContext())
        if (token.isNullOrBlank()) {
            authNavigator.goToLogin()
            return
        }
        pendingFilterRequest = PendingFilterRequest(
            previousAppliedFilters = appliedSearchFilters,
            previousDraftFilters = draftSearchFilters,
            isClear = isClear
        )
        draftSearchFilters = filters.normalized()
        appliedSearchFilters = draftSearchFilters
        isFilterSearchLoading = true
        renderFilterSearchState()
        if (!canRunMainMapScopeQuery()) {
            isFilterSearchLoading = false
            restorePendingFilterRequestState()
            renderFilterSearchState()
            showFilterSearchError(
                getString(if (isClear) R.string.gutter_search_error_clear_failed else R.string.gutter_search_error_map_unavailable)
            )
            return
        }
        val executionId = scopeMapCoordinator.load(
            scope = lifecycleScope,
            config = buildScopeLoadConfig(
                showFeedback = true,
                filters = appliedSearchFilters,
                isFilterOperation = !isClear,
                isClearOperation = isClear
            ),
            hooks = buildScopeLoadHooks()
        )
        if (executionId == null) {
            isFilterSearchLoading = false
            restorePendingFilterRequestState()
            renderFilterSearchState()
            showFilterSearchError(
                getString(if (isClear) R.string.gutter_search_error_clear_failed else R.string.gutter_search_error_map_unavailable)
            )
        }
    }

    private fun ensureFilterSearchSession(): Boolean {
        val token = LoginActivity.getSavedToken(requireContext())
        if (filterSearchSessionToken == token) return false
        val shouldClearPreviousSession = hasInitializedFilterSearchSession
        filterSearchSessionToken = token
        hasInitializedFilterSearchSession = true
        draftSearchFilters = ScopeSearchFilters.EMPTY
        appliedSearchFilters = ScopeSearchFilters.EMPTY
        searchResults = emptyList()
        searchFeatures = emptyList()
        hasRetainedSearchSnapshot = false
        isFilterSearchLoading = false
        pendingFilterRequest = null
        if (shouldClearPreviousSession) scopeGutterPolylineController.clear()
        filterSheet?.renderDraftFilters(draftSearchFilters)
        renderFilterSearchState()
        return shouldClearPreviousSession
    }

    private fun resetFilterState() {
        filterSearchSessionToken = null
        draftSearchFilters = ScopeSearchFilters.EMPTY
        appliedSearchFilters = ScopeSearchFilters.EMPTY
        searchResults = emptyList()
        searchFeatures = emptyList()
        hasRetainedSearchSnapshot = false
        isFilterSearchLoading = false
        pendingFilterRequest = null
        scopeGutterPolylineController.clear()
        filterSheet?.renderDraftFilters(draftSearchFilters)
        renderFilterSearchState()
    }

    private fun restorePendingFilterRequestState() {
        val pending = pendingFilterRequest ?: return
        appliedSearchFilters = pending.previousAppliedFilters
        if (pending.isClear) draftSearchFilters = pending.previousDraftFilters
        pendingFilterRequest = null
        filterSheet?.renderDraftFilters(draftSearchFilters)
    }

    private fun renderFilterSearchState() {
        if (_binding == null) return
        val active = appliedSearchFilters.hasAnyFilters()
        mainBlockingUiController.setFilterBadge(
            text = searchResults.size.toString(),
            visible = active
        )
        binding.btnFilter.contentDescription = getString(
            if (active) R.string.gutter_search_badge_description else R.string.gutter_search_open,
            searchResults.size
        )
        filterSheet?.renderSearchState(searchResults, isFilterSearchLoading, active)
    }

    private fun showFilterSearchError(message: String) {
        if (!isAdded) return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.gutter_search_error_title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun setupLocationPickerOverlay() {
        binding.locationPickerOverlay.btnConfirmPick.setOnClickListener {
            val latLng = googleMap?.cameraPosition?.target
            binding.locationPickerOverlay.root.visibility = View.GONE
            if (latLng != null && pickingIndex >= 0) {
                activeSheet?.updateWaypointLocation(pickingIndex, latLng)
                val wp = currentWaypoints.getOrNull(pickingIndex) ?: Waypoint(WaypointType.NODE, "點位")
                pendingWaypointFormIndex = pickingIndex
                openAddForm(pickingIndex, wp, latLng)
            } else {
                binding.btnAddGutter.visibility = View.VISIBLE
                activeSheet?.showSelf()
            }
            pickingIndex = -1
        }
        binding.locationPickerOverlay.btnCancelPick.setOnClickListener {
            binding.locationPickerOverlay.root.visibility = View.GONE
            binding.btnAddGutter.visibility = View.VISIBLE
            resetHighlightedMarker()
            activeSheet?.showSelf()
            pickingIndex = -1
        }
    }

    override fun onLayerSelected(layer: String) {
        mapOverlayController.setBaseLayer(layer)
        mainViewModel.overlayState = mapOverlayController.currentState()
        mainViewModel.saveOverlayState(requireContext(), mapOverlayController.currentState())
    }

    override fun onOverlayTogglesChanged(
        showPlan: Boolean,
        showWaterOld: Boolean,
        showPossible: Boolean,
        showRegion: Boolean,
        showNoDitchPoints: Boolean,
        showDeletedArea: Boolean,
        selectedDistricts: Set<String>
    ) {
        mapOverlayController.updateOverlayToggles(
            showPlan = showPlan,
            showWaterOld = showWaterOld,
            showPossible = showPossible,
            showRegion = showRegion,
            showNoDitchPoints = showNoDitchPoints,
            showDeletedArea = showDeletedArea,
            selectedDistricts = selectedDistricts
        )
        scopeGutterPolylineController.setVisible(showPlan)
        if (showNoDitchPoints) {
            loadNoDitchPointsForVisibleArea()
        }
        mainViewModel.overlayState = mapOverlayController.currentState()
        mainViewModel.saveOverlayState(requireContext(), mapOverlayController.currentState())
    }

    override fun startLocationPick(sheet: AddGutterBottomSheet, waypointIndex: Int) {
        activeSheet = sheet
        pickingIndex = waypointIndex
        highlightMarker(waypointIndex)
        sheet.hideSelf()
        binding.btnAddGutter.visibility = View.GONE
        binding.locationPickerOverlay.root.visibility = View.VISIBLE
        mapCameraController.setPersistentBottomInset(0)
    }

    override fun openWaypointForEdit(
        sheet: AddGutterBottomSheet,
        waypointIndex: Int,
        submittedDraftReadOnly: Boolean
    ) {
        currentWaypoints = sheet.getWaypoints()
        val wp = currentWaypoints.getOrNull(waypointIndex) ?: return
        val initialLatLng = wp.latLng?.takeIf {
            MapCoordinatePolicy.isUsableCoordinate(it.latitude, it.longitude)
        } ?: googleMap?.cameraPosition?.target?.takeIf {
            MapCoordinatePolicy.isUsableCoordinate(it.latitude, it.longitude)
        }
        pendingWaypointFormIndex = waypointIndex
        highlightMarker(waypointIndex)
        sheet.hideSelf()
        binding.btnAddGutter.visibility = View.GONE
        isAddFormHandoffActive = true
        openAddForm(
            waypointIndex,
            wp,
            initialLatLng,
            isEditMode = sheet.isEditMode(),
            submittedDraftReadOnly = submittedDraftReadOnly,
            useCurrentLocationForInitialMap = sheet.shouldUseCurrentLocationForInitialFormViewport()
        )
    }

    override fun openWaypointForInspect(sheet: AddGutterBottomSheet, waypointIndex: Int) {
        val wp = inspectWaypoints.getOrNull(waypointIndex) ?: return
        val latLng = wp.latLng ?: return
        highlightMarker(waypointIndex)
        sheet.hideSelf()
        binding.btnAddGutter.visibility = View.GONE
        openInspectForm(waypointIndex, wp, latLng)
    }

    override fun onGutterSubmitted(waypoints: List<Waypoint>) {
        activeSheet?.hideSelf()
        mainBlockingUiController.setInspectLoading(true, getString(R.string.msg_gutter_submitting))
    }

    override fun onStoreDitchRequestEntered(waypoints: List<Waypoint>) {
        currentSessionDraftId?.let { draftId ->
            draftCoordinator.ensureAndMarkStoreDitchSubmitted(
                draftId = draftId,
                waypoints = waypoints,
                spiTyp = resolveCurrentSessionSpiTyp(waypoints),
                isOffline = currentSessionIsOffline,
                isCurve = activeSheet?.isCurveMode() == true,
                workflowOwnership = if (isMultiGutterSession) {
                    WORKFLOW_MULTI_GUTTER
                } else {
                    WORKFLOW_LEGACY_SINGLE
                }
            )
        }
    }

    override fun onPendingPhotoUploadStarted(totalCount: Int) {
        if (totalCount <= 0) return
        activeSheet?.hideSelf()
        mainBlockingUiController.beginPhotoUpload(totalCount)
    }

    override fun onPendingPhotoUploadProgress(success: Boolean) {
        mainBlockingUiController.recordPhotoUploadResult(success)
    }

    override fun onPendingPhotoUploadFinished() {
        mainBlockingUiController.endPhotoUpload()
    }

    override fun onGutterRetry() {
        mainBlockingUiController.setInspectLoading(true, getString(R.string.msg_gutter_submitting))
    }

    override fun onGutterSubmitting() {
        activeSheet?.hideSelf()
        mainBlockingUiController.setInspectLoading(true, getString(R.string.msg_gutter_submitting))
    }

    override fun getInspectWaypoints(): List<Waypoint> = inspectWaypoints

    override fun onSheetViewportInsetChanged(bottomInsetPx: Int) {
        currentSheetBottomInsetPx = bottomInsetPx.coerceAtLeast(0)
        mapCameraController.setPersistentBottomInset(currentSheetBottomInsetPx)
        mainMapLoadIndicatorController.setBottomInset(currentSheetBottomInsetPx)
        refitInspectRouteAfterSheetInsetIfNeeded()
    }

    private fun fitInspectRouteAboveSheet(waypoints: List<Waypoint>) {
        if (waypoints.none { it.latLng != null }) return
        mapCameraController.fitCameraToWaypointsWithBottomPadding(
            waypoints,
            bottomPaddingPx = inspectRouteBottomPaddingPx(),
            resetPaddingAfter = false,
            paddingDp = 32
        )
    }

    private fun inspectRouteBottomPaddingPx(): Int {
        if (currentSheetBottomInsetPx > 0) return currentSheetBottomInsetPx
        val rootHeight = binding.root.height.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels
        return if (activeSheet?.isEditMode() == true || inspectSheet != null) {
            rootHeight / 2
        } else {
            rootHeight * 3 / 4
        }
    }

    private fun refitInspectRouteAfterSheetInsetIfNeeded() {
        if (currentSheetBottomInsetPx <= 0) {
            lastInspectRouteRefitInsetPx = -1
            return
        }
        if (lastInspectRouteRefitInsetPx == currentSheetBottomInsetPx) return

        val routeWaypoints = when {
            activeSheet?.isEditMode() == true -> currentWaypoints
            inspectSheet != null -> inspectWaypoints
            shouldReturnToInspectPreview -> currentWaypoints
            else -> return
        }.takeIf { waypoints -> waypoints.any { it.latLng != null } } ?: return

        val insetPx = currentSheetBottomInsetPx
        lastInspectRouteRefitInsetPx = insetPx
        binding.root.post {
            if (_binding == null || currentSheetBottomInsetPx != insetPx) return@post
            fitInspectRouteAboveSheet(routeWaypoints)
        }
    }

    private fun restoreMainMapViewport() {
        currentSheetBottomInsetPx = 0
        lastInspectRouteRefitInsetPx = -1
        mainMapLoadIndicatorController.setBottomInset(0)
        mapCameraController.setPersistentBottomInset(0)
    }

    override fun onUpdateGutter(waypoints: List<Waypoint>, spiNum: String) {
        shouldReturnToInspectPreview = false
        inspectPreviewIntent = null
        pendingEditOriginalWaypoints = activeSheet?.getOriginalWaypointSnapshots()
        activeSheet?.onWaypointsChanged = null
        gutterMapController.clearWorkingLayer()
        activeSheet = null
        clearWorkingMarkers()
        binding.btnAddGutter.visibility = View.VISIBLE
        restoreMainMapViewport()
        setMainButtonsEnabledRespectingInspectLock(true)
        isInEditingMode = false
        loadGuttersByViewport(showFeedback = true)
    }

    override fun onDeleteGutter(spiNum: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("刪除側溝")
            .setMessage("確定要刪除側溝「$spiNum」及其所有點位嗎？此操作無法復原。")
            .setPositiveButton("確定刪除") { _, _ ->
                val token = LoginActivity.getSavedToken(requireContext())
                if (token.isNullOrEmpty()) {
                    Toast.makeText(requireContext(), getString(R.string.msg_login_first), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                lifecycleScope.launch {
                    when (val result = gutterRepository.deleteDitch(spiNum, token)) {
                        is ApiResult.Success -> {
                            shouldReturnToInspectPreview = false
                            inspectPreviewIntent = null
                            draftCoordinator.deleteDraftsBySpiNum(requireContext(), spiNum)
                            scopeGutterPolylineController.remove(spiNum)
                            activeSheet?.onWaypointsChanged = null
                            clearReferenceRoute()
                            gutterMapController.clearPreviewLayer()
                            activeSheet?.dismiss()
                            activeSheet = null
                            clearWorkingMarkers()
                            isInEditingMode = false
                            binding.btnAddGutter.visibility = View.VISIBLE
                            mapCameraController.setPersistentBottomInset(0)
                            restoreMainUiAfterSheetClosed()
                            Toast.makeText(requireContext(), String.format(getString(R.string.msg_delete_success), spiNum), Toast.LENGTH_SHORT).show()
                            loadGuttersByViewport()
                        }
                        is ApiResult.Error -> {
                            if (authExpiredHandler.handleIfAuthExpired(result)) return@launch
                            Toast.makeText(requireContext(), String.format(getString(R.string.msg_delete_failed), result.message), Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onGutterSaved(spiNum: String?, waypoints: List<Waypoint>, nodes: List<DitchNode>) {
        shouldReturnToInspectPreview = false
        inspectPreviewIntent = null
        clearReferenceRoute()
        editLatLngSnapshot = null
        hasShownEditPolyline = false
        val (persistedWaypoints, pendingDraftId) = persistServerIdsIntoDraft(spiNum, waypoints, nodes)
        val token = LoginActivity.getSavedToken(requireContext()) ?: run {
            mainBlockingUiController.setInspectLoading(false)
            return
        }

        if (spiNum != null) {
            activeSheet?.onWaypointsChanged = null
            scopeGutterPolylineController.remove(spiNum)
            loadGuttersByViewport()
        } else {
            activeSheet?.onWaypointsChanged = null
            gutterMapController.clearPreviewLayer()
            clearWorkingMarkers()
            binding.btnAddGutter.visibility = View.VISIBLE
            isInEditingMode = false
            setMainButtonsEnabledRespectingInspectLock(true)
            drawSubmittedGutter(waypoints)
            mapCameraController.setPersistentBottomInset(0)
            loadGuttersByViewport()
        }
        finalizePhotoUploadFlow(
            spiNum = spiNum,
            persistedWaypoints = persistedWaypoints,
            nodes = nodes,
            pendingDraftId = pendingDraftId,
            token = token,
            originalWaypoints = pendingEditOriginalWaypoints,
            skipPhotoUpload = true
        )
        pendingEditOriginalWaypoints = null
    }

    override fun onGutterSaveFailed(waypoints: List<Waypoint>) {
        mainBlockingUiController.setInspectLoading(false)
        saveWaypointsAsPendingDraft(waypoints)
    }

    override fun onGutterSubmitFailed() {
        mainBlockingUiController.setInspectLoading(false)
    }

    override fun onGutterUploadFailureConfirmed(waypoints: List<Waypoint>): Boolean {
        if (!isMultiGutterSession) return false
        mainBlockingUiController.setInspectLoading(false)
        saveWaypointsAsPendingDraft(waypoints)
        returnToMultiGutterListAfterUploadFailure()
        return true
    }

    override fun onStoreDitchNetworkClosed(spiNum: String?, waypoints: List<Waypoint>) {
        mainBlockingUiController.setInspectLoading(false)
        if (onGutterUploadFailureConfirmed(waypoints)) return
        saveWaypointsAsPendingDraft(waypoints)
        activeSheet?.onWaypointsChanged = null
        activeSheet?.dismissAllowingStateLoss()
        activeSheet = null
        val resolvedSpiNum = spiNum?.takeIf { it.isNotBlank() }
            ?: waypoints.firstOrNull { it.type == WaypointType.START }
                ?.basicData?.get("SPI_NUM")
                ?.takeIf { it.isNotBlank() }
        if (resolvedSpiNum.isNullOrBlank()) {
            shouldReturnToInspectPreview = false
            inspectPreviewIntent = null
            pendingInspectPreviewReload = null
            inspectSheet?.onWaypointsChanged = null
            inspectSheet?.dismissAllowingStateLoss()
            inspectSheet = null
            isInEditingMode = false
            clearReferenceRoute()
            gutterMapController.clearPreviewLayer()
            clearWorkingMarkers()
            mapCameraController.setPersistentBottomInset(0)
            restoreMainUiAfterSheetClosed()
            loadGuttersByViewport(showFeedback = true)
            return
        }
        val token = LoginActivity.getSavedToken(requireContext())
        pendingInspectPreviewReload = token?.let {
            PendingInspectPreviewReload(
                spiNum = resolvedSpiNum,
                waypoints = waypoints.toList(),
                token = it
            )
        }
        shouldReturnToInspectPreview = false
        inspectPreviewIntent = null
        isInEditingMode = false
        clearReferenceRoute()
        gutterMapController.clearPreviewLayer()
        clearWorkingMarkers()
        mapCameraController.setPersistentBottomInset(0)
        restoreMainUiAfterSheetClosed()
        loadGuttersByViewport(showFeedback = true)
    }

    private fun openNoDitchReport() {
        if (measureManager?.isMeasuring == true) exitMeasureMode()
        if (isNoDitchPickMode) return
        enterNoDitchMode()
    }

    private fun openAddGutterFlow() {
        isMultiGutterSession = true
        showAddGutterList()
    }

    private fun showAddGutterList() {
        val sheet = AddGutterListBottomSheet().also { it.drafts = multiGutterSessionCoordinator.drafts() }
        addGutterListSheet = sheet
        // The add-list is not an editing surface. Keep the scope-search layer
        // aligned with the main map layer toggle so a return from Inspect does
        // not immediately hide the freshly reloaded gutter segments.
        scopeGutterPolylineController.setVisible(mapOverlayController.currentState().showPlan)
        sheet.show(childFragmentManager, "AddGutterListBottomSheet")
        mainBlockingUiController.setTargetPanelVisible(true)
    }

    private fun returnToMultiGutterListAfterUploadFailure() {
        if (!isMultiGutterSession) {
            activeSheet?.dismissAllowingStateLoss()
            activeSheet = null
            return
        }
        if (!isAdded) return
        activeSheet?.onWaypointsChanged = null
        activeSheet?.dismissAllowingStateLoss()
        activeSheet = null
        currentSessionResumedFromDraft = true
        showAddGutterList()
    }

    override fun onAddGutterListAdd() {
        val item = multiGutterSessionCoordinator.addItem()
        addGutterListSheet?.dismissAllowingStateLoss()
        addGutterListSheet = null
        mainBlockingUiController.setTargetPanelVisible(false)
        currentSessionResumedFromDraft = false
        gutterSessionUiCoordinator.startAddSession(
            isOfflineMainMode = isOfflineMainMode,
            hooks = buildSessionUiHooks(),
            requestedDraftId = item.draftId
        )
    }

    override fun onAddGutterListSelect(draft: GutterSessionDraft) {
        addGutterListSheet?.dismissAllowingStateLoss()
        addGutterListSheet = null
        mainBlockingUiController.setTargetPanelVisible(false)
        currentSessionResumedFromDraft = true
        gutterSessionUiCoordinator.resumeDraft(
            draft = draft,
            isOfflineMainMode = isOfflineMainMode,
            hooks = buildSessionUiHooks()
        )
    }

    override fun onAddGutterListConfirmedClose() {
        draftCoordinator.finalizeDrafts(multiGutterSessionCoordinator.drafts())
        multiGutterSessionCoordinator.clearSession()
        isMultiGutterSession = false
        addGutterListSheet = null
        restoreMainUiAfterSheetClosed()
    }

    override fun onAddGutterListCloseCancelled() {
        // The swipe already dismissed the old sheet; cancel the close by reopening its draft list.
        addGutterListSheet = null
        showAddGutterList()
    }

    private fun buildSessionUiHooks(): GutterSessionUiCoordinator.Hooks {
        return GutterSessionUiCoordinator.Hooks(
            isHostFinishing = { false },
            prepareForNewMapSession = {
                gutterMapController.clearPreviewLayer()
                clearWorkingMarkers()
                fitCameraToAllGutters()
                isInEditingMode = true
                mainBlockingUiController.setMainButtonsEnabled(false)
                scopeGutterPolylineController.clear()
                submittedPolylines.forEach { it.remove() }
                submittedPolylines.clear()
            },
            prepareForResumedMapSession = {
                activeSheet?.onWaypointsChanged = null
                activeSheet?.dismissAllowingStateLoss()
                activeSheet = null
                gutterMapController.clearPreviewLayer()
                clearWorkingMarkers()
                isInEditingMode = true
                mainBlockingUiController.setMainButtonsEnabled(false)
                scopeGutterPolylineController.clear()
                submittedPolylines.forEach { it.remove() }
                submittedPolylines.clear()
            },
            bindSheet = { sheet, initialWaypointCount -> bindAddGutterSheet(sheet, initialWaypointCount) },
            showSheet = { sheet -> sheet.show(childFragmentManager, AddGutterBottomSheet.TAG) },
            onMapSessionReady = { draftId, isOffline, sheet ->
                currentSessionDraftId = draftId
                currentSessionIsOffline = isOffline
                activeSheet = sheet
                if (!isMultiGutterSession) {
                    draftCoordinator.ensureDraftExists(
                        draftId = draftId,
                        waypoints = sheet.getWaypoints(),
                        spiTyp = sheet.getSelectedSpiTypCode(),
                        isOffline = isOffline,
                        isCurve = sheet.isCurveMode(),
                        workflowOwnership = com.example.taoyuangutter.pending.WORKFLOW_LEGACY_SINGLE
                    )
                }
            },
            onResumedWaypointsReady = { waypoints ->
                currentWaypoints = waypoints
                refreshWorkingLayer(waypoints)
            },
            onRefitRequested = { waypoints ->
                mapCameraController.fitCameraToWaypoints(waypoints, bottomOffsetRatio = 0.5, resetPaddingAfter = false)
            },
            onReloadRequested = { loadGuttersByViewport() }
        )
    }

    private fun bindAddGutterSheet(sheet: AddGutterBottomSheet, initialWaypointCount: Int = 0) {
        mainBlockingUiController.setTargetPanelVisible(true)
        gutterSheetSessionBinder.bind(
            sheet = sheet,
            config = GutterSheetSessionBinder.Config(initialWaypointCount = initialWaypointCount, refitOnGrowth = true),
            hooks = GutterSheetSessionBinder.Hooks(
                onWaypointsUpdated = { waypoints ->
                    currentWaypoints = waypoints
                    refreshWorkingLayer(waypoints)
                    mainBlockingUiController.setMainButtonsEnabled(false)
                },
                onWaypointsCleared = {
                    if (!isAddFormHandoffActive) {
                        currentSessionDraftId?.let { draftCoordinator.deleteDraftIfEffectivelyEmpty(it) }
                        currentSessionDraftId = null
                        currentSessionResumedFromDraft = false
                        isInEditingMode = false
                        mapCameraController.setPersistentBottomInset(0)
                        gutterMapController.clearPreviewLayer()
                        activeSheet = null
                        restoreMainUiAfterSheetClosed()
                        if (!isOfflineMainMode) loadGuttersByViewport(showFeedback = true) else refreshWorkingLayer(emptyList())
                        if (isMultiGutterSession && isAdded) {
                            showAddGutterList()
                        }
                    }
                },
                onAutoSaveRequested = { waypoints -> autoSaveSessionDraft(waypoints) },
                onRefitRequested = { waypoints ->
                    mapCameraController.fitCameraToWaypoints(waypoints, bottomOffsetRatio = 0.5, resetPaddingAfter = false)
                }
            )
        )
    }

    private fun openInspectForm(waypointIndex: Int, wp: Waypoint, latLng: LatLng) {
        mapCameraController.moveCameraToLatLngOffset(latLng, 0.75, mapCameraController.zoomForGutterSize(wp.basicData))
        val state = mapOverlayController.currentState()
        val intent = gutterFormNavigator.buildInspectIntent(
            waypointIndex = waypointIndex,
            waypoint = wp,
            latLng = latLng,
            wmtsLayer = currentWmtsLayer(),
            hostLastLocation = lastKnownLocation,
            referencePoints = if (isReferenceRouteActive) referenceRoutePoints else emptyList(),
            showPlan = state.showPlan,
            showWaterOld = state.showWaterOld,
            showPossible = state.showPossible,
            showRegion = state.showRegion
        )
        gutterFormLauncher.launch(intent)
    }

    private fun openAddForm(
        currentIndex: Int,
        wp: Waypoint,
        latLng: LatLng?,
        isEditMode: Boolean = false,
        submittedDraftReadOnly: Boolean = false,
        useCurrentLocationForInitialMap: Boolean = false
    ) {
        latLng?.let {
            mapCameraController.moveCameraToLatLngOffset(
                it,
                0.75,
                mapCameraController.zoomForGutterSize(wp.basicData)
            )
        }
        val state = mapOverlayController.currentState()
        val sessionDraftId = ensureCurrentSessionDraftId()
        val launch = gutterFormNavigator.buildAddIntent(
            currentWaypoints = currentWaypoints,
            currentIndex = currentIndex,
            waypoint = wp,
            isEditMode = isEditMode,
            currentSessionDraftId = sessionDraftId,
            submittedDraftReadOnly = submittedDraftReadOnly,
            useCurrentLocationForInitialMap = useCurrentLocationForInitialMap,
            wmtsLayer = currentWmtsLayer(),
            sessionIsOffline = currentSessionIsOffline,
            hostLastLocation = lastKnownLocation,
            referencePoints = if (isReferenceRouteActive) referenceRoutePoints else emptyList(),
            showPlan = state.showPlan,
            showWaterOld = state.showWaterOld,
            showPossible = state.showPossible,
            showRegion = state.showRegion
        )
        currentSessionDraftId = launch.draftId
        gutterFormLauncher.launch(launch.intent)
    }

    private fun ensureCurrentSessionDraftId(): Long {
        currentSessionDraftId?.let { return it }
        return System.currentTimeMillis().also { currentSessionDraftId = it }
    }

    private fun currentWmtsLayer(): String = mapOverlayController.currentLayer()

    private fun openInspectBottomSheet(polyline: Polyline): Boolean {
        if (measureManager?.isMeasuring == true) return false
        if (isInspecting) return false
        val token = LoginActivity.getSavedToken(requireContext()) ?: return false
        val start = inspectFlowCoordinator.prepareStart(polyline) ?: return false
        isInspecting = true
        isInEditingMode = true
        lockInspectUi()
        mainBlockingUiController.setInspectLoading(true, "載入側溝資料中…")
        fitInspectRouteAboveSheet(start.routeWaypoints)
        lifecycleScope.launch {
            try {
                when (val result = inspectFlowCoordinator.load(start, token)) {
                    is ApiResult.Success -> {
                        scopeGutterPolylineController.clear()
                        submittedPolylines.forEach { it.remove() }
                        submittedPolylines.clear()
                        inspectPreviewIntent = Intent(result.data.intent)
                        shouldReturnToInspectPreview = false
                        inspectWaypoints = buildInspectWaypoints(result.data.nodeDetailsList)
                        currentWaypoints = inspectWaypoints
                        val isCurve = result.data.ditch.isCurve?.trim() == "1" ||
                            result.data.ditch.isCurve?.trim()?.equals("true", true) == true
                        referenceRoutePoints = start.routeWaypoints.mapNotNull { it.latLng }
                        isReferenceRouteActive = false
                        refreshWorkingLayer(inspectWaypoints, isCurve)
                        activeSheet?.hideSelf()
                        mainBlockingUiController.setInspectLoading(false)
                        val launched = launchInspectSafely(result.data.intent)
                        if (!launched) {
                            restoreSearchInspectState()
                            isInspecting = false
                            isInEditingMode = false
                            inspectPreviewIntent = null
                            shouldReturnToInspectPreview = false
                            restoreMainMapViewport()
                            clearReferenceRoute()
                            gutterMapController.clearPreviewLayer()
                            clearWorkingMarkers()
                            unlockInspectUiIfIdle()
                            loadGuttersByViewport(showFeedback = true)
                        }
                    }
                    is ApiResult.Error -> {
                        restoreSearchInspectState()
                        isInspecting = false
                        isInEditingMode = false
                        inspectPreviewIntent = null
                        shouldReturnToInspectPreview = false
                        restoreMainMapViewport()
                        unlockInspectUiIfIdle()
                        if (authExpiredHandler.handleIfAuthExpired(result)) return@launch
                        Toast.makeText(requireContext(), if (result.message == "查無側溝資料") getString(R.string.msg_no_line_data) else "查詢失敗(${result.code}): ${result.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } finally {
                mainBlockingUiController.setInspectLoading(false)
            }
        }
        return true
    }

    private fun inspectSearchResult(spiNum: String) {
        if (isInspecting || measureManager?.isMeasuring == true) return
        val alreadyDrawn = scopeGutterPolylineController.hasDrawableLine(spiNum)
        if (!alreadyDrawn) {
            val feature = searchFeatures.firstOrNull { it.properties?.spiNum?.trim() == spiNum }
                ?.takeIf(ScopeFeatureGeometry::isDrawable)
                ?: return
            scopeGutterPolylineController.drawFeatures(
                features = listOf(feature),
                savedGroupId = LoginActivity.getSavedGroupId(requireContext())
            )
        }
        val polyline = scopeGutterPolylineController.googlePolyline(spiNum)
            ?: run {
                if (!alreadyDrawn) scopeGutterPolylineController.remove(spiNum)
                return
            }
        val points = scopeGutterPolylineController.points(spiNum).orEmpty()
        val layerWasVisible = mapOverlayController.currentState().showPlan
        val previousColor = scopeGutterPolylineController.innerColor(spiNum) ?: polyline.color
        pendingSearchInspect = PendingSearchInspect(
            spiNum = spiNum,
            layerWasVisible = layerWasVisible,
            previousColor = previousColor,
            temporaryLine = !alreadyDrawn
        )
        if (!layerWasVisible) scopeGutterPolylineController.setVisible(true)
        scopeGutterPolylineController.setInnerColor(
            spiNum,
            ContextCompat.getColor(requireContext(), R.color.colorPrimary)
        )
        filterSheet?.dismissAllowingStateLoss()
        mapCameraController.fitCameraToWaypoints(
            points.mapIndexed { index, point ->
                Waypoint(WaypointType.NODE, "$spiNum-$index", point)
            },
            bottomOffsetRatio = 0.45,
            maxZoom = 19f
        )
        if (!openInspectBottomSheet(polyline)) restoreSearchInspectState()
    }

    private fun restoreSearchInspectState() {
        val snapshot = pendingSearchInspect ?: return
        if (snapshot.temporaryLine) {
            scopeGutterPolylineController.remove(snapshot.spiNum)
        } else {
            scopeGutterPolylineController.setInnerColor(snapshot.spiNum, snapshot.previousColor)
        }
        scopeGutterPolylineController.setVisible(snapshot.layerWasVisible)
        pendingSearchInspect = null
    }

    private fun launchInspectSafely(intent: Intent): Boolean {
        if (!lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED)) return false
        return runCatching { inspectLauncher.launch(intent); true }.getOrElse { false }
    }

    private fun handleAddSheetActivityResult(result: androidx.activity.result.ActivityResult) {
        when {
            result.resultCode == GutterFormActivity.RESULT_SUBMITTED_READ_ONLY_RETURN -> {
                resetHighlightedMarker()
                pendingWaypointFormIndex = -1
                activeSheet?.showSelf()
            }
            result.resultCode == Activity.RESULT_OK && pendingWaypointFormIndex >= 0 -> {
                val data = result.data
                val returnedDraftId = data?.getLongExtra(GutterFormActivity.EXTRA_SESSION_DRAFT_ID, 0L) ?: 0L
                if (returnedDraftId > 0L) currentSessionDraftId = returnedDraftId
                val resultLat = data?.getDoubleExtra(GutterFormActivity.RESULT_LATITUDE, Double.NaN) ?: Double.NaN
                val resultLng = data?.getDoubleExtra(GutterFormActivity.RESULT_LONGITUDE, Double.NaN) ?: Double.NaN
                val fallbackLatLng = currentWaypoints.getOrNull(pendingWaypointFormIndex)?.latLng
                val effectiveLat = if (!resultLat.isNaN()) resultLat else fallbackLatLng?.latitude ?: Double.NaN
                val effectiveLng = if (!resultLng.isNaN()) resultLng else fallbackLatLng?.longitude ?: Double.NaN
                if (!effectiveLat.isNaN() && !effectiveLng.isNaN()) {
                    activeSheet?.updateWaypointLocation(pendingWaypointFormIndex, LatLng(effectiveLat, effectiveLng))
                }
                val rawData = GutterFormContract.readResultData(result.data)
                lifecycleScope.launch {
                    val newData = PhotoUriStore.normalizeBasicDataPhotoUris(requireContext(), rawData, prefix = "GUTTER_EXT_")
                    activeSheet?.updateWaypointBasicData(pendingWaypointFormIndex, newData)
                    currentWaypoints = activeSheet?.getWaypoints() ?: currentWaypoints
                    refreshWorkingForEditFlow(currentWaypoints)
                    resetHighlightedMarker()
                    pendingWaypointFormIndex = -1
                    activeSheet?.showSelf()
                    if (currentWaypoints.isNotEmpty()) {
                        mapCameraController.fitCameraToWaypoints(currentWaypoints, bottomOffsetRatio = 0.52, resetPaddingAfter = false)
                    }
                }
            }
            result.resultCode == Activity.RESULT_CANCELED -> {
                resetHighlightedMarker()
                pendingWaypointFormIndex = -1
                activeSheet?.showSelf()
                currentWaypoints = activeSheet?.getWaypoints() ?: currentWaypoints
                refreshWorkingForEditFlow(currentWaypoints)
            }
            else -> {
                activeSheet?.showSelf()
            }
        }
    }

    private fun handleInspectSheetActivityResult(result: androidx.activity.result.ActivityResult) {
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val returnedDraftId = data?.getLongExtra(GutterFormActivity.EXTRA_SESSION_DRAFT_ID, 0L) ?: 0L
            if (returnedDraftId > 0L) currentSessionDraftId = returnedDraftId
            val idx = data?.getIntExtra(GutterFormActivity.RESULT_WAYPOINT_INDEX, -1) ?: -1
            if (idx >= 0) {
                val rawData = GutterFormContract.readResultData(data)
                lifecycleScope.launch {
                    val newData = PhotoUriStore.normalizeBasicDataPhotoUris(requireContext(), rawData, prefix = "GUTTER_EXT_")
                    inspectWaypoints.getOrNull(idx)?.basicData = newData
                }
            }
        }
        inspectSheet?.showSelf()
        fitInspectRouteAboveSheet(inspectWaypoints)
    }

    private fun handleInspectEditResult(data: Intent?) {
        val json = data?.getStringExtra(GutterInspectActivity.EXTRA_RESULT_WAYPOINTS_JSON) ?: return
        val spiNum = data.getStringExtra(GutterInspectActivity.EXTRA_RESULT_SPI_NUM) ?: ""
        val spiTyp = data.getStringExtra(GutterInspectActivity.EXTRA_RESULT_SPI_TYP) ?: ""
        val spiState = data.getStringExtra(GutterInspectActivity.EXTRA_RESULT_SPI_STATE) ?: ""
        initialSpiState = spiState
        val isCurveRaw = data.getStringExtra(GutterInspectActivity.EXTRA_RESULT_IS_CURVE) ?: "0"
        val isCurve = isCurveRaw.trim() == "1" || isCurveRaw.trim().equals("true", true)
        val oldSheet = childFragmentManager.findFragmentByTag(AddGutterBottomSheet.TAG) as? AddGutterBottomSheet
        oldSheet?.onWaypointsChanged = null
        oldSheet?.dismissAllowingStateLoss()
        childFragmentManager.executePendingTransactions()
        activeSheet = null
        val wpsType = object : com.google.gson.reflect.TypeToken<List<WaypointSnapshot>>() {}.type
        val snapshots: List<WaypointSnapshot> = try { Gson().fromJson(json, wpsType) } catch (_: Exception) { emptyList() }
        val wps = snapshots.map {
            val wpType = WaypointType.entries.firstOrNull { t -> t.name == it.type } ?: WaypointType.NODE
            val latLng = if (it.latitude != null && it.longitude != null) LatLng(it.latitude, it.longitude) else null
            Waypoint(wpType, it.label, latLng, it.basicData, it.uid.ifBlank { it.basicData["_nodeId"] ?: "${wpType.name}_${it.label}" })
        }
        currentSessionDraftId = null
        currentSessionResumedFromDraft = false
        shouldReturnToInspectPreview = true
        isInEditingMode = true
        scopeGutterPolylineController.clear()
        submittedPolylines.forEach { it.remove() }
        submittedPolylines.clear()
        editLatLngSnapshot = buildLatLngSnapshot(wps)
        hasShownEditPolyline = false
        val sheet = AddGutterBottomSheet.newInstanceForEdit(wps, spiNum, isCurve, spiTyp)
        var lastWaypointsSize = wps.size
        sheet.onWaypointsChanged = { updated ->
            if (updated == null) {
                restoreMainMapViewport()
                activeSheet = null
                shouldReturnToInspectPreview = false
                isInEditingMode = false
                clearReferenceRoute()
                gutterMapController.clearPreviewLayer()
                clearWorkingMarkers()
                unlockInspectUiIfIdle()
                loadGuttersByViewport(showFeedback = true)
            } else {
                val shouldRefit = updated.size > lastWaypointsSize
                lastWaypointsSize = updated.size
                currentWaypoints = updated.toMutableList()
                refreshWorkingForEditFlow(updated)
                autoSaveSessionDraft(updated)
                if (shouldRefit) {
                    mapCameraController.fitCameraToWaypoints(updated, bottomOffsetRatio = 0.5, resetPaddingAfter = false)
                }
            }
        }
        activeSheet = sheet
        sheet.show(childFragmentManager, AddGutterBottomSheet.TAG)
        mainBlockingUiController.setTargetPanelVisible(true)
        currentWaypoints = wps.toMutableList()
        refreshWorkingMarkers(wps)
        fitInspectRouteAboveSheet(wps)
    }

    private fun toggleMeasureMode() {
        val mgr = measureManager ?: return
        if (mgr.isMeasuring) exitMeasureMode() else enterMeasureMode()
    }

    private fun installNormalMapClickListener() {
        googleMap?.setOnMapClickListener { latLng -> handleMainMapTap(latLng) }
    }

    private fun enterMeasureMode() {
        if (measureSource == null) {
            val listSheet = addGutterListSheet
            val editSheet = activeSheet
            if (listSheet != null && listSheet.isAdded) {
                measureSource = MeasureSource.LIST
                measureSourceList = listSheet
                listSheet.hideForMeasure { enterMeasureMode() }
                return
            }
            if (editSheet != null && editSheet.isAdded) {
                measureSource = MeasureSource.EDIT
                measureSourceEdit = editSheet
                editSheet.hideSelf { enterMeasureMode() }
                return
            }
        }
        measureBackCallback.isEnabled = measureSource != null
        measureModeUiController.enter(measureManager)
    }

    private fun exitMeasureMode() {
        if (measureManager?.isMeasuring != true && measureSource == null) return
        val source = measureSource
        measureModeUiController.exit(measureManager)
        installNormalMapClickListener()
        when (source) {
            MeasureSource.LIST -> {
                scopeGutterPolylineController.setVisible(mapOverlayController.currentState().showPlan)
                measureSourceList?.showAfterMeasure()
            }
            MeasureSource.EDIT -> measureSourceEdit?.showSelf()
            null -> Unit
        }
        measureSource = null
        measureSourceList = null
        measureSourceEdit = null
        measureBackCallback.isEnabled = false
        mainBlockingUiController.setTargetPanelVisible(source != null)
    }
    private fun updateMeasureDistanceDisplay(meters: Double?) { measureModeUiController.updateDistanceDisplay(meters) }

    private fun enterNoDitchMode() {
        isNoDitchPickMode = true
        noDitchPickedLatLng = null
        clearNoDitchMarker()
        noDitchModeUiController.enter()
        noDitchModeUiController.setPickedLatLng(null)
        setNoDitchMapClickListenerEnabled(true)
    }

    private fun exitNoDitchMode() {
        isNoDitchPickMode = false
        setNoDitchMapClickListenerEnabled(false)
        noDitchPickedLatLng = null
        clearNoDitchMarker()
        noDitchModeUiController.exit()
    }

    private fun resetNoDitchPick() {
        noDitchPickedLatLng = null
        clearNoDitchMarker()
        noDitchModeUiController.setPickedLatLng(null)
        if (isNoDitchPickMode) setNoDitchMapClickListenerEnabled(true)
    }

    private fun submitNoDitch(note: String) {
        val latLng = noDitchPickedLatLng ?: return
        val token = LoginActivity.getSavedToken(requireContext())
        if (token.isNullOrEmpty()) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.no_ditch_mode_title))
                .setMessage(getString(R.string.msg_not_logged_in))
                .setPositiveButton(android.R.string.ok, null)
                .show()
            return
        }
        noDitchModeUiController.setSubmitting(true)
        lifecycleScope.launch {
            val result = gutterRepository.storeNoDitch(latitude = latLng.latitude, longitude = latLng.longitude, note = note, token = token)
            noDitchModeUiController.setSubmitting(false)
            when (result) {
                is ApiResult.Success -> {
                    val message = result.data.message ?: getString(R.string.msg_submit_success)
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle(getString(R.string.no_ditch_mode_title))
                        .setMessage(message)
                        .setPositiveButton(android.R.string.ok) { _, _ -> exitNoDitchMode() }
                        .show()
                }
                is ApiResult.Error -> {
                    if (authExpiredHandler.handleIfAuthExpired(result)) return@launch
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle(getString(R.string.no_ditch_mode_title))
                        .setMessage(result.message)
                        .setPositiveButton(android.R.string.ok, null)
                        .show()
                }
            }
        }
    }

    private fun setNoDitchMapClickListenerEnabled(enabled: Boolean) { isNoDitchPickClickEnabled = enabled }

    private fun handleMainMapTap(latLng: LatLng) {
        if (isNoDitchPickClickEnabled && isNoDitchPickMode && noDitchPickedLatLng == null) {
            onNoDitchLatLngPicked(latLng)
            return
        }
        if (!isNoDitchPickMode && mapOverlayController.currentState().showNoDitchPoints) {
            fetchAndShowNoDitchPointNoteAt(latLng, showNoNoteToast = false)
        }
    }

    private fun onNoDitchLatLngPicked(latLng: LatLng) {
        val map = googleMap ?: return
        noDitchPickedLatLng = latLng
        clearNoDitchMarker()
        noDitchMarker = map.addMarker(
            com.google.android.gms.maps.model.MarkerOptions()
                .position(latLng)
                .icon(buildNoDitchMarkerIcon())
                .anchor(0.5f, 1.0f)
        )
        setNoDitchMapClickListenerEnabled(false)
        noDitchModeUiController.setPickedLatLng(latLng)
    }

    private fun clearNoDitchMarker() {
        noDitchMarker?.remove()
        noDitchMarker = null
    }

    private fun buildNoDitchMarkerIcon(): com.google.android.gms.maps.model.BitmapDescriptor {
        val drawable = ContextCompat.getDrawable(requireContext(), R.drawable.ic_noditch_pin)
            ?: return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)
        val sizePx = (60f * resources.displayMetrics.density).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    private fun loadNoDitchPointsForVisibleArea() {
        val map = googleMap ?: return
        val bounds = map.projection.visibleRegion.latLngBounds
        val bbox = buildNoDitchPointsWfsBbox(bounds)
        lifecycleScope.launch {
            try {
                val response = GutterApiClient.instance.getNoDitchPointsByBbox(bbox = bbox)
                if (response.isSuccessful) {
                    val features = response.body()?.features ?: emptyList()
                    updateNoDitchPointsMarkers(features.map {
                        val lat = if (it.properties.latitude != 0.0) it.properties.latitude else it.geometry.coordinates.getOrNull(1) ?: 0.0
                        val lng = if (it.properties.longitude != 0.0) it.properties.longitude else it.geometry.coordinates.getOrNull(0) ?: 0.0
                        NoDitchPoint(id = it.id, latitude = lat, longitude = lng, note = it.properties.note)
                    })
                }
            } catch (e: Exception) {
                android.util.Log.e("MapWorkspaceFragment", "Failed to load no ditch points", e)
            }
        }
    }

    private fun updateNoDitchPointsMarkers(points: List<NoDitchPoint>) {
        val map = googleMap ?: return
        noDitchPointsMarkers.forEach { it.remove() }
        noDitchPointsMarkers.clear()
        points.forEach { point ->
            val marker = map.addMarker(
                com.google.android.gms.maps.model.MarkerOptions()
                    .position(point.latLng)
                    .icon(buildNoDitchPointIcon())
                    .anchor(0.5f, 1.0f)
                    .title(point.note ?: "無側溝點位")
            )
            marker?.tag = point
            marker?.let { noDitchPointsMarkers.add(it) }
        }
        noDitchPoints = points.toMutableList()
    }

    private fun clearNoDitchPointsMarkers() {
        noDitchPointsMarkers.forEach { it.remove() }
        noDitchPointsMarkers.clear()
        noDitchPoints.clear()
    }

    private fun buildNoDitchPointIcon(): com.google.android.gms.maps.model.BitmapDescriptor {
        val drawable = ContextCompat.getDrawable(requireContext(), R.drawable.ic_noditch_point)
            ?: return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)
        val sizePx = (20f * resources.displayMetrics.density).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    private fun buildNoDitchPointsWfsBbox(bounds: com.google.android.gms.maps.model.LatLngBounds): String {
        val sw = bounds.southwest
        val ne = bounds.northeast
        return "${sw.longitude},${sw.latitude},${ne.longitude},${ne.latitude},EPSG:4326"
    }

    private fun buildNoDitchPointsWmsBbox(bounds: com.google.android.gms.maps.model.LatLngBounds): String {
        val sw = bounds.southwest
        val ne = bounds.northeast
        return "${sw.latitude},${sw.longitude},${ne.latitude},${ne.longitude}"
    }

    private fun fetchAndShowNoDitchPointNote(marker: com.google.android.gms.maps.model.Marker) {
        fetchAndShowNoDitchPointNoteAt(marker.position, showNoNoteToast = true)
    }

    private fun fetchAndShowNoDitchPointNoteAt(targetLatLng: LatLng, showNoNoteToast: Boolean) {
        val nearbyPoint = NoDitchPointHitTester.findNearest(
            targetLatLng = targetLatLng,
            candidates = noDitchPoints,
            radiusMeters = noDitchTapRadiusMeters()
        )
        if (nearbyPoint != null) {
            showNoDitchPointNote(nearbyPoint.note, showNoNoteToast)
            return
        }

        val map = googleMap ?: return
        val bounds = map.projection.visibleRegion.latLngBounds
        val mapView = binding.map
        val width = mapView.width
        val height = mapView.height
        if (width <= 0 || height <= 0) return
        val bbox = buildNoDitchPointsWmsBbox(bounds)
        val screenPoint = map.projection.toScreenLocation(targetLatLng)
        lifecycleScope.launch {
            try {
                val response = GutterApiClient.instance.getNoDitchPointsFeatureInfo(
                    bbox = bbox,
                    width = width,
                    height = height,
                    i = screenPoint.x,
                    j = screenPoint.y,
                    featureCount = 10
                )
                if (!response.isSuccessful) return@launch
                val note = response.body()?.features?.asSequence()?.mapNotNull { it.properties.note }?.firstOrNull()
                showNoDitchPointNote(note, showNoNoteToast)
            } catch (e: Exception) {
                android.util.Log.e("MapWorkspaceFragment", "Failed to fetch no ditch point note", e)
            }
        }
    }

    private fun noDitchTapRadiusMeters(): Float {
        val zoom = googleMap?.cameraPosition?.zoom ?: 16f
        return when {
            zoom >= 19f -> 8f
            zoom >= 18f -> 12f
            zoom >= 17f -> 18f
            else -> 28f
        }
    }

    private fun showNoDitchPointNote(note: String?, showNoNoteToast: Boolean) {
        if (note.isNullOrBlank()) {
            if (showNoNoteToast) Toast.makeText(requireContext(), "此點位無備註", Toast.LENGTH_SHORT).show()
            return
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("無側溝點位備註")
            .setMessage(note)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun lockInspectUi() {
        isInspectUiLocked = true
        mainBlockingUiController.setMainButtonsEnabled(false)
    }

    private fun unlockInspectUiIfIdle() {
        if (activeSheet != null || inspectSheet != null || isInspecting || measureManager?.isMeasuring == true) {
            mainBlockingUiController.setMainButtonsEnabled(false)
            return
        }
        isInspectUiLocked = false
        mainBlockingUiController.setTargetPanelVisible(false)
        mainBlockingUiController.setMainButtonsEnabled(true)
        consumePendingForceReloadIfPossible()
    }

    private fun setMainButtonsEnabledRespectingInspectLock(enabled: Boolean) {
        if (enabled && isInspectUiLocked) {
            mainBlockingUiController.setMainButtonsEnabled(false)
        } else {
            mainBlockingUiController.setMainButtonsEnabled(enabled)
        }
    }

    private fun restoreMainUiAfterSheetClosed() {
        if (mainBlockingUiController.isBusyBlocking()) {
            mainBlockingUiController.setMainButtonsEnabled(false)
            return
        }
        if (activeSheet != null || inspectSheet != null || isInspecting || measureManager?.isMeasuring == true) {
            mainBlockingUiController.setMainButtonsEnabled(false)
            return
        }
        isInspectUiLocked = false
        mainBlockingUiController.setTargetPanelVisible(false)
        mainBlockingUiController.setMainButtonsEnabled(true)
        consumePendingForceReloadIfPossible()
    }

    private fun showPendingDraftsSheet() {
        if (isInspectUiLocked || isInspecting || shouldReturnToInspectPreview) return
        gutterSessionUiCoordinator.showPendingDrafts { draft -> resumePendingDraft(draft) }
    }

    private fun resumePendingDraft(draft: GutterSessionDraft) {
        currentSessionResumedFromDraft = true
        gutterSessionUiCoordinator.resumeDraft(
            draft = draft,
            isOfflineMainMode = isOfflineMainMode,
            hooks = buildSessionUiHooks()
        )
    }

    private fun refreshWorkingLayer(waypoints: List<Waypoint>, isCurve: Boolean? = null) {
        gutterMapController.refreshWorkingLayer(waypoints = waypoints, isCurve = isCurve ?: activeSheet?.isCurveMode() == true)
    }

    private fun refreshWorkingMarkers(waypoints: List<Waypoint>) { gutterMapController.refreshWorkingMarkers(waypoints) }

    private fun refreshWorkingForEditFlow(waypoints: List<Waypoint>) {
        if (activeSheet == null || activeSheet?.isEditMode() != true) {
            refreshWorkingLayer(waypoints)
            return
        }
        val after = buildLatLngSnapshot(waypoints)
        if (!hasShownEditPolyline) {
            val before = editLatLngSnapshot
            val latLngChanged = before == null || after != before
            if (latLngChanged) {
                if (!isReferenceRouteActive && referenceRoutePoints.size >= 2) {
                    setReferenceRoute(referenceRoutePoints)
                }
                hasShownEditPolyline = true
            }
        }
        editLatLngSnapshot = after
        refreshWorkingLayer(waypoints)
    }

    private fun buildLatLngSnapshot(waypoints: List<Waypoint>): List<Pair<Long, Long>> {
        fun quantize(v: Double): Long = kotlin.math.round(v * 1_000_000.0).toLong()
        return waypoints.mapNotNull { it.latLng }.map { quantize(it.latitude) to quantize(it.longitude) }
    }

    private fun setReferenceRoute(points: List<LatLng>) {
        isReferenceRouteActive = true
        referenceRoutePoints = points
        gutterMapController.showReferenceRoute(points)
    }

    private fun clearReferenceRoute() {
        isReferenceRouteActive = false
        referenceRoutePoints = emptyList()
        gutterMapController.clearReferenceRoute()
    }

    private fun renderReferenceRouteIfActive() {
        if (!isReferenceRouteActive) return
        gutterMapController.showReferenceRoute(referenceRoutePoints)
    }

    private fun clearWorkingMarkers() {
        gutterMapController.clearWorkingMarkers()
        inspectMarkerController.clear()
    }

    private fun parseLooseBoolean(raw: String?): Boolean {
        val v = raw?.trim()?.lowercase()
        return when (v) {
            "1", "true", "t", "y", "yes" -> true
            else -> false
        }
    }

    private fun drawSubmittedGutter(waypoints: List<Waypoint>) {
        val map = googleMap ?: return
        val routePoints = waypoints.mapNotNull { it.latLng }
        if (routePoints.size < 2) return
        val polyline = map.addPolyline(
            PolylineOptions()
                .addAll(routePoints)
                .color(resolveGutterPolylineColor())
                .width(10f)
                .geodesic(true)
                .clickable(true)
        )
        polyline.tag = ArrayList(waypoints)
        submittedPolylines.add(polyline)
    }

    private fun buildInspectWaypoints(nodes: List<com.example.taoyuangutter.api.NodeDetails>): List<Waypoint> {
        return nodes.mapNotNull { node ->
            val lat = node.latitude?.toDoubleOrNull() ?: return@mapNotNull null
            val lng = node.longitude?.toDoubleOrNull() ?: return@mapNotNull null
            val type = when (node.nodeAttr) {
                "1" -> WaypointType.START
                "3" -> WaypointType.END
                else -> WaypointType.NODE
            }
            val label = when (type) {
                WaypointType.START -> "起點"
                WaypointType.END -> "終點"
                WaypointType.NODE -> "節點"
            }
            Waypoint(
                type = type,
                label = label,
                latLng = LatLng(lat, lng),
                basicData = hashMapOf(
                    "IS_PENDING_DEPLOY" to (if (parseLooseBoolean(node.isPendingDeploy)) "1" else "0"),
                    "is_virtual" to (if (parseLooseBoolean(node.isVirtual)) "1" else "0"),
                    "photo1ImgId" to (node.photoImage("1")?.id?.toString() ?: ""),
                    "photo2ImgId" to (node.photoImage("2")?.id?.toString() ?: ""),
                    "photo3ImgId" to (node.photoImage("3")?.id?.toString() ?: ""),
                    "photo1UploadState" to if (node.photoImage("1")?.id != null) "success" else "idle",
                    "photo2UploadState" to if (node.photoImage("2")?.id != null) "success" else "idle",
                    "photo3UploadState" to if (node.photoImage("3")?.id != null) "success" else "idle"
                ),
                uid = node.nodeId?.toString() ?: "${type.name}_${lat}_${lng}"
            )
        }
    }

    private fun resolveGutterPolylineColor(): Int = Color.parseColor("#562ECB")

    private fun highlightMarker(waypointIndex: Int) {
        val waypoints = if (inspectSheet != null) inspectWaypoints else currentWaypoints
        inspectMarkerController.highlightMarker(waypointIndex, waypoints)
    }

    private fun resetHighlightedMarker() {
        val waypoints = if (inspectSheet != null) inspectWaypoints else currentWaypoints
        inspectMarkerController.resetHighlightedMarker(waypoints)
    }

    private fun handleMainMapCameraMoveStarted(reason: Int) {
        when (reason) {
            GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE -> {
                isMainMapGestureActive = true
                mainMapLoadIndicatorController.prepareForNewOperation(currentMainMapZoom())
            }
            GoogleMap.OnCameraMoveStartedListener.REASON_API_ANIMATION,
            GoogleMap.OnCameraMoveStartedListener.REASON_DEVELOPER_ANIMATION -> isMainMapGestureActive = false
            else -> isMainMapGestureActive = false
        }
    }

    private fun handleMainMapCameraIdle() {
        val zoom = currentMainMapZoom()
        mainMapLoadIndicatorController.syncZoom(zoom)
        if (pendingLocationRecenterReload) {
            pendingLocationRecenterReload = false
            requestForceScopeReload("location recenter")
            return
        }
        if (isMainMapGestureActive) {
            isMainMapGestureActive = false
            requestUserInteractionScopeSearch()
            return
        }
        consumePendingForceReloadIfPossible()
    }

    private fun handleMainMapLocationUpdated(location: Location) {
        lastKnownLocation = location
        pendingLocationRecenterReload = true
        pendingUserLocationRecenter = false
    }

    private fun handleMainMapLocationRecenterFinished() {
        if (!pendingLocationRecenterReload) return
        pendingLocationRecenterReload = false
        requestForceScopeReload("location recenter finished")
    }

    private fun currentMainMapZoom(): Float = googleMap?.cameraPosition?.zoom ?: 0f

    private fun requestUserInteractionScopeSearch() {
        if (isOfflineMainMode) return
        val zoom = currentMainMapZoom()
        mainMapLoadIndicatorController.syncZoom(zoom)
        if (zoom < MAIN_MAP_SCOPE_SEARCH_MIN_ZOOM) {
            mainMapLoadIndicatorController.prepareForNewOperation(zoom)
            return
        }
        if (!canRunMainMapScopeQuery()) return
        scopeMapCoordinator.loadDebounced(
            scope = lifecycleScope,
            config = buildScopeLoadConfig(showFeedback = true),
            hooks = buildScopeLoadHooks(),
            debounceMs = GUTTER_LOAD_DEBOUNCE_MS
        )
    }

    private fun requestBackgroundScopeRefresh() {
        if (isOfflineMainMode) return
        val zoom = currentMainMapZoom()
        mainMapLoadIndicatorController.syncZoom(zoom)
        if (zoom < MAIN_MAP_SCOPE_SEARCH_MIN_ZOOM) {
            mainMapLoadIndicatorController.prepareForNewOperation(zoom)
            return
        }
        if (!canRunMainMapScopeQuery()) return
        scopeMapCoordinator.load(
            scope = lifecycleScope,
            config = buildScopeLoadConfig(showFeedback = false),
            hooks = buildScopeLoadHooks()
        )
    }

    private fun requestForceScopeReload(reason: String) {
        if (isOfflineMainMode) return
        val zoom = currentMainMapZoom()
        mainMapLoadIndicatorController.syncZoom(zoom)
        if (zoom < MAIN_MAP_SCOPE_SEARCH_MIN_ZOOM) {
            pendingForceReload = null
            forceReloadInFlightId = null
            mainMapLoadIndicatorController.prepareForNewOperation(zoom)
            return
        }
        val token = LoginActivity.getSavedToken(requireContext())
        if (token.isNullOrBlank()) return
        val request = PendingForceReload(id = ++nextForceReloadId, reason = reason)
        if (!canRunMainMapScopeQuery() || forceReloadInFlightId != null) {
            pendingForceReload = request
            return
        }
        pendingForceReload = null
        executeForceScopeReload(request)
    }

    private fun executeForceScopeReload(request: PendingForceReload) {
        forceReloadInFlightId = request.id
        val zoom = currentMainMapZoom()
        if (zoom < MAIN_MAP_SCOPE_SEARCH_MIN_ZOOM) {
            forceReloadInFlightId = null
            mainMapLoadIndicatorController.prepareForNewOperation(zoom)
            return
        }
        mainMapLoadIndicatorController.beginLoading(zoom)
        scopeMapCoordinator.load(
            scope = lifecycleScope,
            config = buildScopeLoadConfig(showFeedback = true),
            hooks = buildScopeLoadHooks()
        )
    }

    private fun consumePendingForceReloadIfPossible() {
        if (forceReloadInFlightId != null) return
        val pending = pendingForceReload ?: return
        if (currentMainMapZoom() < MAIN_MAP_SCOPE_SEARCH_MIN_ZOOM) return
        if (!canRunMainMapScopeQuery()) return
        pendingForceReload = null
        executeForceScopeReload(pending)
    }

    private fun canRunMainMapScopeQuery(): Boolean {
        val token = LoginActivity.getSavedToken(requireContext())
        return lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED) &&
            googleMap != null &&
            !token.isNullOrBlank() &&
            !mainBlockingUiController.isBusyBlocking() &&
            activeSheet == null &&
            !isInEditingMode &&
            inspectSheet == null &&
            !isInspecting &&
            !isInspectUiLocked &&
            !shouldReturnToInspectPreview
    }

    private fun loadGuttersByViewportDebounced() { requestUserInteractionScopeSearch() }
    private fun loadGuttersByViewport(showFeedback: Boolean = true) {
        if (showFeedback) requestForceScopeReload("legacy-visible-load") else requestBackgroundScopeRefresh()
    }

    private fun buildScopeLoadConfig(
        showFeedback: Boolean,
        filters: ScopeSearchFilters = appliedSearchFilters,
        isFilterOperation: Boolean = false,
        isClearOperation: Boolean = false
    ): ScopeMapCoordinator.Config {
        val pendingRequest = pendingFilterRequest
        val clearInProgress = isClearOperation || pendingRequest?.isClear == true
        return ScopeMapCoordinator.Config(
            isOfflineMode = isOfflineMainMode,
            isBlocked = isInEditingMode,
            token = LoginActivity.getSavedToken(requireContext()),
            showFeedback = showFeedback,
            filters = filters,
            preserveEmptyResults = hasRetainedSearchSnapshot && !clearInProgress,
            isFilterOperation = isFilterOperation || (pendingRequest != null && !pendingRequest.isClear),
            updateSearchResults = isFilterOperation || filters.hasAnyFilters() || hasRetainedSearchSnapshot || pendingRequest != null
        )
    }

    private fun buildScopeLoadHooks(): ScopeMapCoordinator.Hooks {
        return ScopeMapCoordinator.Hooks(
            onBeforeDraw = {
                submittedPolylines.forEach { it.remove() }
                submittedPolylines.clear()
            },
            onLoadingStarted = {
                mainMapLoadIndicatorController.beginLoading(currentMainMapZoom())
                if (appliedSearchFilters.hasAnyFilters()) {
                    isFilterSearchLoading = true
                    renderFilterSearchState()
                }
            },
            onLoadingFinished = {
                mainMapLoadIndicatorController.finishLoading(currentMainMapZoom())
                isFilterSearchLoading = false
                renderFilterSearchState()
                forceReloadInFlightId = null
                pendingInspectPreviewReload?.let { pending ->
                    pendingInspectPreviewReload = null
                    reopenInspectPreviewAfterUpdate(pending.spiNum, pending.waypoints, pending.token)
                }
                consumePendingForceReloadIfPossible()
            },
            onLoadingFailed = { _, message ->
                mainMapLoadIndicatorController.failLoading(currentMainMapZoom())
                isFilterSearchLoading = false
                val pendingRequest = pendingFilterRequest
                if (pendingRequest != null) {
                    restorePendingFilterRequestState()
                    showFilterSearchError(message)
                }
                renderFilterSearchState()
                forceReloadInFlightId = null
                consumePendingForceReloadIfPossible()
            },
            onAuthExpired = { _, message ->
                resetFilterState()
                authExpiredHandler.handleIfAuthExpired(
                    ApiResult.Error(
                        message = message,
                        code = 401
                    )
                ) {
                    saveWaypointsAsPendingDraft(currentWaypoints)
                }
            },
            onSilentError = { _, message -> android.util.Log.w("ScopeSearch", "查詢失敗: $message") },
            onResultsCommitted = { _, features, updateResults ->
                if (updateResults) {
                    searchFeatures = features
                    searchResults = GutterSearchResultMapper.fromFeatures(features)
                    hasRetainedSearchSnapshot = true
                    isFilterSearchLoading = false
                    pendingFilterRequest = null
                    renderFilterSearchState()
                }
            },
            onEmptySearchResult = {
                isFilterSearchLoading = false
                pendingFilterRequest = null
                renderFilterSearchState()
                Toast.makeText(
                    requireContext(),
                    getString(R.string.gutter_search_empty_result),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onFilterRequestFailed = { _, message ->
                isFilterSearchLoading = false
                restorePendingFilterRequestState()
                renderFilterSearchState()
                showFilterSearchError(message)
            }
        )
    }

    private fun fitCameraToAllGutters() {
        mapCameraController.fitCameraToTaggedPolylines(submittedPolylines)
    }

    private fun persistServerIdsIntoDraft(
        spiNum: String?,
        waypoints: List<Waypoint>,
        nodes: List<DitchNode>
    ): Pair<List<Waypoint>, Long?> {
        val resolvedSpiNum = spiNum?.takeIf { it.isNotBlank() }
            ?: waypoints.firstOrNull { it.type == WaypointType.START }?.basicData?.get("SPI_NUM")
        val updatedWaypoints = StoreDitchResponseWaypointMapper
            .apply(waypoints, nodes)
            .map { waypoint ->
                waypoint.copy(basicData = HashMap(waypoint.basicData).apply {
                    if (!resolvedSpiNum.isNullOrBlank()) put("SPI_NUM", resolvedSpiNum)
                })
            }
        val saveResult = draftCoordinator.autoSaveSessionDraft(
            waypoints = updatedWaypoints,
            currentSessionDraftId = currentSessionDraftId,
            spiTyp = resolveCurrentSessionSpiTyp(updatedWaypoints),
            isOffline = currentSessionIsOffline,
            isCurve = activeSheet?.isCurveMode() ?: false,
            workflowOwnership = if (isMultiGutterSession) WORKFLOW_MULTI_GUTTER else com.example.taoyuangutter.pending.WORKFLOW_LEGACY_SINGLE
        )
        val savedDraftId = saveResult?.draftId ?: currentSessionDraftId
        currentSessionDraftId = savedDraftId
        return updatedWaypoints to savedDraftId
    }

    private fun resolveCurrentSessionSpiTyp(waypoints: List<Waypoint>): String? {
        return activeSheet?.getSelectedSpiTypCode()
            ?: waypoints.firstOrNull { it.type == WaypointType.START }?.basicData?.get("SPI_TYP")
            ?: waypoints.firstOrNull { it.type == WaypointType.START }?.basicData?.get("NODE_TYP")
    }

    private fun autoSaveSessionDraft(waypoints: List<Waypoint>) {
        val result = draftCoordinator.autoSaveSessionDraft(
            waypoints = waypoints,
            currentSessionDraftId = currentSessionDraftId,
            spiTyp = resolveCurrentSessionSpiTyp(waypoints),
            isOffline = currentSessionIsOffline,
            isCurve = activeSheet?.isCurveMode() ?: false,
            workflowOwnership = if (isMultiGutterSession) WORKFLOW_MULTI_GUTTER else com.example.taoyuangutter.pending.WORKFLOW_LEGACY_SINGLE
        ) ?: return
        currentSessionDraftId = result.draftId
    }

    private fun saveWaypointsAsPendingDraft(waypoints: List<Waypoint>) {
        autoSaveSessionDraft(waypoints)
    }

    private fun finalizePhotoUploadFlow(
        spiNum: String?,
        persistedWaypoints: List<Waypoint>,
        nodes: List<DitchNode>,
        pendingDraftId: Long?,
        token: String,
        originalWaypoints: List<WaypointSnapshot>? = null,
        skipPhotoUpload: Boolean = false
    ) {
        lifecycleScope.launch {
            try {
                val uploadWaypoints = PhotoUploadCandidateResolver.resolve(
                    waypoints = persistedWaypoints,
                    originalWaypoints = originalWaypoints,
                    resumedFromDraft = currentSessionResumedFromDraft
                )
                when (val result = if (skipPhotoUpload) {
                    PhotoUploadManager.UploadBatchResult.Completed(0)
                } else {
                    uploadWaypointPhotos(uploadWaypoints, nodes, token)
                }) {
                    is PhotoUploadManager.UploadBatchResult.Completed -> {
                        val failCount = result.failCount
                        mainBlockingUiController.setInspectLoading(false)
                        if (failCount == 0) {
                            activeSheet?.dismissAllowingStateLoss()
                            activeSheet = null
                            pendingDraftId?.let { draftId ->
                                // A successful item must leave the add-list
                                // session immediately, not only after the
                                // later inspect Activity returns.
                                draftCoordinator.deleteDraftAndLocalPhotos(
                                    requireContext(),
                                    draftId,
                                    fallbackWaypoints = persistedWaypoints
                                )
                                if (isMultiGutterSession) multiGutterSessionCoordinator.remove(draftId)
                            }
                            currentSessionDraftId = null
                            currentSessionResumedFromDraft = false
                            if (initialSpiState == "2" && !spiNum.isNullOrBlank()) {
                                initialSpiState = null
                                showRestoreStateDialog(spiNum, persistedWaypoints, token)
                            } else if (!spiNum.isNullOrBlank()) {
                                reopenInspectPreviewAfterUpdate(spiNum, persistedWaypoints, token)
                            } else {
                                if (isMultiGutterSession) {
                                    showAddGutterList()
                                } else {
                                    MaterialAlertDialogBuilder(requireContext())
                                        .setTitle("上傳成功")
                                        .setMessage(getString(R.string.msg_gutter_uploaded))
                                        .setPositiveButton(getString(R.string.confirm), null)
                                        .show()
                                }
                            }
                        } else {
                            val authExpiredFailure = result.failures.firstOrNull { it.code == 401 }
                            if (authExpiredFailure != null) {
                                if (authExpiredHandler.handleIfAuthExpired(
                                        ApiResult.Error(
                                            message = authExpiredFailure.message,
                                            code = authExpiredFailure.code
                                        )
                                    ) {
                                        saveWaypointsAsPendingDraft(persistedWaypoints)
                                    }
                                ) {
                                    return@launch
                                }
                            }
                            val errorUi = UploadFailureClassifier.forPhotoBatchFailures(result.failures)
                            MaterialAlertDialogBuilder(requireContext())
                                .setTitle("上傳失敗")
                                .setMessage(errorUi.buildDialogMessage())
                                .setNegativeButton("存入草稿") { _, _ ->
                                    returnToMultiGutterListAfterUploadFailure()
                                }
                                .setPositiveButton("重傳") { _, _ ->
                                    finalizePhotoUploadFlow(
                                        spiNum,
                                        persistedWaypoints,
                                        nodes,
                                        pendingDraftId,
                                        token,
                                        originalWaypoints
                                    )
                                }
                                .setCancelable(false)
                                .show()
                        }
                    }
                    is PhotoUploadManager.UploadBatchResult.TimedOut -> {
                        mainBlockingUiController.setInspectLoading(false)
                        MaterialAlertDialogBuilder(requireContext())
                            .setTitle(getString(R.string.msg_photo_upload_timeout_title))
                            .setMessage(
                                UploadFailureClassifier.forPhotoTimeout(
                                    result.failCount,
                                    result.completedCount
                                ).buildDialogMessage()
                            )
                            .setPositiveButton(getString(R.string.confirm)) { _, _ ->
                                activeSheet?.dismissAllowingStateLoss()
                                activeSheet = null
                                restoreMainUiAfterSheetClosed()
                            }
                            .setCancelable(false)
                            .show()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mainBlockingUiController.setInspectLoading(false)
                val errorUi = UploadFailureClassifier.forPhotoException(e.localizedMessage)
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("上傳失敗")
                    .setMessage(errorUi.buildDialogMessage())
                    .setNegativeButton("存入草稿") { _, _ ->
                        returnToMultiGutterListAfterUploadFailure()
                    }
                    .setPositiveButton("重傳") { _, _ ->
                        finalizePhotoUploadFlow(
                            spiNum,
                            persistedWaypoints,
                            nodes,
                            pendingDraftId,
                            token,
                            originalWaypoints
                        )
                    }
                    .setCancelable(false)
                    .show()
            }
        }
    }

    private suspend fun uploadWaypointPhotos(
        waypoints: List<Waypoint>,
        nodes: List<DitchNode>,
        token: String
    ): PhotoUploadManager.UploadBatchResult {
        val pendingCount = photoUploadManager.countPendingPhotos(
            waypoints = waypoints,
            nodes = nodes
        )
        if (pendingCount == 0) return PhotoUploadManager.UploadBatchResult.Completed(0)
        mainBlockingUiController.beginPhotoUpload(pendingCount)
        try {
            return photoUploadManager.uploadWaypointPhotos(
                waypoints = waypoints,
                nodes = nodes,
                token = token,
                listener = object : PhotoUploadManager.UploadListener {
                    override fun onProgressUpdate(completedCount: Int, totalCount: Int) {}
                    override fun onPhotoUploadResult(success: Boolean) {
                        mainBlockingUiController.recordPhotoUploadResult(success)
                    }
                }
            )
        } finally {
            mainBlockingUiController.endPhotoUpload()
        }
    }

    private fun showRestoreStateDialog(spiNum: String, persistedWaypoints: List<Waypoint>, token: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("確認是否變更狀態")
            .setMessage("目前側溝為「待修正」狀態，確認後將變更至「待修正」之前的狀態。")
            .setPositiveButton("是") { _, _ -> performRestoreState(spiNum, persistedWaypoints, token) }
            .setNegativeButton("否") { _, _ -> reopenInspectPreviewAfterUpdate(spiNum, persistedWaypoints, token) }
            .setCancelable(false)
            .show()
    }

    private fun performRestoreState(spiNum: String, persistedWaypoints: List<Waypoint>, token: String) {
        lifecycleScope.launch {
            mainBlockingUiController.setInspectLoading(true, "正在變更側溝狀態…")
            val result = gutterRepository.updateDitchState(spiNum = spiNum, token = token)
            mainBlockingUiController.setInspectLoading(false)
            when (result) {
                is ApiResult.Success -> reopenInspectPreviewAfterUpdate(spiNum, persistedWaypoints, token)
                is ApiResult.Error -> {
                    if (authExpiredHandler.handleIfAuthExpired(result) { saveWaypointsAsPendingDraft(persistedWaypoints) }) {
                        return@launch
                    }
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle("狀態變更失敗")
                        .setMessage(result.message)
                        .setPositiveButton(android.R.string.ok) { _, _ ->
                            reopenInspectPreviewAfterUpdate(spiNum, persistedWaypoints, token)
                        }
                        .show()
                }
            }
        }
    }

    private fun reopenInspectPreviewAfterUpdate(
        spiNum: String,
        persistedWaypoints: List<Waypoint>,
        token: String
    ) {
        val latitudes = persistedWaypoints.mapNotNull { it.latLng?.latitude }.toDoubleArray()
        val longitudes = persistedWaypoints.mapNotNull { it.latLng?.longitude }.toDoubleArray()
        val routeWaypoints = persistedWaypoints.filter { it.latLng != null }
        val start = InspectFlowCoordinator.InspectStart(
            spiNum = spiNum,
            canEdit = true,
            latitudes = latitudes,
            longitudes = longitudes,
            routeWaypoints = routeWaypoints
        )
        lifecycleScope.launch {
            mainBlockingUiController.setInspectLoading(true, "載入更新後側溝資料中…")
            try {
                when (val result = inspectFlowCoordinator.load(start, token)) {
                    is ApiResult.Success -> {
                        scopeGutterPolylineController.clear()
                        submittedPolylines.forEach { it.remove() }
                        submittedPolylines.clear()
                        inspectPreviewIntent = Intent(result.data.intent)
                        shouldReturnToInspectPreview = false
                        inspectWaypoints = buildInspectWaypoints(result.data.nodeDetailsList)
                        currentWaypoints = inspectWaypoints
                        val isCurve = result.data.ditch.isCurve?.trim() == "1" ||
                            result.data.ditch.isCurve?.trim()?.equals("true", true) == true
                        referenceRoutePoints = start.routeWaypoints.mapNotNull { it.latLng }
                        isReferenceRouteActive = false
                        refreshWorkingLayer(inspectWaypoints, isCurve)
                        lockInspectUi()
                        fitInspectRouteAboveSheet(inspectWaypoints)
                        val launched = launchInspectSafely(result.data.intent)
                        if (!launched) {
                            isInEditingMode = false
                            restoreMainMapViewport()
                            clearReferenceRoute()
                            gutterMapController.clearPreviewLayer()
                            clearWorkingMarkers()
                            unlockInspectUiIfIdle()
                            loadGuttersByViewport(showFeedback = true)
                        }
                    }
                    is ApiResult.Error -> {
                        isInEditingMode = false
                        inspectPreviewIntent = null
                        shouldReturnToInspectPreview = false
                        restoreMainMapViewport()
                        gutterMapController.clearPreviewLayer()
                        clearWorkingMarkers()
                        unlockInspectUiIfIdle()
                        loadGuttersByViewport(showFeedback = true)
                        if (!authExpiredHandler.handleIfAuthExpired(result) { saveWaypointsAsPendingDraft(persistedWaypoints) }) {
                            MaterialAlertDialogBuilder(requireContext())
                                .setTitle("更新成功")
                                .setMessage("側溝已更新，但重新載入檢視資料失敗：${result.message}")
                                .setPositiveButton(getString(R.string.confirm), null)
                                .show()
                        }
                    }
                }
            } finally {
                mainBlockingUiController.setInspectLoading(false)
            }
        }
    }

    companion object {
        private const val KEY_PENDING_WP_INDEX = "pending_wp_index"
        private const val KEY_MULTI_GUTTER_SESSION = "saved_multi_gutter_session"
        private const val KEY_MULTI_GUTTER_DRAFT_IDS = "saved_multi_gutter_draft_ids"
        private const val GUTTER_LOAD_DEBOUNCE_MS = 500L
        fun newInstance(): MapWorkspaceFragment = MapWorkspaceFragment()
    }
}
