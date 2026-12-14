package com.roy.ngong.navigation

object AppDestinations {
    const val SIGN_UP_ROUTE = "sign_up_route"
    const val PROFILE_ROUTE = "profile_screen_route"
    const val SPLASH_ROUTE = "splash_route"
    const val LOGIN_ROUTE = "login_route"
    const val HOME_SCREEN_ROUTE = "home"
    const val CALENDAR_ROUTE = "calendar"
    const val ADD_EDIT_EVENT_ROUTE = "add_edit_event/{dateString}"
    const val RESOURCE_ENTRY_ROUTE = "resource_entry"
    const val RESOURCE_EDIT_ROUTE = "resource_edit"
    const val DVBS_RESOURCE_ENTRY_ROUTE = "dvbs_resource_entry"
    const val DVBS_REGISTRATION_ENTRY_ROUTE = "dvbs_registration_entry"
    const val DVBS_ADMIN_REGISTRATIONS_ROUTE = "dvbs_admin_registrations"
    const val DVBS_ADMIN_RESOURCES_ROUTE = "dvbs_admin_resources"
    const val ADMIN_DASHBOARD_ROUTE = "admin_dashboard" // For the main admin area after login
    const val ADMIN_MANAGE_CONTROLS_ROUTE = "admin_manage_controls"
    const val ADMIN_REPORTS_LIST_ROUTE = "admin_reports_list"
    const val ADMIN_REPORTS_DETAIL_ROUTE = "admin_reports_detail/{date}"
    const val ADMIN_ADD_ENTRY_ROUTE = "admin_add_entry"
    const val ADMIN_INVENTORY_ROUTE = "admin_inventory"

    fun dvbsResourceEntryRoute(id: String? = null): String {
        return if (id != null) "dvbs_resource_entry?id=$id" else "dvbs_resource_entry"
    }

    fun dvbsRegistrationEntryRoute(id: String? = null): String {
        return if (id != null) "dvbs_registration_entry?id=$id" else "dvbs_registration_entry"
    }

    fun reportDetailRoute(date: String): String {
        return "admin_reports_detail/$date"
    }

    fun addEditEventRoute(date: String): String {
        // Must match ADD_EDIT_EVENT_ROUTE ("add_edit_event/{dateString}"); the old
        // "admin_add_event/..." address had no screen and crashed the app.
        return "add_edit_event/$date"
    }
}