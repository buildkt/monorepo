package com.buildkt.fieldservice.composition.navigation

sealed class FieldServiceRoute(val route: String) {
    data object Jobs : FieldServiceRoute("jobs")
    data class JobDetail(val jobId: String) : FieldServiceRoute("job/$jobId") {
        companion object {
            const val routePrefix = "job/{jobId}"
        }
    }
    data object AdminDashboard : FieldServiceRoute("admin")
    data object Clients : FieldServiceRoute("clients")
    data object History : FieldServiceRoute("history")
    data object Profile : FieldServiceRoute("profile")
    data object Login : FieldServiceRoute("login")

    companion object {
        const val navGraphRoute = "field_service_graph"
    }
}
