package dz.chu.constantine.moumougardien

data class Officer(
    val id: String,
    val fullName: String,
    val groupNumber: Int,
    val isActive: Boolean = true
)

data class DutyPost(val name: String, val required: Int)

data class Assignment(
    val officerId: String,
    val postName: String,
    val dutyDate: String,
    val groupNumber: Int
)

val dutyPosts = listOf(
    DutyPost("المدخل الرئيسي", 2),
    DutyPost("الاستعجالات", 2),
    DutyPost("الرواق", 1),
    DutyPost("السكانير", 1),
    DutyPost("الأمومة", 1),
    DutyPost("أمراض القلب", 1),
    DutyPost("الطب الداخلي", 1),
    DutyPost("ابن سينا", 1)
)

/*
 * Initial fair-rotation helper:
 * officers are sorted by the number of times they previously held each post.
 * The final production version must persist assignment history in Firestore
 * and exclude officers on approved leave or absence.
 */
fun buildAssignments(
    officers: List<Officer>,
    date: String,
    previousPostCounts: Map<String, Map<String, Int>> = emptyMap()
): List<Assignment> {
    val result = mutableListOf<Assignment>()
    for (group in 1..5) {
        val available = officers.filter { it.groupNumber == group && it.isActive }.toMutableList()
        for (post in dutyPosts) {
            repeat(post.required) {
                if (available.isNotEmpty()) {
                    val chosen = available.minByOrNull {
                        previousPostCounts[it.id]?.get(post.name) ?: 0
                    }!!
                    result += Assignment(chosen.id, post.name, date, group)
                    available.remove(chosen)
                }
            }
        }
    }
    return result
}
