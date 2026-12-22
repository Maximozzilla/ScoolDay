package com.example.scoolday.data

/** A set of events for the "Timeline Order" History mini-game, listed in correct chronological order (display shuffles them). */
data class TimelineSet(val id: String, val grade: Grade, val topic: String, val eventsInOrder: List<String>)

private fun timelineOrderPoolImpl(): List<TimelineSet> = listOf(
    TimelineSet("timeline_g7_1", Grade.G7, "Rise of the Mughal Empire", listOf(
        "Babur defeats Ibrahim Lodi at Panipat (1526)",
        "Humayun becomes emperor",
        "Akbar expands and consolidates the empire",
        "Shah Jahan builds the Taj Mahal",
        "Aurangzeb expands the empire to its largest extent"
    )),
    TimelineSet("timeline_g8_1", Grade.G8, "India's Freedom Struggle (early)", listOf(
        "Formation of the Indian National Congress (1885)",
        "Partition of Bengal (1905)",
        "Jallianwala Bagh massacre (1919)",
        "Gandhi leads the Salt March (1930)",
        "Quit India Movement begins (1942)"
    )),
    TimelineSet("timeline_g8_2", Grade.G8, "Path to Indian Independence", listOf(
        "Quit India Movement (1942)",
        "End of World War II (1945)",
        "India gains independence (1947)",
        "India becomes a republic (1950)",
        "First general elections held (1951-52)"
    )),
    TimelineSet("timeline_g9_1", Grade.G9, "The French Revolution", listOf(
        "Storming of the Bastille (1789)",
        "Declaration of the Rights of Man",
        "Execution of Louis XVI (1793)",
        "Reign of Terror under Robespierre",
        "Napoleon Bonaparte seizes power (1799)"
    )),
    TimelineSet("timeline_g9_2", Grade.G9, "Industrial Revolution milestones", listOf(
        "James Watt improves the steam engine",
        "First factories built in Britain",
        "Railways begin connecting cities",
        "Steamships replace sailing ships",
        "Factories spread across Europe and America"
    )),
    TimelineSet("timeline_g10_1", Grade.G10, "World War I to World War II", listOf(
        "World War I begins (1914)",
        "World War I ends, Treaty of Versailles (1919)",
        "Great Depression begins (1929)",
        "Hitler becomes German Chancellor (1933)",
        "World War II begins (1939)"
    )),
    TimelineSet("timeline_g10_2", Grade.G10, "Cold War key events", listOf(
        "End of World War II (1945)",
        "Formation of NATO (1949)",
        "Cuban Missile Crisis (1962)",
        "Fall of the Berlin Wall (1989)",
        "Dissolution of the Soviet Union (1991)"
    ))
)
val timelineOrderPool: List<TimelineSet> = timelineOrderPoolImpl()
