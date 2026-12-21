import com.mhlengi.busticketscompose.TicketTab
import com.mhlengi.busticketscompose.TicketsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TicketsViewModelTest {
    @Test
    fun startsOnUpcomingWithOnlyActiveTickets() {
        val s = TicketsViewModel().state.value
        assertEquals(TicketTab.Upcoming, s.tab)
        assertEquals(2, s.visible.size)
        assertTrue(s.visible.none { it.expired })
    }

    @Test
    fun archivedTabShowsOnlyExpiredTickets() {
        val vm = TicketsViewModel()
        vm.selectTab(TicketTab.Archived)
        assertEquals(2, vm.state.value.visible.size)
        assertTrue(vm.state.value.visible.all { it.expired })
    }

    @Test
    fun openAndCloseATicket() {
        val vm = TicketsViewModel()
        vm.selectTab(TicketTab.Archived)
        val id = vm.state.value.visible.first().id
        vm.open(id)
        assertEquals(id, vm.state.value.opened?.id)
        vm.close()
        assertNull(vm.state.value.opened)
    }
}