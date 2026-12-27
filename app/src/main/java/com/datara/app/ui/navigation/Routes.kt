package com.datara.app.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val MAIN = "main"
    const val DASHBOARD = "dashboard"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val NAKES_DASHBOARD = "nakes_dashboard"
    const val CONSENT = "consent"
    const val VISIT_DETAIL = "visit/{visitId}"

    fun visitDetail(visitId: String): String = "visit/$visitId"
}
