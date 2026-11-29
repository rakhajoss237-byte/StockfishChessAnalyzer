package com.stockfishfloating.analyzer.engine

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FenValidatorTest {
    @Test fun acceptsInitialPosition() {
        assertTrue(FenValidator.isPlausible("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"))
    }

    @Test fun rejectsWrongRankWidth() {
        assertFalse(FenValidator.isPlausible("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPP/RNBQKBNR w KQkq - 0 1"))
    }

    @Test fun rejectsAdjacentDigitRuns() {
        assertFalse(FenValidator.isPlausible("rnbqkbnr/pppppppp/44/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"))
    }

    @Test fun rejectsPawnOnBackRank() {
        assertFalse(FenValidator.isPlausible("rnbqkbnP/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"))
    }

    @Test fun rejectsEnPassantRankInconsistentWithSideToMove() {
        assertFalse(FenValidator.isPlausible("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq e3 0 1"))
        assertTrue(FenValidator.isPlausible("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq e6 0 1"))
    }
}
