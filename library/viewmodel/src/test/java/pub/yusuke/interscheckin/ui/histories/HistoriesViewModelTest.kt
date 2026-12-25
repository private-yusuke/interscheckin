package pub.yusuke.interscheckin.ui.histories

import androidx.lifecycle.SavedStateHandle
import androidx.paging.testing.asSnapshot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import pub.yusuke.interscheckin.ui.MainDispatcherRule

class HistoriesViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun restoredUserIdReachesTheInitialPageRequest() = runTest {
        val requests = mutableListOf<Triple<Long?, Long?, Long>>()
        val paging = object : HistoriesContract.Paging {
            override suspend fun load(
                userId: Long?,
                beforeTimestamp: Long?,
                offset: Long?,
                perPage: Long,
            ): List<HistoriesContract.Checkin> {
                requests.add(Triple(userId, offset, perPage))
                return emptyList()
            }
        }
        val viewModel = HistoriesViewModel(SavedStateHandle(mapOf("userId" to 42L)), paging)

        assertTrue(viewModel.checkinsFlow.asSnapshot().isEmpty())
        assertEquals(listOf(Triple(42L, 0L, 100L)), requests)
    }
}
