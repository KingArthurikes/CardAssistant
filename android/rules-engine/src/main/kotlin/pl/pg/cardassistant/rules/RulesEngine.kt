package pl.pg.cardassistant.rules

/** Kolory kart w talii standardowej (52 karty). */
enum class Suit { CLUBS, DIAMONDS, HEARTS, SPADES }

/** Wartości kart; [power] umożliwia porównanie siły w Makao (2, 3 – karty funkcyjne). */
enum class Rank(val label: String, val power: Int) {
    TWO("2", 2),
    THREE("3", 3),
    FOUR("4", 4),
    FIVE("5", 5),
    SIX("6", 6),
    SEVEN("7", 7),
    EIGHT("8", 8),
    NINE("9", 9),
    TEN("10", 10),
    JACK("J", 11),
    QUEEN("Q", 12),
    KING("K", 13),
    ACE("A", 14),
}

/** Pojedyncza karta na stole lub w ręce gracza. */
data class Card(val suit: Suit, val rank: Rank) {
    override fun toString(): String = "${rank.label}${suit.name.first()}"
}

/** Stan stołu: karta na stosie, aktualny kolor i wymagana wartość (jeśli narzucona). */
data class TableState(
    val topCard: Card? = null,
    val activeSuit: Suit? = topCard?.suit,
    val requiredRank: Rank? = null,
)

/** Prosty, niezależny od Androida model stanu partii Makao. */
data class GameState(
    val players: List<String>,
    val currentPlayer: Int = 0,
    val table: TableState = TableState(),
    val history: List<PlayedMove> = emptyList(),
) {
    val activePlayer: String
        get() = players[currentPlayer % players.size]
}

/** Zapisana historia ruchu — podstawa podsumowania partii i cofania błędnych ruchów. */
data class PlayedMove(
    val playerIndex: Int,
    val card: Card,
    val accepted: Boolean,
)

/** Wynik walidacji ruchu wraz z czytelnym uzasadnieniem dla gracza. */
data class MoveValidation(val allowed: Boolean, val reason: String)

/** Deterministyczny silnik reguł (etap szkieletowy: walidacja koloru/wartości w Makao). */
object RulesEngine {
    val supportedGames: List<String> = listOf("Makao", "Tysiąc")

    fun validateMove(state: GameState, card: Card): MoveValidation {
        val top = state.table.topCard
            ?: return MoveValidation(true, "Pusty stos – pierwsza karta może zostać zagrana.")
        val requiredRank = state.table.requiredRank
        if (requiredRank != null) {
            return if (card.rank == requiredRank) {
                MoveValidation(true, "Ruch zgodny z narzuconą wartością: ${requiredRank.label}.")
            } else {
                MoveValidation(false, "Wymagana wartość: ${requiredRank.label}.")
            }
        }
        if (state.table.activeSuit != null && card.suit != state.table.activeSuit && card.rank != top.rank) {
            return MoveValidation(false, "Karta nie pasuje kolorem ani wartością do ${top}.")
        }
        return MoveValidation(true, "Ruch zgodny z zasadami.")
    }

    fun playCard(state: GameState, card: Card): GameState {
        val validation = validateMove(state, card)
        val move = PlayedMove(state.currentPlayer % state.players.size, card, validation.allowed)
        val nextPlayer = if (validation.allowed) state.currentPlayer + 1 else state.currentPlayer
        val table = if (validation.allowed) TableState(topCard = card) else state.table
        return state.copy(
            currentPlayer = nextPlayer,
            table = table,
            history = state.history + move,
        )
    }
}
