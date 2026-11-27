package com.doubtbridge.app.navigation

import android.net.Uri

/**
 * Every destination of the app in one place, plus builders for the routes that take arguments.
 */
object NavRoutes {

    /* ----------------------------- Top level ----------------------------- */

    const val LOGIN = "login"
    const val MAIN = "main_layout"

    const val CHAT = "chat_screen"
    const val CHAT_PATTERN = "chat_screen?${NavArgs.PARTNER_ID}={${NavArgs.PARTNER_ID}}&${NavArgs.PARTNER_NAME}={${NavArgs.PARTNER_NAME}}"

    /* ------------------------ Inside the main layout ---------------------- */

    const val HOME = "home"
    const val QUERY = "query"
    const val QUERY_PATTERN = "query?tab={tab}"
    const val FACULTY_DIRECTORY = "faculty_directory"
    const val ACADEMIC_DETAILS = "academic_details"
    const val HELPDESK = "helpdesk"
    const val PROFILE = "profile"
    const val ABOUT = "about"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"

    const val PROFESSOR_CHAT_SPLIT = "professor_chat_split"
    const val AI_CHATBOT = "ai_chatbot"
    const val FACULTY_CRUD = "faculty_crud"
    const val TEACHER_DASHBOARD = "teacher_dashboard"
    const val HOD_DASHBOARD = "hod_dashboard"
    const val HOS_DASHBOARD = "hos_dashboard"

    const val QUERY_ARG_TAB = "tab"
    const val QUERY_TAB_CHAT = 0
    const val QUERY_TAB_DOCUMENTS = 1

    /** Builds `chat_screen?partnerId=..&partnerName=..` */
    fun chat(partnerId: String, partnerName: String): String =
        "$CHAT?${NavArgs.PARTNER_ID}=${Uri.encode(partnerId)}" +
            "&${NavArgs.PARTNER_NAME}=${Uri.encode(partnerName)}"

    /** Builds `query?tab=0|1` */
    fun query(tab: Int = QUERY_TAB_CHAT): String = "$QUERY?$QUERY_ARG_TAB=$tab"

    /** Title shown in the top bar for a drawer destination. */
    fun titleFor(route: String?): String = when (route) {
        HOME -> "Dashboard"
        QUERY -> "Query"
        FACULTY_DIRECTORY -> "Faculty Directory"
        ACADEMIC_DETAILS -> "Academic Details"
        HELPDESK -> "Helpdesk"
        PROFILE -> "Profile"
        ABOUT -> "About"
        NOTIFICATIONS -> "Notifications"
        SETTINGS -> "Settings"
        PROFESSOR_CHAT_SPLIT -> "Professor Chat"
        AI_CHATBOT -> "AI Assistant"
        FACULTY_CRUD -> "Manage Faculty"
        TEACHER_DASHBOARD -> "Faculty Dashboard"
        HOD_DASHBOARD -> "HOD Console"
        HOS_DASHBOARD -> "Admin Console"
        else -> "DoubtBridge"
    }
}
