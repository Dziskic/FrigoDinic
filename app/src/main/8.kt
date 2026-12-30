enum class SocialProvider(val wireName: String) {
    GOOGLE("google"),
    FACEBOOK("facebook"),
    APPLE("apple")
}

data class SocialLoginRequest(
    val provider: String,
    val idTokenOrAccessToken: String,
    val fullName: String? = null
)

data class LinkProviderRequest(
    val provider: String,
    val idTokenOrAccessToken: String
)

data class LinkedAccount(
    val provider: SocialProvider,
    val providerEmail: String? = null,
    val linkedAt: String = ""
)
