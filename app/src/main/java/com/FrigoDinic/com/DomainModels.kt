enum class ServiceCategory(val label: String) {
    REPAIR("Popravka"),
    INSTALLATION("Montaža"),
    SERVICE("Servis"),
    MAINTENANCE("Održavanje")
}

data class CreateReviewRequest(
    val taskId: String,
    val authorName: String,
    val masterName: String,
    val serviceCategory: String,
    val rating: Int,
    val comment: String
)
