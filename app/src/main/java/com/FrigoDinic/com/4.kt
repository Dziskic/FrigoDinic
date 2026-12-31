import java.time.LocalDate
import java.time.YearMonth

data class MasterProfile(
    val id: String,
    val name: String
)

data class MasterTask(
    val id: String,
    val masterId: String,
    val date: LocalDate,
    val startHour: Int, // npr. 9 = 09:00
    val endHour: Int,   // npr. 14 = 14:00
    val title: String,
    val clientAddress: String = ""
)

enum class DayStatus { FREE, BUSY }

fun tasksForMasterOnDate(
    tasks: List<MasterTask>,
    masterId: String,
    date: LocalDate
): List<MasterTask> =
    tasks
        .filter { it.masterId == masterId && it.date == date }
        .sortedBy { it.startHour }

fun hasTimeConflict(
    tasks: List<MasterTask>,
    masterId: String,
    date: LocalDate,
    startHour: Int,
    endHour: Int
): Boolean {
    if (endHour <= startHour) return true
    return tasksForMasterOnDate(tasks, masterId, date).any { existing ->
        startHour < existing.endHour && endHour > existing.startHour
    }
}

fun totalBookedHours(dayTasks: List<MasterTask>): Int =
    dayTasks.sumOf { (it.endHour - it.startHour).coerceAtLeast(0) }

fun monthDays(year: Int, month: Int): List<LocalDate?> {
    val ym = YearMonth.of(year, month)
    val firstDayOfWeek = ym.atDay(1).dayOfWeek.value // 1 = Pon ... 7 = Ned
    val leadingBlanks = firstDayOfWeek - 1
    val days = (1..ym.lengthOfMonth()).map { day -> ym.atDay(day) }
    return List(leadingBlanks) { null } + days
}
