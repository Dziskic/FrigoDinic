package com.FrigoDinic.com

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun WorkerTasksView(
    currentUser: AuthUser,
    allTasks: List<WorkTask>,
    onSubmitReport: (taskId: String, isCompleted: Boolean, report: TaskCompletionReport) -> Unit
) {
    // Radnik/majstor vidi isključivo svoje zadatke
    val myTasks = remember(allTasks, currentUser.id) {
        allTasks.filter { it.assignedUserId == currentUser.id }
            .sortedWith(compareBy({ it.isCompleted }, { it.date }, { it.startHour }))
    }

    var taskForReport by remember { mutableStateOf<WorkTask?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Moji zadaci",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Štikliraj odrađen zadatak i upiši šta je rađeno i koliko je naplaćeno.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        if (myTasks.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "Trenutno nemaš dodeljenih zadataka.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(myTasks, key = { it.id }) { task ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (task.isCompleted)
                            MaterialTheme.colorScheme.surfaceVariant
                        else
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = {
                                    // Otvori dijalog za upis rada i naplate pri štikliranju ili izmeni
                                    taskForReport = task
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.title, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${task.date}  •  ${"%02d:00".format(task.startHour)}–${"%02d:00".format(task.endHour)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (task.clientAddress.isNotBlank()) {
                                    Text(
                                        text = task.clientAddress,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                    )
                                }
                            }
                        }

                        if (task.report != null) {
                            HorizontalDivider()
                            Text(
                                text = "Odrađeno: ${task.report.workDone}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Naplaćeno: ${"%.2f".format(task.report.amountCharged)} RSD",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (task.report.note.isNotBlank()) {
                                Text(
                                    text = "Napomena: ${task.report.note}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { taskForReport = task }) {
                                Text(if (task.isCompleted) "Izmeni izveštaj" else "Završi i upiši naplatu")
                            }
                        }
                    }
                }
            }
        }
    }

    taskForReport?.let { selectedTask ->
        TaskReportDialog(
            task = selectedTask,
            onDismiss = { taskForReport = null },
            onSave = { report ->
                onSubmitReport(selectedTask.id, true, report)
                taskForReport = null
            }
        )
    }
}

@Composable
private fun TaskReportDialog(
    task: WorkTask,
    onDismiss: () -> Unit,
    onSave: (TaskCompletionReport) -> Unit
) {
    var workDone by remember { mutableStateOf(task.report?.workDone.orEmpty()) }
    var amountText by remember { mutableStateOf(task.report?.amountCharged?.takeIf { it > 0 }?.toString().orEmpty()) }
    var note by remember { mutableStateOf(task.report?.note.orEmpty()) }

    val parsedAmount = amountText.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Izveštaj: ${task.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = workDone,
                    onValueChange = { workDone = it },
                    label = { Text("Šta je urađeno?") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Naplaćeni iznos (RSD)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Napomena (materijal, delovi...)") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = workDone.isNotBlank() && parsedAmount != null && parsedAmount >= 0.0,
                onClick = {
                    onSave(
                        TaskCompletionReport(
                            workDone = workDone.trim(),
                            amountCharged = parsedAmount ?: 0.0,
                            note = note.trim()
                        )
                    )
                }
            ) {
                Text("Sačuvaj i štikliraj")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Otkaži") }
        }
    )
}
