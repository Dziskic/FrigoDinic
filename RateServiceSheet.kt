package com.FrigoDinic.com

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun RateServiceCard(
    availableMasters: List<String>,
    defaultTaskId: String = "",
    isSubmitting: Boolean = false,
    onSubmitReview: (CreateReviewRequest) -> Unit
) {
    var authorName by remember { mutableStateOf("") }
    var masterName by remember { mutableStateOf(availableMasters.firstOrNull().orEmpty()) }
    var taskId by remember { mutableStateOf(defaultTaskId) }
    var selectedCategory by remember { mutableStateOf(ServiceCategory.REPAIR) }
    var rating by remember { mutableIntStateOf(10) }
    var comment by remember { mutableStateOf("") }

    val canSubmit = !isSubmitting &&
        authorName.isNotBlank() &&
        masterName.isNotBlank() &&
        rating in 1..10 &&
        comment.trim().length >= 3

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Oceni pruženu uslugu (1–10)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ServiceCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category.label) }
                    )
                }
            }

            // Ocena brojevima od 1 do 10
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Ocena: $rating / 10",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((1..10).toList()) { value ->
                        FilterChip(
                            selected = rating == value,
                            onClick = { rating = value },
                            label = { Text("$value") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = authorName,
                onValueChange = { authorName = it },
                label = { Text("Vaše ime i prezime") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = masterName,
                onValueChange = { masterName = it },
                label = { Text("Majstor / ekipa") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = taskId,
                onValueChange = { taskId = it },
                label = { Text("Broj naloga / računa (opciono)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Utisak o usluzi") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSubmitReview(
                        CreateReviewRequest(
                            taskId = taskId.trim().ifBlank { "NALOG-${System.currentTimeMillis()}" },
                            authorName = authorName.trim(),
                            masterName = masterName.trim(),
                            serviceCategory = selectedCategory.name,
                            rating = rating.coerceIn(1, 10),
                            comment = comment.trim()
                        )
                    )
                    comment = ""
                },
                enabled = canSubmit,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Pošalji ocenu")
                }
            }
        }
    }
}
