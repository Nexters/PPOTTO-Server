package com.github.nexters.ppotto.board.support

import com.github.nexters.ppotto.board.application.port.BoardAnalysisActivityPort
import com.github.nexters.ppotto.board.application.port.BoardStickerCommandPort
import com.github.nexters.ppotto.board.application.port.BoardStickerItem
import com.github.nexters.ppotto.board.application.port.BoardStickerLayoutCommand
import com.github.nexters.ppotto.board.application.port.BoardStickerQueryPort
import com.github.nexters.ppotto.global.identifier.BoardId
import com.github.nexters.ppotto.global.identifier.StickerId
import com.github.nexters.ppotto.global.identifier.UserId
import com.github.nexters.ppotto.support.ResettableFake
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary

@TestConfiguration
class BoardTestConfig {
    @Bean
    @Primary
    fun boardAnalysisActivityPort(): FakeBoardAnalysisActivityPort = FakeBoardAnalysisActivityPort()

    @Bean
    @Primary
    fun boardStickerPort(): FakeBoardStickerPort = FakeBoardStickerPort()
}

class FakeBoardAnalysisActivityPort :
    BoardAnalysisActivityPort,
    ResettableFake {
    val activeBoardIds = mutableSetOf<BoardId>()

    override fun hasActiveAnalysis(boardId: BoardId): Boolean = boardId in activeBoardIds

    override fun reset() {
        activeBoardIds.clear()
    }
}

class FakeBoardStickerPort :
    BoardStickerQueryPort,
    BoardStickerCommandPort,
    ResettableFake {
    val stickersByBoardId = mutableMapOf<BoardId, List<BoardStickerItem>>()
    val deletedStickerIdsByBoardId = mutableMapOf<BoardId, Set<StickerId>>()
    val validatedStickerIds = mutableListOf<Set<StickerId>>()
    val updatedLayouts = mutableListOf<List<BoardStickerLayoutCommand>>()
    val deletedBoardIds = mutableListOf<BoardId>()
    val deletedCreators = mutableListOf<Pair<BoardId, UserId>>()

    override fun findDeletedIds(
        boardId: BoardId,
        stickerIds: Set<StickerId>,
    ): Set<StickerId> = deletedStickerIdsByBoardId[boardId].orEmpty() intersect stickerIds

    override fun getByBoardId(
        boardId: BoardId,
        userId: UserId?,
    ): List<BoardStickerItem> =
        stickersByBoardId[boardId]
            .orEmpty()
            .map { sticker -> if (userId == null) sticker.copy(isNew = false) else sticker }

    override fun ownsAll(
        boardId: BoardId,
        stickerIds: Set<StickerId>,
    ): Boolean {
        val ownedIds =
            stickersByBoardId[boardId]
                .orEmpty()
                .map { it.id }
                .toSet()
        if (!ownedIds.containsAll(stickerIds)) {
            return false
        }
        validatedStickerIds += stickerIds
        return true
    }

    override fun updateLayouts(
        boardId: BoardId,
        userId: UserId,
        layouts: List<BoardStickerLayoutCommand>,
    ) {
        updatedLayouts += layouts
    }

    override fun deleteAllByBoardId(boardId: BoardId) {
        stickersByBoardId.remove(boardId)
        deletedBoardIds += boardId
    }

    override fun deleteAllCreatedBy(
        boardId: BoardId,
        userId: UserId,
    ) {
        deletedCreators += boardId to userId
    }

    override fun reset() {
        stickersByBoardId.clear()
        deletedStickerIdsByBoardId.clear()
        validatedStickerIds.clear()
        updatedLayouts.clear()
        deletedBoardIds.clear()
        deletedCreators.clear()
    }
}
