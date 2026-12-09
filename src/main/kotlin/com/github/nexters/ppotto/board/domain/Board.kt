package com.github.nexters.ppotto.board.domain

import com.github.nexters.ppotto.global.identifier.BoardId
import com.github.nexters.ppotto.global.identifier.UserId
import java.time.Instant

data class Board(
    val id: BoardId,
    val userId: UserId,
    val name: String,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        const val MAX_COUNT = 100
        const val MAX_NAME_LENGTH = 10
        const val MAX_PARTICIPANT_COUNT = 8

        const val DEFAULT_NAME = "새 보드"
    }
}
