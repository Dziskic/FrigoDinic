private const val OWNER_EMAIL = "djole330iix@gmail.com"

fun isOwnerEmail(email: String): Boolean =
    email.trim().equals(OWNER_EMAIL, ignoreCase = true)

data class SignUpWithPasswordRequest(
    val fullName: String,
    val email: String,
    val password: String
)
