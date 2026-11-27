package mx.edu.utez.hotel.navigation

sealed class AppRoutes(val route: String) {
    object Login : AppRoutes("login")
    object Register : AppRoutes("register")

    object AddRoom : AppRoutes("add_room")

    object ClientProfile : AppRoutes("client_profile")
    object ClientHome : AppRoutes("client_home/{userId}") {
        fun createRoute(userId: Int) = "client_home/$userId"
    }
    object AdminDashboard : AppRoutes("admin_dashboard/{userId}") {
        fun createRoute(userId: Int) = "admin_dashboard/$userId"
    }
}