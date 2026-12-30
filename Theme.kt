@Composable
fun FrigoDinicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FrigoColorScheme,
        typography = FrigoTypography,
        content = content
    )
}
