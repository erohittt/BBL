package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.configureAppCheck
import com.example.data.FirestoreRepository
import com.example.data.LibraryDefaults
import com.example.ui.AppRoute
import com.example.ui.SbblViewModel
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOutFromGoogle
import com.example.ui.components.SbblBottomBar
import com.example.ui.components.SbblSplashScreen
import com.example.ui.components.adminBottomTabs
import com.example.ui.components.studentBottomTabs
import com.example.ui.screens.AddStudentScreen
import com.example.ui.screens.AdminAiDeskScreen
import com.example.ui.screens.AdminAttendanceScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminNoticesScreen
import com.example.ui.screens.AdminPaymentsScreen
import com.example.ui.screens.AdminSettingsScreen
import com.example.ui.screens.AdminStudentsScreen
import com.example.ui.screens.CloudAuthScreen
import com.example.ui.screens.CloudResolvingScreen
import com.example.ui.screens.CreatedCredentialsDialog
import com.example.ui.screens.SeatMapScreen
import com.example.ui.screens.StudentAttendanceScreen
import com.example.ui.screens.StudentDetailScreen
import com.example.ui.screens.StudentFeesScreen
import com.example.ui.screens.StudentFloorPlanScreen
import com.example.ui.screens.StudentHomeScreen
import com.example.ui.screens.StudentMentorScreen
import com.example.ui.screens.StudentOnboardingScreen
import com.example.ui.screens.StudentPaymentScreen
import com.example.ui.screens.StudentProfileScreen
import com.example.ui.theme.BrandCanvas
import com.example.ui.theme.SbblTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModel calls
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge with dark status bar icons matching matte black headers
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Color.White.toArgb(), Color.White.toArgb())
        )

        setContent {
            SbblTheme {
                SbblCloudRoot()
            }
        }
    }
}

@Composable
private fun SbblCloudRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var splashDone by remember { mutableStateOf(false) }
    val authFlow = remember { Firebase.auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var autoSignInAttempted by remember { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(splashDone, currentUser) {
        if (splashDone && currentUser == null && !autoSignInAttempted) {
            autoSignInAttempted = true
            // Let the newly swapped CloudAuthScreen finish its surface sync transaction before GMS IPC.
            withFrameNanos { }
            delay(450L)
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = {
                    authError = null
                    isSigningIn = false
                },
                onUnauthenticated = {
                    isSigningIn = false
                }
            )
        }
    }

    if (!splashDone) {
        SbblSplashScreen(
            libraryName = LibraryDefaults.DEFAULT_NAME,
            onFinished = { splashDone = true }
        )
        return
    }

    val user = currentUser
    if (user == null) {
        CloudAuthScreen(
            libraryName = LibraryDefaults.DEFAULT_NAME,
            isLoading = isSigningIn,
            errorMessage = authError,
            onSignInClick = {
                isSigningIn = true
                authError = null
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    scope = scope,
                    onAuthSuccess = {
                        isSigningIn = false
                        authError = null
                    },
                    onAuthError = { msg ->
                        isSigningIn = false
                        authError = msg
                    },
                    onAuthCancelled = {
                        isSigningIn = false
                    }
                )
            }
        )
        return
    }

    key(user.uid) {
        AuthenticatedSbblApp(
            user = user,
            onSignOut = {
                signOutFromGoogle(
                    credentialManager = credentialManager,
                    scope = scope
                )
            }
        )
    }
}

@Composable
private fun AuthenticatedSbblApp(
    user: FirebaseUser,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val app = remember(context) { context.applicationContext as android.app.Application }
    val viewModel: SbblViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val repo = FirestoreRepository(app)
                SbblViewModel(
                    application = app,
                    repo = repo,
                    currentUserId = user.uid,
                    currentUserEmail = user.email.orEmpty(),
                    currentUserDisplayName = user.displayName.orEmpty(),
                    isEmailVerified = user.isEmailVerified
                )
            }
        }
    )

    val handleSignOut: () -> Unit = {
        viewModel.prepareSignOut()
        onSignOut()
    }

    SbblApp(viewModel = viewModel, onSignOut = handleSignOut)
}

@Composable
private fun SbblApp(
    viewModel: SbblViewModel,
    onSignOut: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.toasts.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val showStudentTabs = state.route in setOf(
        AppRoute.STUDENT_HOME,
        AppRoute.STUDENT_ATTENDANCE,
        AppRoute.STUDENT_FEES,
        AppRoute.STUDENT_MENTOR,
        AppRoute.STUDENT_PROFILE
    )
    val showAdminTabs = state.route in setOf(
        AppRoute.ADMIN_DASHBOARD,
        AppRoute.ADMIN_STUDENTS,
        AppRoute.ADMIN_ATTENDANCE,
        AppRoute.ADMIN_PAYMENTS,
        AppRoute.ADMIN_SETTINGS
    )

    var lastIsAdminTabs by remember { mutableStateOf(state.isAdmin) }
    LaunchedEffect(showAdminTabs, showStudentTabs) {
        if (showAdminTabs) lastIsAdminTabs = true
        else if (showStudentTabs) lastIsAdminTabs = false
    }
    val showBottomBar = showStudentTabs || showAdminTabs

    Scaffold(
        containerColor = BrandCanvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(
                    animationSpec = tween(320, easing = FastOutSlowInEasing),
                    initialOffsetY = { it }
                ) + fadeIn(tween(240)),
                exit = slideOutVertically(
                    animationSpec = tween(240, easing = FastOutSlowInEasing),
                    targetOffsetY = { it }
                ) + fadeOut(tween(180))
            ) {
                if (lastIsAdminTabs) {
                    SbblBottomBar(
                        items = adminBottomTabs,
                        currentRoute = state.route,
                        onSelect = { viewModel.navigate(it) }
                    )
                } else {
                    SbblBottomBar(
                        items = studentBottomTabs,
                        currentRoute = state.route,
                        onSelect = { viewModel.navigate(it) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp)
        ) {
            AnimatedContent(
                targetState = state.route,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val enterSpec = tween<androidx.compose.ui.unit.IntOffset>(300, easing = FastOutSlowInEasing)
                    val exitSpec = tween<androidx.compose.ui.unit.IntOffset>(260, easing = FastOutSlowInEasing)
                    (slideInHorizontally(enterSpec) { width -> if (forward) width / 6 else -width / 6 } +
                        fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.97f, animationSpec = tween(300, easing = FastOutSlowInEasing)))
                        .togetherWith(
                            slideOutHorizontally(exitSpec) { width -> if (forward) -width / 8 else width / 8 } +
                                fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                                scaleOut(targetScale = 0.97f, animationSpec = tween(220, easing = FastOutSlowInEasing))
                        )
                },
                label = "route_animated_transition"
            ) { route ->
                when (route) {
                    AppRoute.AUTH_LOADING -> CloudResolvingScreen(libraryName = state.config.libraryName)

                    AppRoute.STUDENT_ONBOARDING -> StudentOnboardingScreen(
                        email = state.currentUserEmail,
                        defaultName = state.currentUserDisplayName,
                        invite = state.pendingInvite,
                        isBusy = state.isSubmittingOnboarding,
                        errorMessage = state.cloudError,
                        onSubmit = viewModel::completeStudentOnboarding,
                        onSignOut = onSignOut
                    )

                    AppRoute.STUDENT_HOME -> StudentHomeScreen(
                        state = state,
                        onNavigate = viewModel::navigate,
                        onRefreshLocation = { viewModel.checkStudentLocation(manual = true) },
                        onQrCheckIn = viewModel::handleQrCheckIn
                    )

                    AppRoute.STUDENT_SEAT_MAP -> StudentFloorPlanScreen(
                        state = state,
                        onConfirmSeat = viewModel::selectSeatForCurrentStudent,
                        onReleaseSeat = viewModel::releaseSeatForCurrentStudent,
                        onBack = { viewModel.navigate(AppRoute.STUDENT_HOME) }
                    )

                    AppRoute.STUDENT_ATTENDANCE -> StudentAttendanceScreen(
                        state = state,
                        onRefreshLocation = { viewModel.checkStudentLocation(manual = true) }
                    )

                    AppRoute.STUDENT_FEES -> StudentFeesScreen(
                        state = state,
                        onPayClick = { viewModel.navigate(AppRoute.STUDENT_PAYMENT) }
                    )

                    AppRoute.STUDENT_PAYMENT -> StudentPaymentScreen(
                        state = state,
                        onSubmitPayment = viewModel::submitPayment,
                        onBack = { viewModel.navigate(AppRoute.STUDENT_FEES) }
                    )

                    AppRoute.STUDENT_MENTOR -> StudentMentorScreen(
                        state = state,
                        onSendPrompt = viewModel::sendMentorPrompt,
                        onSendPreset = viewModel::sendMentorPreset,
                        onAttachImage = viewModel::attachMentorImage,
                        onLoadBitmap = { uri -> viewModel.loadBitmapFromUri(uri, 1024) },
                        onResetChat = viewModel::resetMentorChat
                    )

                    AppRoute.STUDENT_PROFILE -> {
                        val student = state.currentStudent
                        if (student != null) {
                            StudentProfileScreen(
                                student = student,
                                email = state.currentUserEmail,
                                onSignOut = onSignOut
                            )
                        }
                    }

                    AppRoute.ADMIN_DASHBOARD -> AdminDashboardScreen(
                        state = state,
                        onNavigate = viewModel::navigate,
                        onOpenStudent = viewModel::openStudentDetail
                    )

                    AppRoute.ADMIN_STUDENTS -> AdminStudentsScreen(
                        state = state,
                        onAddStudent = { viewModel.navigate(AppRoute.ADD_STUDENT) },
                        onOpenStudent = viewModel::openStudentDetail,
                        onDeleteInvite = viewModel::deleteInvite
                    )

                    AppRoute.ADD_STUDENT -> AddStudentScreen(
                        freeSeats = state.freeSeats,
                        preselectedSeat = state.preselectedSeat,
                        onSavePhoto = viewModel::savePhotoFromBitmap,
                        onLoadBitmap = { uri -> viewModel.loadBitmapFromUri(uri, 640) },
                        onCreateStudent = viewModel::createStudentInvite,
                        onBack = { viewModel.navigate(AppRoute.ADMIN_STUDENTS) }
                    )

                    AppRoute.STUDENT_DETAIL -> StudentDetailScreen(
                        student = state.selectedStudent,
                        state = state,
                        onUpdateStudent = viewModel::updateStudentDetails,
                        onRecordPayment = viewModel::recordManualPayment,
                        onToggleActive = viewModel::toggleStudentActive,
                        onDelete = viewModel::deleteStudent,
                        onBack = { viewModel.navigate(AppRoute.ADMIN_STUDENTS) }
                    )

                    AppRoute.SEAT_MAP -> SeatMapScreen(
                        state = state,
                        onAddStudentWithSeat = viewModel::openAddStudentWithSeat,
                        onOpenStudent = viewModel::openStudentDetail,
                        onBack = { viewModel.navigate(AppRoute.ADMIN_DASHBOARD) }
                    )

                    AppRoute.ADMIN_ATTENDANCE -> AdminAttendanceScreen(
                        state = state,
                        onOpenStudent = viewModel::openStudentDetail
                    )

                    AppRoute.ADMIN_PAYMENTS -> AdminPaymentsScreen(
                        state = state,
                        onOpenAiDesk = { viewModel.navigate(AppRoute.ADMIN_AI) },
                        onReviewPayment = viewModel::reviewPayment,
                        onOpenStudent = viewModel::openStudentDetail
                    )

                    AppRoute.ADMIN_AI -> AdminAiDeskScreen(
                        state = state,
                        onRunDraft = viewModel::runAdminAiDraft,
                        onPublishNotice = viewModel::publishAiDraftAsNotice,
                        onBack = { viewModel.navigate(AppRoute.ADMIN_DASHBOARD) }
                    )

                    AppRoute.ADMIN_NOTICES -> AdminNoticesScreen(
                        state = state,
                        onPostNotice = viewModel::postNotice,
                        onTogglePin = viewModel::toggleNoticePin,
                        onDeleteNotice = viewModel::deleteNotice,
                        onBack = { viewModel.navigate(AppRoute.ADMIN_DASHBOARD) }
                    )

                    AppRoute.ADMIN_SETTINGS -> AdminSettingsScreen(
                        state = state,
                        onSaveSettings = viewModel::saveLibrarySettings,
                        onOpenAiDesk = { viewModel.navigate(AppRoute.ADMIN_AI) },
                        onOpenNotices = { viewModel.navigate(AppRoute.ADMIN_NOTICES) },
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }

    state.createdCredentials?.let { creds ->
        CreatedCredentialsDialog(
            credentials = creds,
            onDismiss = viewModel::clearCredentialsDialog,
            onViewStudents = {
                viewModel.clearCredentialsDialog()
                viewModel.navigate(AppRoute.ADMIN_STUDENTS)
            }
        )
    }
}
