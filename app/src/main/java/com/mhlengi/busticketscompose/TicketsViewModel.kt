package com.mhlengi.busticketscompose

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class TicketTab { Upcoming, Archived }

data class Ticket(
    val id: String,
    val date: String,
    val from: String,
    val to: String,
    val fromCode: String,
    val toCode: String,
    val departure: String,
    val arrival: String,
    val boarding: String,
    val passengers: Int,
    val bus: String,
    val code: String,
    val passenger: String,
    val platform: String,
    val seat: String,
    val seatClass: String,
    val expired: Boolean,
)

data class TicketsUiState(
    val tab: TicketTab = TicketTab.Upcoming,
    val tickets: List<Ticket> = emptyList(),
    val opened: Ticket? = null,
) {
    fun ticketsFor(t: TicketTab) = tickets.filter { it.expired == (t == TicketTab.Archived) }
    val visible: List<Ticket> get() = ticketsFor(tab)
}

val sampleTickets = listOf(
    Ticket("t1", "June 16, 2021", "Vantaa", "Oulu", "VANT", "OULU", "16:20", "22:30", "16:05",
        1, "E58", "2-9097-011122-1615-VANT-OULU", "Addison Clarise", "4", "7 A", "Economy", false),
    Ticket("t2", "June 19, 2021", "Oulu", "Tampere", "OULU", "TAMP", "09:05", "13:40", "08:50",
        1, "E62", "2-9097-011190-0905-OULU-TAMP", "Addison Clarise", "2", "5 C", "Economy", false),
    Ticket("t3", "June 2, 2021", "Helsinki", "Vantaa", "HELS", "VANT", "07:40", "08:15", "07:30",
        1, "615", "2-9097-010954-0740-HELS-VANT", "Addison Clarise", "11", "3 B", "Economy", true),
    Ticket("t4", "May 28, 2021", "Tampere", "Helsinki", "TAMP", "HELS", "18:00", "20:10", "17:45",
        1, "T21", "2-9097-010871-1800-TAMP-HELS", "Addison Clarise", "6", "9 D", "Economy", true),
)

class TicketsViewModel : ViewModel() {
    private val _state = MutableStateFlow(TicketsUiState(tickets = sampleTickets))
    val state: StateFlow<TicketsUiState> = _state.asStateFlow()

    fun selectTab(tab: TicketTab) = _state.update { it.copy(tab = tab) }
    fun open(id: String) = _state.update { s -> s.copy(opened = s.tickets.firstOrNull { it.id == id }) }
    fun close() = _state.update { it.copy(opened = null) }
}