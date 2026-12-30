package com.datara.app.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val MAIN = "main"
    const val DASHBOARD = "dashboard"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val NAKES_DASHBOARD = "nakes_dashboard"
    const val NAKES_VISITS = "nakes_visits/{patientId}/{facilityId}"
    const val CONSENT = "consent"
    const val VISIT_DETAIL = "visit/{visitId}"
    const val ADD_VISIT = "add_visit/{patientId}/{facilityId}"
    const val EDIT_VISIT = "edit_visit/{visitId}"
    const val REGISTER = "register"
    const val EXAMINATION = "examination/{patientId}/{facilityId}"

    fun visitDetail(visitId: String): String = "visit/$visitId"
    fun nakesVisits(patientId: String, facilityId: String): String =
        "nakes_visits/$patientId/$facilityId"
    fun addVisit(patientId: String, facilityId: String): String =
        "add_visit/$patientId/$facilityId"
    fun editVisit(visitId: String): String = "edit_visit/$visitId"
    fun examination(patientId: String, facilityId: String): String =
        "examination/$patientId/$facilityId"
}
