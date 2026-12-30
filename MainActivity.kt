
package com.FrigoDinic.com

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class Role {
    OWNER, MECHANIC, CUSTOMER
}

enum class Status {
    PENDING, APPROVED, REJECTED, COMPLETED
}

data class Job(
    val id: Int,
    val name: String,
    val phone: String,
    val address: String,
    val problem: String,
    val date: String,
    val time: String,
    var mechanic: String = "",
    var status: Status = Status.PENDING,
    var arrival: String = "",
    var finish: String = "",
    var work: String = "",
    var amount: String = "",
    var warranty: Int = 0,
    var review: String = "",
    var rating: Int = 0
)

object AppData {
    val jobs = mutableStateListOf<Job>()
    val mechanics = mutableStateListOf("Majstor 1", "Majstor 2")
    var nextId = 1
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

@Composable
fun MojaFirmaApp() {
    var role by remember { mutableStateOf(Role.CUSTOMER) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MOJA FIRMA") }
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

            Text("Izaberi prikaz")

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { role = Role.CUSTOMER }) {
                    Text("Mušterija")
                }

                Button(onClick = { role = Role.MECHANIC }) {
                    Text("Majstor")
                }

                Button(onClick = { role = Role.OWNER }) {
                    Text("Vlasnik")
                }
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

@Composable
fun CustomerScreen() {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var problem by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Text("ZAKAZIVANJE SERVISA",
        style = MaterialTheme.typography.titleLarge)

    OutlinedTextField(name, { name = it }, label = { Text("Ime i prezime") })
    OutlinedTextField(phone, { phone = it }, label = { Text("Telefon") })
    OutlinedTextField(address, { address = it }, label = { Text("Adresa") })
    OutlinedTextField(problem, { problem = it }, label = { Text("Opis kvara") })
    OutlinedTextField(date, { date = it }, label = { Text("Željeni datum") })
    OutlinedTextField(time, { time = it }, label = { Text("Željeno vreme") })

    Button(
        onClick = {
            AppData.jobs.add(
                Job(
                    id = AppData.nextId++,
                    name = name,
                    phone = phone,
                    address = address,
                    problem = problem,
                    date = date,
                    time = time
                )
            )
            message = "Zahtev je poslat."
            name = ""
            phone = ""
            address = ""
            problem = ""
            date = ""
            time = ""
        },
        enabled = name.isNotBlank() &&
                phone.isNotBlank() &&
                address.isNotBlank() &&
                problem.isNotBlank()
    ) {
        Text("Pošalji zahtev")
    }

    Text(message)

    HorizontalDivider()

    Text("MOJI TERMINI", style = MaterialTheme.typography.titleMedium)

    // Demo prikaz: bez korisničkih naloga ne može se
    // pouzdano utvrditi koji zahtev pripada prijavljenoj mušteriji.
    AppData.jobs.forEach { job ->
        JobCard(job)
    }
}

@Composable
fun MechanicScreen() {
    Text("RASPORED MAJSTORA",
        style = MaterialTheme.typography.titleLarge)

    AppData.jobs
        .filter { it.status == Status.APPROVED && it.mechanic == "Majstor 1" }
        .forEach { job ->
            MechanicJobCard(job)
        }

    Text("Svi zahtevi")

    AppData.jobs.forEach { job ->
        JobCard(job)
    }
}

@Composable
fun MechanicJobCard(job: Job) {
    var arrival by remember { mutableStateOf(job.arrival) }
    var finish by remember { mutableStateOf(job.finish) }
    var work by remember { mutableStateOf(job.work) }
    var amount by remember { mutableStateOf(job.amount) }
    var warranty by remember { mutableIntStateOf(job.warranty) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(job.name, style = MaterialTheme.typography.titleMedium)
            Text("Telefon: ${job.phone}")
            Text("Adresa: ${job.address}")
            Text("Problem: ${job.problem}")
            Text("Termin: ${job.date} u ${job.time}")

            OutlinedTextField(arrival, { arrival = it },
                label = { Text("Vreme dolaska") })

            OutlinedTextField(finish, { finish = it },
                label = { Text("Vreme završetka") })

            OutlinedTextField(work, { work = it },
                label = { Text("Šta je urađeno") })

            OutlinedTextField(amount, { amount = it },
                label = { Text("Naplaćeno RSD") })

            Text("Garancija")

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(0, 6, 12, 24, 36).forEach { months ->
                    FilterChip(
                        selected = warranty == months,
                        onClick = { warranty = months },
                        label = {
                            Text(if (months == 0) "Bez" else "$months m")
                        }
                    )
                }
            }

            Button(onClick = {
                job.arrival = arrival
                job.finish = finish
                job.work = work
                job.amount = amount
                job.warranty = warranty
                job.status = Status.COMPLETED
            }) {
                Text("Završi posao i sačuvaj")
            }
        }
    }
}

@Composable
fun OwnerScreen() {
    Text("ADMINISTRACIJA",
        style = MaterialTheme.typography.titleLarge)

    Text("Ukupno zahteva: ${AppData.jobs.size}")
    Text("Završeni poslovi: ${AppData.jobs.count { it.status == Status.COMPLETED }}")

    val income = AppData.jobs
        .filter { it.status == Status.COMPLETED }
        .sumOf { it.amount.toDoubleOrNull() ?: 0.0 }

    Text("Ukupna naplata: $income RSD")

    HorizontalDivider()

    Text("ZAHTEVI MUŠTERIJA",
        style = MaterialTheme.typography.titleMedium)

    AppData.jobs.forEach { job ->
        OwnerJobCard(job)
    }

    HorizontalDivider()

    Text("RECENZIJE")

    AppData.jobs.filter { it.review.isNotBlank() }.forEach { job ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("Mušterija: ${job.name}")
                Text("Ocena: ${job.rating}/5")
                Text(job.review)
            }
        }
    }
}

@Composable
fun OwnerJobCard(job: Job) {
    var selectedMechanic by remember {
        mutableStateOf(job.mechanic)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Zahtev #${job.id}",
                style = MaterialTheme.typography.titleMedium)

            Text("Mušterija: ${job.name}")
            Text("Telefon: ${job.phone}")
            Text("Adresa: ${job.address}")
            Text("Kvar: ${job.problem}")
            Text("Željeni termin: ${job.date} ${job.time}")
            Text("Status: ${job.status}")

            Text("Dodeli majstora")

            AppData.mechanics.forEach { mechanic ->
                Row {
                    RadioButton(
                        selected = selectedMechanic == mechanic,
                        onClick = { selectedMechanic = mechanic }
                    )
                    Text(mechanic)
                }
            }

            Button(onClick = {
                job.mechanic = selectedMechanic
                job.status = Status.APPROVED
            }) {
                Text("Odobri i dodeli")
            }

            OutlinedButton(onClick = {
                job.status = Status.REJECTED
            }) {
                Text("Odbij zahtev")
            }

            if (job.status == Status.COMPLETED) {
                Text("Dolazak: ${job.arrival}")
                Text("Završetak: ${job.finish}")
                Text("Radovi: ${job.work}")
                Text("Naplata: ${job.amount} RSD")
                Text("Garancija: ${job.warranty} meseci")
            }
        }
    }
}

@Composable
fun JobCard(job: Job) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text("Zahtev #${job.id}")
            Text("Datum: ${job.date} ${job.time}")
            Text("Status: ${job.status}")
            Text("Problem: ${job.problem}")

            if (job.status == Status.COMPLETED) {
                Text("Radovi: ${job.work}")
                Text("Garancija: ${job.warranty} meseci")
            }

            if (job.status == Status.COMPLETED) {
                var rating by remember { mutableIntStateOf(job.rating) }
                var review by remember { mutableStateOf(job.review) }

                Text("Oceni uslugu")

                Row {
                    (1..5).forEach { number ->
                        FilterChip(
                            selected = rating == number,
                            onClick = { rating = number },
                            label = { Text("$number") }
                        )
                    }
                }

                OutlinedTextField(
                    review,
                    { review = it },
                    label = { Text("Komentar") }
                )

                Button(onClick = {
                    job.rating = rating
                    job.review = review
                }) {
                    Text("Pošalji recenziju")
                }
            }
        }
    }
}
