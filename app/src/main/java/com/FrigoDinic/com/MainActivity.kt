package com.FrigoDinic.com

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

enum class Role {
    CUSTOMER, MECHANIC, OWNER
}

enum class Status {
    PENDING, APPROVED, REJECTED, COMPLETED
}

enum class ScheduleFilter(val label: String) {
    DAY("Dan"),
    WEEK("Nedelja"),
    YEAR("Godina"),
    ALL("Sve")
}

data class Job(
    val id: Int,
    val customerName: String,
    val phone: String,
    val address: String,
    val problem: String,
    val date: String,          // Format: YYYY-MM-DD (npr. 2026-12-30)
    val time: String,
    val mechanic: String = "",
    val status: Status = Status.PENDING,
    val arrival: String = "",
    val finish: String = "",
    val work: String = "",
    val amount: String = "",
    val warrantyMonths: Int = 0,
    val review: String = "",
    val rating: Int = 0
)

object AppData {
    val jobs = mutableStateListOf<Job>()
    val mechanics = mutableStateListOf("Majstor 1", "Majstor 2", "Majstor 3")
    var nextId = 1

    fun updateJob(updated: Job) {
        val index = jobs.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            jobs[index] = updated
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MojaFirmaApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MojaFirmaApp() {
    var role by remember { mutableStateOf(Role.CUSTOMER) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FrigoDinic - Servis") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Izaberi prikaz", style = MaterialTheme.typography.titleMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = role == Role.CUSTOMER,
                    onClick = { role = Role.CUSTOMER },
                    label = { Text("Mušterija") }
                )
                FilterChip(
                    selected = role == Role.MECHANIC,
                    onClick = { role = Role.MECHANIC },
                    label = { Text("Majstor") }
                )
                FilterChip(
                    selected = role == Role.OWNER,
                    onClick = { role = Role.OWNER },
                    label = { Text("Vlasnik") }
                )
            }

            HorizontalDivider()

            when (role) {
                Role.CUSTOMER -> CustomerScreen()
                Role.MECHANIC -> MechanicScreen()
                Role.OWNER -> OwnerScreen()
            }
        }
    }
}

// ==========================================
// EKRAN ZA MUŠTERIJU
// ==========================================
@Composable
fun CustomerScreen() {
    var myPhoneFilter by remember { mutableStateOf("") }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var problem by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var time by remember { mutableStateOf("10:00") }
    var message by remember { mutableStateOf("") }

    Text("ZAKAZIVANJE SERVISA", style = MaterialTheme.typography.titleLarge)

    OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Ime i prezime") },
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("Broj telefona") },
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = address,
        onValueChange = { address = it },
        label = { Text("Adresa") },
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = problem,
        onValueChange = { problem = it },
        label = { Text("Opis kvara") },
        modifier = Modifier.fillMaxWidth()
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Datum (YYYY-MM-DD)") },
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = time,
            onValueChange = { time = it },
            label = { Text("Vreme") },
            modifier = Modifier.weight(1f)
        )
    }

    Button(
        onClick = {
            AppData.jobs.add(
                Job(
                    id = AppData.nextId++,
                    customerName = name.trim(),
                    phone = phone.trim(),
                    address = address.trim(),
                    problem = problem.trim(),
                    date = date.trim(),
                    time = time.trim()
                )
            )
            myPhoneFilter = phone.trim()
            message = "Zahtev je poslat! Videćete ga ispod kada unesete svoj broj."
            name = ""
            phone = ""
            address = ""
            problem = ""
        },
        enabled = name.isNotBlank() && phone.isNotBlank() && address.isNotBlank() && problem.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Pošalji zahtev")
    }

    if (message.isNotBlank()) {
        Text(message, color = MaterialTheme.colorScheme.primary)
    }

    HorizontalDivider()

    Text("MOJI TERMINI", style = MaterialTheme.typography.titleMedium)
    Text(
        "Unesite svoj broj telefona da biste videli samo vaše zakazane termine:",
        style = MaterialTheme.typography.bodySmall
    )
    OutlinedTextField(
        value = myPhoneFilter,
        onValueChange = { myPhoneFilter = it },
        label = { Text("Vaš broj telefona") },
        modifier = Modifier.fillMaxWidth()
    )

    val myJobs = if (myPhoneFilter.isBlank()) {
        emptyList()
    } else {
        AppData.jobs.filter { it.phone.equals(myPhoneFilter.trim(), ignoreCase = true) }
    }

    if (myPhoneFilter.isNotBlank() && myJobs.isEmpty()) {
        Text("Nema termina za broj: $myPhoneFilter")
    }

    myJobs.forEach { job ->
        CustomerJobCard(job)
    }
}

@Composable
fun CustomerJobCard(job: Job) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Termin #${job.id}", style = MaterialTheme.typography.titleMedium)
            Text("Datum: ${job.date} u ${job.time}")
            Text("Kvar: ${job.problem}")
            Text("Status: ${statusText(job.status)}")

            if (job.status == Status.APPROVED && job.mechanic.isNotBlank()) {
                Text("Dodeljen majstor: ${job.mechanic}")
            }

            if (job.status == Status.COMPLETED) {
                HorizontalDivider()
                Text("Urađeno: ${job.work}")
                Text("Naplaćeno: ${job.amount} RSD")
                Text("Garancija: ${warrantyText(job.warrantyMonths)}")

                if (job.review.isBlank()) {
                    var rating by remember { mutableIntStateOf(5) }
                    var reviewText by remember { mutableStateOf("") }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Ostavite recenziju (vidi samo vlasnik):", style = MaterialTheme.typography.labelLarge)

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { number ->
                            FilterChip(
                                selected = rating == number,
                                onClick = { rating = number },
                                label = { Text("$number★") }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        label = { Text("Vaš komentar") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            AppData.updateJob(job.copy(rating = rating, review = reviewText.trim()))
                        },
                        enabled = reviewText.isNotBlank()
                    ) {
                        Text("Pošalji recenziju")
                    }
                } else {
                    Text(
                        "Hvala na recenziji! (Vaša ocena je poslata vlasniku)",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// ==========================================
// EKRAN ZA MAJSTORA
// ==========================================
@Composable
fun MechanicScreen() {
    var activeMechanic by remember { mutableStateOf(AppData.mechanics.first()) }
    var filter by remember { mutableStateOf(ScheduleFilter.DAY) }
    var referenceDate by remember { mutableStateOf(LocalDate.now().toString()) }

    Text("RASPORED MAJSTORA", style = MaterialTheme.typography.titleLarge)

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AppData.mechanics.forEach { mechanic ->
            FilterChip(
                selected = activeMechanic == mechanic,
                onClick = { activeMechanic = mechanic },
                label = { Text(mechanic) }
            )
        }
    }

    Text("Prikaz rasporeda:", style = MaterialTheme.typography.labelLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ScheduleFilter.entries.forEach { option ->
            FilterChip(
                selected = filter == option,
                onClick = { filter = option },
                label = { Text(option.label) }
            )
        }
    }

    if (filter != ScheduleFilter.ALL) {
        OutlinedTextField(
            value = referenceDate,
            onValueChange = { referenceDate = it },
            label = { Text("Datum za pregled (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth()
        )
    }

    val myScheduledJobs = AppData.jobs.filter { job ->
        job.mechanic == activeMechanic &&
                (job.status == Status.APPROVED || job.status == Status.COMPLETED) &&
                matchesDateFilter(job.date, referenceDate, filter)
    }

    Text("Moji zadaci (${myScheduledJobs.size})", style = MaterialTheme.typography.titleMedium)

    if (myScheduledJobs.isEmpty()) {
        Text("Nema dodeljenih poslova za izabrani period.")
    }

    myScheduledJobs.forEach { job ->
        MechanicJobCard(job)
    }

    HorizontalDivider()

    Text("Svi zahtevi u sistemu (${AppData.jobs.size})", style = MaterialTheme.typography.titleMedium)
    AppData.jobs.forEach { job ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp)) {
                Text("#${job.id} | ${job.date} ${job.time} | ${statusText(job.status)}")
                Text("${job.customerName} - ${job.address} (${job.phone})")
                Text("Kvar: ${job.problem}")
                if (job.mechanic.isNotBlank()) Text("Majstor: ${job.mechanic}")
            }
        }
    }
}

@Composable
fun MechanicJobCard(job: Job) {
    var arrival by remember(job.id) { mutableStateOf(job.arrival) }
    var finish by remember(job.id) { mutableStateOf(job.finish) }
    var work by remember(job.id) { mutableStateOf(job.work) }
    var amount by remember(job.id) { mutableStateOf(job.amount) }
    var warranty by remember(job.id) { mutableIntStateOf(job.warrantyMonths) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Posao #${job.id} - ${job.customerName}", style = MaterialTheme.typography.titleMedium)
            Text("Termin: ${job.date} u ${job.time}")
            Text("Adresa: ${job.address} | Tel: ${job.phone}")
            Text("Kvar: ${job.problem}")
            Text("Status: ${statusText(job.status)}")

            OutlinedTextField(
                value = arrival,
                onValueChange = { arrival = it },
                label = { Text("Kad sam stigao (npr. 10:15)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = finish,
                onValueChange = { finish = it },
                label = { Text("Kad sam završio (npr. 11:30)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = work,
                onValueChange = { work = it },
                label = { Text("Šta je urađeno") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Naplaćeno (RSD)") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Garancija:", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0, 6, 12, 24, 36).forEach { months ->
                    FilterChip(
                        selected = warranty == months,
                        onClick = { warranty = months },
                        label = { Text(warrantyText(months)) }
                    )
                }
            }

            Button(
                onClick = {
                    AppData.updateJob(
                        job.copy(
                            arrival = arrival.trim(),
                            finish = finish.trim(),
                            work = work.trim(),
                            amount = amount.trim(),
                            warrantyMonths = warranty,
                            status = Status.COMPLETED
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (job.status == Status.COMPLETED) "Ažuriraj izveštaj" else "Završi posao i sačuvaj")
            }
        }
    }
}

// ==========================================
// EKRAN ZA VLASNIKA
// ==========================================
@Composable
fun OwnerScreen() {
    val totalIncome = AppData.jobs
        .filter { it.status == Status.COMPLETED }
        .sumOf { it.amount.toDoubleOrNull() ?: 0.0 }

    Text("ADMINISTRACIJA (VLASNIK)", style = MaterialTheme.typography.titleLarge)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Ukupno zahteva: ${AppData.jobs.size}")
            Text("Na čekanju: ${AppData.jobs.count { it.status == Status.PENDING }}")
            Text("U rasporedu: ${AppData.jobs.count { it.status == Status.APPROVED }}")
            Text("Završeni poslovi: ${AppData.jobs.count { it.status == Status.COMPLETED }}")
            Text("Ukupna naplata: $totalIncome RSD", style = MaterialTheme.typography.titleMedium)
        }
    }

    HorizontalDivider()

    Text("ZAHTEVI I RASPORED", style = MaterialTheme.typography.titleMedium)
    if (AppData.jobs.isEmpty()) {
        Text("Trenutno nema poslatih zahteva.")
    }

    AppData.jobs.forEach { job ->
        OwnerJobCard(job)
    }

    HorizontalDivider()

    Text("RECENZIJE MUŠTERIJA (SAMO VLASNIK VIDI)", style = MaterialTheme.typography.titleMedium)
    val reviewedJobs = AppData.jobs.filter { it.review.isNotBlank() }
    if (reviewedJobs.isEmpty()) {
        Text("Još nema recenzija.")
    }
    reviewedJobs.forEach { job ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Mušterija: ${job.customerName} (Majstor: ${job.mechanic})")
                Text("Ocena: ${job.rating}/5 ★")
                Text("\"${job.review}\"")
            }
        }
    }
}

@Composable
fun OwnerJobCard(job: Job) {
    var selectedMechanic by remember(job.id) {
        mutableStateOf(job.mechanic.ifBlank { AppData.mechanics.first() })
    }
    var assignedDate by remember(job.id) { mutableStateOf(job.date) }
    var assignedTime by remember(job.id) { mutableStateOf(job.time) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Zahtev #${job.id} - ${statusText(job.status)}", style = MaterialTheme.typography.titleMedium)
            Text("Mušterija: ${job.customerName} (${job.phone})")
            Text("Adresa: ${job.address}")
            Text("Kvar: ${job.problem}")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = assignedDate,
                    onValueChange = { assignedDate = it },
                    label = { Text("Datum u rasporedu") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = assignedTime,
                    onValueChange = { assignedTime = it },
                    label = { Text("Vreme") },
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Dodeli majstora:")
            AppData.mechanics.forEach { mechanic ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedMechanic == mechanic,
                        onClick = { selectedMechanic = mechanic }
                    )
                    Text(mechanic)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        AppData.updateJob(
                            job.copy(
                                mechanic = selectedMechanic,
                                date = assignedDate.trim(),
                                time = assignedTime.trim(),
                                status = Status.APPROVED
                            )
                        )
                    }
                ) {
                    Text("Ubaci u raspored")
                }

                OutlinedButton(
                    onClick = {
                        AppData.updateJob(job.copy(status = Status.REJECTED))
                    }
                ) {
                    Text("Odbij")
                }
            }

            if (job.status == Status.COMPLETED) {
                HorizontalDivider()
                Text("Izveštaj majstora (${job.mechanic}):", style = MaterialTheme.typography.labelLarge)
                Text("Stigao: ${job.arrival} | Završio: ${job.finish}")
                Text("Urađeno: ${job.work}")
                Text("Naplaćeno: ${job.amount} RSD")
                Text("Garancija: ${warrantyText(job.warrantyMonths)}")
            }
        }
    }
}

// ==========================================
// POMOĆNE FUNKCIJE
// ==========================================
fun statusText(status: Status): String = when (status) {
    Status.PENDING -> "Na čekanju"
    Status.APPROVED -> "Zakazano (u rasporedu)"
    Status.REJECTED -> "Odbijeno"
    Status.COMPLETED -> "Završeno"
}

fun warrantyText(months: Int): String = when (months) {
    0 -> "Bez garancije"
    12 -> "1 god"
    24 -> "2 god"
    36 -> "3 god"
    else -> "$months m"
}

fun matchesDateFilter(jobDateStr: String, refDateStr: String, filter: ScheduleFilter): Boolean {
    if (filter == ScheduleFilter.ALL) return true
    return try {
        val jobDate = LocalDate.parse(jobDateStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
        val refDate = LocalDate.parse(refDateStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
        val weekFields = WeekFields.of(Locale.getDefault())

        when (filter) {
            ScheduleFilter.DAY -> jobDate == refDate
            ScheduleFilter.WEEK ->
                jobDate.year == refDate.year &&
                        jobDate.get(weekFields.weekOfWeekBasedYear()) == refDate.get(weekFields.weekOfWeekBasedYear())
            ScheduleFilter.YEAR -> jobDate.year == refDate.year
            ScheduleFilter.ALL -> true
        }
    } catch (_: Exception) {
        true
    }
}
