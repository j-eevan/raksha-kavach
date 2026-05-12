package com.example.rk.navigation

sealed class Screen(val route: String) {
    object Splash       : Screen("splash")
    object Dashboard    : Screen("dashboard")
    object TaskSelector : Screen("task_selector")
    object Checklist    : Screen("checklist")
    object RiskMeter    : Screen("risk_meter")
    object AvatarView   : Screen("avatar_view")
    object Quiz         : Screen("quiz")
    object IncidentLog  : Screen("incident_log")
    object NewIncident  : Screen("new_incident")
    object SafetyScore  : Screen("safety_score")
    object Settings     : Screen("settings")
}
