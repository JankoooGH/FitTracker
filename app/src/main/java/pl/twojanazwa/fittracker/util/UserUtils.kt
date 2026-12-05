package pl.twojanazwa.fittracker.util

fun userInitials(name: String, email: String): String {
    val trimmedName = name.trim()
    if (trimmedName.isNotBlank()) {
        val words = trimmedName.split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            words.isEmpty() -> "?"
            words.size == 1 -> words.first().first().uppercase()
            else -> "${words.first().first()}${words.last().first()}".uppercase()
        }
    }

    val trimmedEmail = email.trim()
    if (trimmedEmail.isNotBlank()) {
        val localPart = trimmedEmail.substringBefore('@')
        val parts = localPart.split(Regex("[._\\-+]")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts.first().first().uppercase()
            else -> "${parts.first().first()}${parts.last().first()}".uppercase()
        }
    }

    return "?"
}
