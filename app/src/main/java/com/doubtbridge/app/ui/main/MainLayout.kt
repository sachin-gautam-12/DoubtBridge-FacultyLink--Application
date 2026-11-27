package com.doubtbridge.app.ui.main

import androidx.compose.foundation.background
import androidx.compose.material.icons.automirrored.filled.List
import androidx.lifecycle.viewmodel.compose.viewModel
import com.doubtbridge.app.data.local.entity.AttachmentType
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.ui.chat.AttachmentUi
import com.doubtbridge.app.ui.chat.ProfessorChatSplitScreen
import com.doubtbridge.app.ui.chatbot.AiChatbotScreen
import com.doubtbridge.app.ui.dashboard.HodDashboardScreen
import com.doubtbridge.app.ui.dashboard.HosDashboardScreen
import com.doubtbridge.app.ui.dashboard.SubjectSection
import com.doubtbridge.app.ui.dashboard.TeacherDashboardScreen
import com.doubtbridge.app.ui.faculty.FacultyCrudScreen
import com.doubtbridge.app.viewmodel.ChatViewModel
import com.doubtbridge.app.viewmodel.DoubtBridgeViewModelFactory
import com.doubtbridge.app.viewmodel.FacultyCrudViewModel
import com.doubtbridge.app.viewmodel.RoleDashboardViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.doubtbridge.app.data.local.entity.DocumentEntity
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.navigation.NavRoutes
import com.doubtbridge.app.ui.about.AboutScreen
import com.doubtbridge.app.ui.chat.DocumentEditorSheet
import com.doubtbridge.app.ui.chat.QueryScreen
import com.doubtbridge.app.ui.chatbot.ChatbotSheet
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.dashboard.AcademicDetailsScreen
import com.doubtbridge.app.ui.dashboard.DashboardAction
import com.doubtbridge.app.ui.dashboard.DashboardScreen
import com.doubtbridge.app.ui.dashboard.FacultyDirectoryScreen
import com.doubtbridge.app.ui.dashboard.HelpdeskScreen
import com.doubtbridge.app.ui.notifications.NotificationsScreen
import com.doubtbridge.app.ui.profile.ProfileScreen
import com.doubtbridge.app.ui.settings.SettingsScreen
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.ui.theme.StatusWarning
import com.doubtbridge.app.viewmodel.AuthViewModel
import com.doubtbridge.app.viewmodel.ChatListViewModel
import com.doubtbridge.app.viewmodel.ChatbotViewModel
import com.doubtbridge.app.viewmodel.DocumentViewModel
import com.doubtbridge.app.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

/**
 * The drawer shell: sidebar on the left, drawer content on the right.
 *
 * Drawer destinations (home/query/profile/notifications/about/settings + the action-card detail
 * screens) live in this inner NavHost so the drawer is always one swipe away. The chat screen is
 * pushed on the root controller so it opens full-screen over the drawer.
 */
@Composable
fun MainLayout(
    authViewModel: AuthViewModel,
    chatListViewModel: ChatListViewModel,
    documentViewModel: DocumentViewModel,
    settingsViewModel: SettingsViewModel,
    facultyCrudViewModel: FacultyCrudViewModel,
    roleDashboardViewModel: RoleDashboardViewModel,
    onOpenChat: (partnerId: String, partnerName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val chatListState by chatListViewModel.uiState.collectAsStateWithLifecycle()
    val documentState by documentViewModel.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val facultyCrudState by facultyCrudViewModel.uiState.collectAsStateWithLifecycle()
    val roleState by roleDashboardViewModel.uiState.collectAsStateWithLifecycle()

    val user = authState.currentUser
    val isFaculty = user?.role?.isFaculty == true

    val innerNavController = rememberNavController()
    val currentRoute by innerNavController.currentBackStackEntryAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

        // Feedback from Room operations (documents, faculty CRUD) as snackbars.
    LaunchedEffect(documentState.message) {
        val message = documentState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            documentViewModel.consumeMessage()
        }
    }
    LaunchedEffect(facultyCrudState.message) {
        val message = facultyCrudState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            facultyCrudViewModel.consumeMessage()
        }
    }
    LaunchedEffect(roleState.message) {
        val message = roleState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            roleDashboardViewModel.consumeMessage()
        }
    }

    fun navigate(route: String) {
        scope.launch { drawerState.close() }
        innerNavController.navigate(route) { launchSingleTop = true }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarContent(
                user = user,
                isFaculty = isFaculty,
                unreadCount = chatListState.unreadCount,
                pendingCount = chatListState.pendingCount,
                selectedRoute = currentRoute?.destination?.route,
                onNavigate = ::navigate,
                onLogout = {
                    scope.launch { drawerState.close() }
                    authViewModel.logout()
                }
            )
        },
        modifier = modifier
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                OrangePrimary.copy(alpha = 0.22f),
                                OrangePrimary.copy(alpha = 0.07f),
                                Color.Transparent
                            )
                        )
                    )
            ) {
                DoubtBridgeTopBar(
                    title = NavRoutes.titleFor(currentRoute?.destination?.route),
                    unreadCount = chatListState.unreadCount,
                    avatarName = user?.name.orEmpty(),
                    avatarUri = user?.profileImageUri,
                    onProfileClick = { navigate(NavRoutes.PROFILE) },
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onNotificationsClick = { navigate(NavRoutes.NOTIFICATIONS) }
                )
            }
        }
        ) { innerPadding ->

            NavHost(
                navController = innerNavController,
                // Each role lands on its own dashboard immediately after login.
                startDestination = when (user?.role) {
                    UserRole.TEACHER -> NavRoutes.TEACHER_DASHBOARD
                    UserRole.HOD -> NavRoutes.HOD_DASHBOARD
                    UserRole.HOS -> NavRoutes.HOS_DASHBOARD
                    else -> NavRoutes.HOME
                },
                modifier = Modifier.padding(innerPadding).imePadding()
            ) {

                composable(NavRoutes.HOME) {
                    DashboardScreen(
                        user = user,
                        isFaculty = isFaculty,
                        facultyCount = chatListState.faculty.size,
                        unreadCount = chatListState.unreadCount,
                        pendingDoubts = chatListState.pendingDoubts,
                        recentThreads = chatListState.threads,
                        onAction = { action ->
                            when (action) {
                                DashboardAction.CHAT_WITH_PROFESSORS ->
                                    navigate(NavRoutes.query(NavRoutes.QUERY_TAB_CHAT))

                                DashboardAction.ACADEMIC_DETAILS ->
                                    navigate(NavRoutes.ACADEMIC_DETAILS)

                                DashboardAction.FACULTY_DIRECTORY ->
                                    navigate(NavRoutes.FACULTY_DIRECTORY)

                                DashboardAction.CONTACT_HELPDESK ->
                                    navigate(NavRoutes.HELPDESK)
                            }
                        },
                        onOpenChat = onOpenChat,
                        onOpenChatbot = { navigate(NavRoutes.AI_CHATBOT) }
                    )
                }

                composable(
                    route = NavRoutes.QUERY_PATTERN,
                    arguments = listOf(
                        navArgument(NavRoutes.QUERY_ARG_TAB) {
                            type = NavType.IntType
                            defaultValue = NavRoutes.QUERY_TAB_CHAT
                        }
                    )
                ) { entry ->
                    QueryScreen(
                        startTab = entry.arguments?.getInt(NavRoutes.QUERY_ARG_TAB)
                            ?: NavRoutes.QUERY_TAB_CHAT,
                        currentUser = user,
                        isFaculty = isFaculty,
                        faculty = chatListState.visibleFaculty,
                        threads = chatListState.visibleThreads,
                        pendingDoubts = chatListState.pendingDoubts,
                        searchQuery = chatListState.searchQuery,
                        onSearchQueryChange = chatListViewModel::onSearchQueryChange,
                        documentState = documentState,
                        onDocumentCreate = documentViewModel::startCreate,
                        onDocumentEdit = documentViewModel::startEdit,
                        onDocumentDelete = documentViewModel::deleteDocument,
                        onOpenChat = onOpenChat
                    )
                }

                composable(NavRoutes.FACULTY_DIRECTORY) {
                    FacultyDirectoryScreen(
                        faculty = chatListState.faculty,
                        onOpenChat = onOpenChat,
                        onManageClick = { navigate(NavRoutes.FACULTY_CRUD) }
                    )
                }

                composable(NavRoutes.ACADEMIC_DETAILS) {
                    AcademicDetailsScreen(user = user)
                }

                composable(NavRoutes.HELPDESK) {
                    HelpdeskScreen(user = user)
                }

                composable(NavRoutes.PROFILE) {
                    val photoPicker = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.PickVisualMedia()
                    ) { uri ->
                        if (uri != null) {
                            authViewModel.updateProfileImage(uri.toString())
                        }
                    }

                    ProfileScreen(
                        user = user,
                        onSave = { name, department, year, section, rollNumber, imageUri ->
                            authViewModel.updateProfile(
                                name = name,
                                department = department,
                                year = year,
                                section = section,
                                rollNumber = rollNumber,
                                profileImageUri = imageUri
                            )
                        },
                        onPickImage = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onRemoveImage = { authViewModel.removeProfileImage() }
                    )
                }

                composable(NavRoutes.NOTIFICATIONS) {
                    NotificationsScreen(
                        threads = chatListState.threads,
                        pendingDoubts = chatListState.pendingDoubts,
                        isFaculty = isFaculty,
                        onOpenChat = onOpenChat
                    )
                }

                composable(NavRoutes.ABOUT) {
                    AboutScreen()
                }

                composable(NavRoutes.SETTINGS) {
                    SettingsScreen(
                        state = settingsState,
                        onThemeChange = settingsViewModel::setDarkTheme,
                        onNotificationsChange = settingsViewModel::setNotificationsEnabled,
                        onClearChatClick = { settingsViewModel.showClearChatDialog(true) },
                        onDeleteAccountClick = { settingsViewModel.showDeleteAccountDialog(true) },
                        onDismissClearChat = { settingsViewModel.showClearChatDialog(false) },
                        onDismissDeleteAccount = { settingsViewModel.showDeleteAccountDialog(false) },
                        onConfirmClearChat = settingsViewModel::clearChatHistory,
                        onConfirmDeleteAccount = settingsViewModel::deleteAccount,
                        onLogout = settingsViewModel::logout
                    )
                }

                /* --------- 3 new screens for the college demo --------- */

                composable(NavRoutes.PROFESSOR_CHAT_SPLIT) {
                    val splitVm: ChatViewModel = viewModel(factory = DoubtBridgeViewModelFactory)
                    val splitState by splitVm.uiState.collectAsStateWithLifecycle()

                    val imagePicker = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.PickVisualMedia()
                    ) { uri ->
                        if (uri != null) {
                            splitVm.attachFile(
                                uri = uri.toString(),
                                displayName = uri.lastPathSegment ?: "Image",
                                type = AttachmentType.IMAGE
                            )
                        }
                    }
                    val pdfPicker = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocument()
                    ) { uri ->
                        if (uri != null) {
                            splitVm.attachFile(
                                uri = uri.toString(),
                                displayName = uri.lastPathSegment ?: "Document.pdf",
                                type = AttachmentType.PDF
                            )
                        }
                    }

                    LaunchedEffect(chatListState.faculty.firstOrNull()?.id) {
                        val first = chatListState.faculty.firstOrNull()
                        if (splitState.partner == null && first != null) {
                            splitVm.bindPartner(first.id)
                        }
                    }

                    ProfessorChatSplitScreen(
                        faculty = chatListState.visibleFaculty,
                        threads = chatListState.threads,
                        selectedPartner = splitState.partner,
                        currentUserId = splitState.currentUser?.id,
                        messages = splitState.messages,
                        input = splitState.input,
                        priority = splitState.selectedPriority,
                        attachment = if (splitState.hasAttachment) {
                            AttachmentUi(
                                name = splitState.pendingAttachmentName ?: "Attachment",
                                type = splitState.pendingAttachmentType
                            )
                        } else null,
                        onSelectPartner = { member -> splitVm.bindPartner(member.id) },
                        onInputChange = splitVm::onInputChange,
                        onPriorityChange = splitVm::onPriorityChange,
                        onSend = splitVm::sendMessage,
                        onAttachImage = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onAttachPdf = { pdfPicker.launch(arrayOf("application/pdf")) },
                        onClearAttachment = splitVm::clearAttachment,
                        onShowList = splitVm::clearPartner
                    )
                }

                composable(NavRoutes.AI_CHATBOT) {
                    val aiVm: ChatbotViewModel = viewModel(factory = DoubtBridgeViewModelFactory)
                    val aiState by aiVm.uiState.collectAsStateWithLifecycle()

                    AiChatbotScreen(
                        messages = aiState.messages,
                        input = aiState.input,
                        isThinking = aiState.isThinking,
                        suggestions = aiState.suggestions,
                        onInputChange = aiVm::onInputChange,
                        onSend = { aiVm.send() },
                        onSuggestionClick = { prompt -> aiVm.send(prompt) },
                        onClear = aiVm::clearConversation,
                        onBack = { innerNavController.popBackStack() }
                    )
                }

                composable(NavRoutes.FACULTY_CRUD) {
                    FacultyCrudScreen(
                        faculty = facultyCrudState.faculty,
                        editing = facultyCrudState.editing,
                        formName = facultyCrudState.formName,
                        formDepartment = facultyCrudState.formDepartment,
                        formCabin = facultyCrudState.formCabin,
                        formTiming = facultyCrudState.formTiming,
                        isSaving = facultyCrudState.isSaving,
                        message = facultyCrudState.message,
                        onAddClick = facultyCrudViewModel::startAdd,
                        onEditClick = facultyCrudViewModel::startEdit,
                        onDeleteClick = facultyCrudViewModel::delete,
                        onNameChange = facultyCrudViewModel::onNameChange,
                        onDepartmentChange = facultyCrudViewModel::onDepartmentChange,
                        onCabinChange = facultyCrudViewModel::onCabinChange,
                        onTimingChange = facultyCrudViewModel::onTimingChange,
                        onSave = facultyCrudViewModel::save,
                        onCancel = facultyCrudViewModel::cancelEdit,
                        onDismissMessage = facultyCrudViewModel::consumeMessage
                    )
                }

                /* --------- Role-specific dashboards --------- */

                composable(NavRoutes.TEACHER_DASHBOARD) {
                    TeacherDashboardScreen(
                        userName = user?.name.orEmpty(),
                        pendingDoubts = chatListState.pendingDoubts,
                        subjects = listOf(
                            SubjectSection("CSE-301", "Database Management Systems", "CSE 3A", 64),
                            SubjectSection("CSE-308", "DBMS Lab", "CSE 3A", 64),
                            SubjectSection("CSE-401", "Distributed Systems", "CSE 4B", 58)
                        ),
                        onOpenChat = onOpenChat,
                        onResolve = { doubt -> roleDashboardViewModel.resolveThread(doubt.studentId) },
                        onAiAssist = { navigate(NavRoutes.AI_CHATBOT) }
                    )
                }

                composable(NavRoutes.HOD_DASHBOARD) {
                    HodDashboardScreen(
                        departmentName = user?.department.orEmpty()
                            .ifBlank { "Computer Science & Engineering" },
                        totalStudents = roleState.totalStudents,
                        totalFaculty = roleState.totalFaculty,
                        pendingCount = chatListState.pendingCount,
                        teacherPerformance = roleState.teacherPerformance,
                        escalatedDoubts = roleState.escalatedDoubts.ifEmpty { chatListState.pendingDoubts },
                        onOpenChat = onOpenChat,
                        onResolve = { doubt -> roleDashboardViewModel.resolveThread(doubt.studentId) },
                        onViewFaculty = { navigate(NavRoutes.FACULTY_CRUD) },
                        onViewStudents = { /* the in-screen directory dialog lists all students */ }
                    )
                }

                composable(NavRoutes.HOS_DASHBOARD) {
                    HosDashboardScreen(
                        totalDepartments = 12,
                        totalStudents = roleState.totalStudents,
                        totalFaculty = roleState.totalFaculty,
                        resolutionRate = roleState.resolutionRate,
                        departmentResolution = roleState.departmentResolution,
                        joinRequests = roleState.joinRequests,
                        managedUsers = roleState.managedUsers,
                        onApprove = roleDashboardViewModel::approveJoin,
                        onReject = roleDashboardViewModel::rejectJoin,
                        onRemoveUser = roleDashboardViewModel::removeUser,
                        onAddUser = { name, role, dept ->
                            roleDashboardViewModel.addUser(name, role, dept)
                        }
                    )
                }
            }
        }
    }

    // Create / edit document sheet (opened from the Documents tab).
    if (documentState.showEditor) {
        DocumentEditorSheet(
            form = documentState.form,
            isSaving = documentState.isSaving,
            onTitleChange = documentViewModel::onTitleChange,
            onContentChange = documentViewModel::onContentChange,
            onCategoryChange = documentViewModel::onCategoryChange,
            onSave = documentViewModel::saveDocument,
            onDismiss = documentViewModel::dismissEditor
        )
    }
}

/* ------------------------------------------------------------------ */
/*  Sidebar                                                           */
/* ------------------------------------------------------------------ */

@Composable
private fun SidebarContent(
    user: UserEntity?,
    isFaculty: Boolean,
    unreadCount: Int,
    pendingCount: Int,
    selectedRoute: String?,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerContentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp)
        ) {
            // Profile header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InitialsAvatar(
                    name = user?.name.orEmpty().ifBlank { "DoubtBridge" },
                    imageUri = user?.profileImageUri,
                    size = 56.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user?.name.orEmpty().ifBlank { "Guest" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = user?.role?.displayName.orEmpty().ifBlank { "Not signed in" },
                        style = MaterialTheme.typography.labelMedium,
                        color = OrangePrimary
                    )
                    if (!user?.department.isNullOrBlank()) {
                        Text(
                            text = user?.department.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            SidebarItem(
                icon = Icons.Filled.Home,
                label = "Home",
                selected = selectedRoute == NavRoutes.HOME,
                onClick = { onNavigate(NavRoutes.HOME) }
            )
            SidebarItem(
                icon = Icons.Filled.Email,
                label = "Query",
                selected = selectedRoute?.startsWith(NavRoutes.QUERY) == true,
                badgeCount = unreadCount,
                onClick = { onNavigate(NavRoutes.query()) }
            )
            SidebarItem(
                icon = Icons.AutoMirrored.Filled.List,
                label = "Professor Chat",
                selected = selectedRoute == NavRoutes.PROFESSOR_CHAT_SPLIT,
                onClick = { onNavigate(NavRoutes.PROFESSOR_CHAT_SPLIT) }
            )
            SidebarItem(
                icon = Icons.Filled.Person,
                label = "Profile",
                selected = selectedRoute == NavRoutes.PROFILE,
                onClick = { onNavigate(NavRoutes.PROFILE) }
            )
            SidebarItem(
                icon = Icons.Filled.Notifications,
                label = "Notifications",
                selected = selectedRoute == NavRoutes.NOTIFICATIONS,
                onClick = { onNavigate(NavRoutes.NOTIFICATIONS) }
            )
            SidebarItem(
                icon = Icons.Filled.Info,
                label = "About",
                selected = selectedRoute == NavRoutes.ABOUT,
                onClick = { onNavigate(NavRoutes.ABOUT) }
            )
            SidebarItem(
                icon = Icons.Filled.Settings,
                label = "Settings",
                selected = selectedRoute == NavRoutes.SETTINGS,
                onClick = { onNavigate(NavRoutes.SETTINGS) }
            )

            if (isFaculty && pendingCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = StatusWarning.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = StatusWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$pendingCount pending doubt${if (pendingCount == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusWarning
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SidebarItem(
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                label = "Logout",
                selected = false,
                onClick = onLogout,
                tintOverride = MaterialTheme.colorScheme.error
            )
            Text(
                text = "DoubtBridge · FacultyLink\nv1.0 · offline first",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun SidebarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    badgeCount: Int = 0,
    tintOverride: Color? = null
) {
    NavigationDrawerItem(
        label = { Text(text = label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
        icon = { Icon(imageVector = icon, contentDescription = label) },
        selected = selected,
        onClick = onClick,
        badge = if (badgeCount > 0) {
            {
                Badge(containerColor = OrangePrimary) {
                    Text(text = badgeCount.toString(), color = Color.White)
                }
            }
        } else null,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = OrangePrimary.copy(alpha = 0.18f),
            selectedIconColor = OrangePrimary,
            selectedTextColor = OrangePrimary,
            unselectedIconColor = tintOverride ?: MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = tintOverride ?: MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}

/* ------------------------------------------------------------------ */
/*  Top bar                                                           */
/* ------------------------------------------------------------------ */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DoubtBridgeTopBar(
    title: String,
    unreadCount: Int,
    avatarName: String,
    avatarUri: String?,
    onProfileClick: () -> Unit,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "Open navigation",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        actions = {
            IconButton(onClick = onProfileClick) {
                InitialsAvatar(
                    name = avatarName.ifBlank { "User" },
                    imageUri = avatarUri,
                    size = 32.dp
                )
            }
            IconButton(onClick = onNotificationsClick) {
                BadgedBox(
                    badge = {
                        if (unreadCount > 0) {
                            Badge(containerColor = OrangePrimary) {
                                Text(text = unreadCount.toString(), color = Color.White)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = "Notifications",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

/* ------------------------------------------------------------------ */
/*  Previews                                                          */
/* ------------------------------------------------------------------ */

private val previewUser = UserEntity(
    id = "user-aarav",
    name = "Aarav Singh",
    role = UserRole.STUDENT,
    department = "Computer Science & Engineering",
    email = "aarav.singh@lpu.co.in",
    year = "3rd Year",
    section = "CSE-3A",
    rollNumber = "DB48213"
)

private val previewTeacher = UserEntity(
    id = "faculty-teacher-01",
    name = "Prof. Manish Kumar",
    role = UserRole.TEACHER,
    department = "Computer Science & Engineering",
    email = "manish.kumar@lpu.co.in",
    cabinNo = "Block 32 - Room 210",
    timing = "10:00 AM - 04:00 PM"
)

@Preview(showBackground = true, backgroundColor = 0xFF14151A, widthDp = 320, heightDp = 760)
@Composable
private fun SidebarStudentPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SidebarContent(
                user = previewUser,
                isFaculty = false,
                unreadCount = 2,
                pendingCount = 0,
                selectedRoute = NavRoutes.HOME,
                onNavigate = {},
                onLogout = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, widthDp = 320, heightDp = 760)
@Composable
private fun SidebarFacultyPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SidebarContent(
                user = previewTeacher,
                isFaculty = true,
                unreadCount = 4,
                pendingCount = 3,
                selectedRoute = NavRoutes.QUERY,
                onNavigate = {},
                onLogout = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, widthDp = 360, heightDp = 240)
@Composable
private fun TopBarPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            DoubtBridgeTopBar(
                title = "Dashboard",
                unreadCount = 3,
                avatarName = "Aarav Singh",
                avatarUri = null,
                onProfileClick = {},
                onMenuClick = {},
                onNotificationsClick = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, widthDp = 380, heightDp = 700)
@Composable
private fun MainLayoutChromePreview() {
    DoubtBridgeTheme(darkTheme = true) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                DoubtBridgeTopBar(
                    title = "Home",
                    unreadCount = 1,
                    avatarName = "Aarav Singh",
                    avatarUri = null,
                    onProfileClick = {},
                    onMenuClick = {},
                    onNotificationsClick = {}
                )
            }
        ) { padding: PaddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Main content area",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "The sidebar slides over this area",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}