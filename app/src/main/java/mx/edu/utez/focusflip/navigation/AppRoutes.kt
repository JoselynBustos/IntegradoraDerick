package mx.edu.utez.focusflip.navigation

sealed class AppRoutes(val route: String) {
    data object Login : AppRoutes("login")
    data object Register : AppRoutes("register")
    data object Dashboard : AppRoutes("dashboard")
    data object OledFocus : AppRoutes("oled_focus")
    data object CreateSession : AppRoutes("create_session")
    data object History : AppRoutes("history")
    data object Profile : AppRoutes("profile")
}
