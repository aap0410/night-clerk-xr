package com.aaronpeterson.nightclerkxr.content

/** The Larkspur Violin. Fictional case; every name and place is invented for the game. */
data class Clue(val key: String, val title: String, val text: String, val color: String)
data class Suspect(val key: String, val name: String, val blurb: String, val color: String)
data class Question(val label: String, val prompt: String)

object CaseData {
    const val TITLE = "The Larkspur Violin"
    const val SETTING = "Hotel Larkspur, 1:14 AM, a rainy Tuesday. A 1740s violin vanished from room 312 while soloist Margaret Vance was at dinner in the hotel bar."
    const val SOLUTION = "desmond"

    val clues = listOf(
        Clue("key_log", "Key card log", "The master key card opened room 312 at 11:54 PM. Only Rosa had the master card tonight.", "D9A441FF"),
        Clue("elevator", "Lobby monitor", "A man in a grey overcoat rode the elevator up with Rosa at 11:52 PM.", "7FA8D6FF"),
        Clue("overcoat", "Grey overcoat", "Desmond Hale, room 214, checked in wearing a grey overcoat and asked twice when the linen service comes.", "8C8C8CFF"),
        Clue("linen", "Linen cart", "Linen pickup is 6 AM at the loading dock. The floor 3 cart was heavier than usual at midnight.", "E8E2D0FF"),
        Clue("bar", "Bar tab", "Lou the bartender says Theo Brandt sat at the bar from 11:00 until 12:35 and paid cash.", "A0522DFF"),
        Clue("argument", "Argument", "Theo and Ms. Vance argued about an insurance payout at 11:30.", "C0392BFF"),
    )

    val suspects = listOf(
        Suspect("rosa", "Rosa Pike", "Night bellhop, 22. Walter's niece. Carried the master key card tonight.", "E07A9EFF"),
        Suspect("desmond", "Desmond Hale", "Guest in 214. Says he buys antiques.", "5D6D7EFF"),
        Suspect("theo", "Theo Brandt", "Ms. Vance's manager, 41. Argued with her in the bar.", "2E86C1FF"),
    )

    val questions = listOf(
        Question("Who had access to 312?", "Who could get into room 312 tonight?"),
        Question("Check the cameras", "Did the lobby camera or elevator monitor show anyone going up around midnight?"),
        Question("Tell me about Desmond", "What do you know about the guest in 214, Desmond Hale?"),
        Question("Where was Theo?", "Where was Theo Brandt between 11 and 12:40?"),
        Question("What about the laundry?", "When does the linen service come, and where do the carts sit overnight?"),
        Question("Any arguments tonight?", "Did anyone argue with Ms. Vance tonight?"),
    )

    /** Offline answers used when the clerk server is unreachable. Each reveals one clue tag. */
    val offline = mapOf(
        0 to ("Only the master card opens 312 after hours, detective. Rosa had it to bring towels up. The log says 11:54." to "key_log"),
        1 to ("I... yes. There was a man in a grey overcoat in the elevator with Rosa, 11:52. She did nothing wrong, mind you." to "elevator"),
        2 to ("Mr. Hale in 214. Grey overcoat. He asked me twice when the linen people come. Odd thing to care about." to "overcoat"),
        3 to ("Lou at the bar says Mr. Brandt never left his stool from eleven until twelve thirty five. Paid cash." to "bar"),
        4 to ("Linen goes out at six from the loading dock. Carts sit on each floor overnight. Rosa said the floor 3 cart felt heavy." to "linen"),
        5 to ("Mr. Brandt and Ms. Vance had words in the bar around half past eleven. Something about insurance money." to "argument"),
    )
}
