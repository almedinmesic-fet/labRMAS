package ba.untz.attendance1

import org.junit.Assert.assertEquals
import org.junit.Test

class LectureUiStateTest {
    private val base = LectureUiState(
        lecture = sampleLectures.last(),
        checkIns = sampleCheckIns
    )

    @Test
    fun noOpenWindow_hasFifteenCheckIns() {
        assertEquals(15, base.shown.size)
    }

    @Test
    fun middle_hasSixCheckIns() {
        val state = base.copy(openWindow = Window.MIDDLE)
        assertEquals(6, state.inWindow.size)
    }

    @Test
    fun middleAndOnlyLate_returnsFarisAndSelma() {
        val state = base.copy(openWindow = Window.MIDDLE, onlyLate = true)
        val firstNames = state.shown.map { it.student.name.substringBefore(" ") }
        assertEquals(listOf("Faris", "Selma"), firstNames)
    }

    @Test
    fun middleAndAmiQuery_returnsAminaAndAmir() {
        val state = base.copy(openWindow = Window.MIDDLE, query = "ami")
        val firstNames = state.shown.map { it.student.name.substringBefore(" ") }
        assertEquals(listOf("Amina", "Amir"), firstNames)
    }
}

