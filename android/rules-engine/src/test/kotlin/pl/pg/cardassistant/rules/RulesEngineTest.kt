package pl.pg.cardassistant.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesEngineTest {
    private val state = GameState(
        players = listOf("Marek", "Zofia", "Anna"),
        table = TableState(topCard = Card(Suit.HEARTS, Rank.SEVEN)),
    )

    @Test
    fun `accepts card matching suit`() {
        val result = RulesEngine.validateMove(state, Card(Suit.HEARTS, Rank.FOUR))
        assertTrue(result.allowed)
    }

    @Test
    fun `accepts card matching rank`() {
        val result = RulesEngine.validateMove(state, Card(Suit.SPADES, Rank.SEVEN))
        assertTrue(result.allowed)
    }

    @Test
    fun `rejects card not matching suit or rank`() {
        val result = RulesEngine.validateMove(state, Card(Suit.CLUBS, Rank.KING))
        assertFalse(result.allowed)
        assertTrue(result.reason.contains("7"))
    }

    @Test
    fun `passes turn and records history after a valid move`() {
        val next = RulesEngine.playCard(state, Card(Suit.SPADES, Rank.SEVEN))
        assertEquals("Zofia", next.activePlayer)
        assertEquals(1, next.history.size)
        assertTrue(next.history.single().accepted)
    }

    @Test
    fun `keeps turn and table when move is rejected`() {
        val next = RulesEngine.playCard(state, Card(Suit.CLUBS, Rank.KING))
        assertEquals("Marek", next.activePlayer)
        assertFalse(next.history.single().accepted)
        assertEquals(state.table, next.table)
    }

    @Test
    fun `first card on empty table is always allowed`() {
        val empty = GameState(players = listOf("Marek"))
        assertTrue(RulesEngine.validateMove(empty, Card(Suit.CLUBS, Rank.ACE)).allowed)
    }

    @Test
    fun `rejects card of different rank when a required rank is set`() {
        val requiredState = state.copy(
            table = state.table.copy(requiredRank = Rank.TWO),
        )
        val result = RulesEngine.validateMove(requiredState, Card(Suit.HEARTS, Rank.FOUR))
        assertFalse(result.allowed)
        assertTrue(result.reason.contains("2"))
    }

    @Test
    fun `accepts required rank regardless of suit`() {
        val requiredState = state.copy(
            table = state.table.copy(requiredRank = Rank.TWO),
        )
        val result = RulesEngine.validateMove(requiredState, Card(Suit.CLUBS, Rank.TWO))
        assertTrue(result.allowed)
    }
}
