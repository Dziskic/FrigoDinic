enum class AccountRole { OWNER, MASTER, WORKER }
enum class AccountStatus { PENDING, ACTIVE, DISABLED }

data class AuthUser(
    val id: String,
    val fullName: String,
    val email: String,
    val role: AccountRole,
    val status: AccountStatus
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val fullName: String,
    val email: String,
    val password: String
)

data class ClaimOwnerRequest(
    val code: String
)

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val user: AuthUser,
    val hasOwnerAlready: Boolean
)
