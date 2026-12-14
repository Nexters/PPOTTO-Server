package com.github.nexters.ppotto.sticker.infrastructure

import com.github.nexters.ppotto.board.application.model.BoardLayoutConflictException
import com.github.nexters.ppotto.board.application.port.BoardStickerCommandPort
import com.github.nexters.ppotto.board.application.port.BoardStickerItem
import com.github.nexters.ppotto.board.application.port.BoardStickerLayoutCommand
import com.github.nexters.ppotto.board.application.port.BoardStickerQueryPort
import com.github.nexters.ppotto.board.application.port.BoardStickerSummary
import com.github.nexters.ppotto.board.application.port.BoardStickerSummaryPort
import com.github.nexters.ppotto.board.domain.BoardStickerType
import com.github.nexters.ppotto.global.identifier.BoardId
import com.github.nexters.ppotto.global.identifier.StickerId
import com.github.nexters.ppotto.global.identifier.UserId
import com.github.nexters.ppotto.sticker.application.StickerCommandService
import com.github.nexters.ppotto.sticker.application.StickerQueryService
import com.github.nexters.ppotto.sticker.application.model.StickerItemResult
import com.github.nexters.ppotto.sticker.application.model.StickerLayoutCommand
import com.github.nexters.ppotto.sticker.application.model.StickerLayoutConflictException
import com.github.nexters.ppotto.sticker.domain.StickerLayout
import com.github.nexters.ppotto.sticker.domain.StickerType
import org.springframework.stereotype.Component

@Component
class BoardStickerAdapter(
    private val stickerQueryService: StickerQueryService,
    private val stickerCommandService: StickerCommandService,
) : BoardStickerQueryPort,
    BoardStickerSummaryPort,
    BoardStickerCommandPort {
    override fun getByBoardId(
        boardId: BoardId,
        userId: UserId?,
    ): List<BoardStickerItem> =
        stickerQueryService
            .getByBoardId(boardId, userId)
            .map { it.toBoardItem() }

    override fun getByBoardIds(
        boardIds: Set<BoardId>,
        previewImageCount: Int,
    ): Map<BoardId, BoardStickerSummary> =
        stickerQueryService
            .getBoardSummaries(boardIds, previewImageCount)
            .mapValues { (_, summary) ->
                BoardStickerSummary(
                    stickerCount = summary.stickerCount,
                    previewImageUrls = summary.previewImageUrls,
                    mainColor = summary.mainColor,
                    lastAddedAt = summary.lastAddedAt,
                )
            }

    override fun ownsAll(
        boardId: BoardId,
        stickerIds: Set<StickerId>,
    ): Boolean = stickerCommandService.validateOwnedByBoard(boardId, stickerIds)

    override fun findDeletedIds(
        boardId: BoardId,
        stickerIds: Set<StickerId>,
    ): Set<StickerId> = stickerCommandService.findDeletedIds(boardId, stickerIds)

    override fun updateLayouts(
        boardId: BoardId,
        userId: UserId,
        layouts: List<BoardStickerLayoutCommand>,
    ) {
        try {
            stickerCommandService.updateLayouts(boardId, userId, layouts.map { it.toStickerCommand() })
        } catch (exception: StickerLayoutConflictException) {
            throw BoardLayoutConflictException(stickerIds = exception.stickerIds, cause = exception)
        }
    }

    override fun deleteAllByBoardId(boardId: BoardId): Unit = stickerCommandService.deleteAllByBoardId(boardId)

    override fun deleteAllCreatedBy(
        boardId: BoardId,
        userId: UserId,
    ): Unit = stickerCommandService.deleteAllCreatedBy(boardId, userId)

    private fun StickerItemResult.toBoardItem() =
        BoardStickerItem(
            id = id,
            title = title,
            creatorName = creatorName,
            isCreator = isCreator,
            isNew = isNew,
            type = type.toBoardType(),
            imageUrl = imageUrl,
            textContent = textContent,
            posX = posX,
            posY = posY,
            scale = scale,
            rotation = rotation,
            zIndex = zIndex,
            badgeOffsetX = badgeOffsetX,
            badgeOffsetY = badgeOffsetY,
            badgeRotation = badgeRotation,
            layoutVersion = layoutVersion,
        )

    private fun StickerType.toBoardType() =
        when (this) {
            StickerType.IMAGE -> BoardStickerType.IMAGE
            StickerType.TEXT -> BoardStickerType.TEXT
        }

    private fun BoardStickerLayoutCommand.toStickerCommand() =
        StickerLayoutCommand(
            id = id,
            expectedLayoutVersion = expectedLayoutVersion,
            layout =
                StickerLayout(
                    title = title,
                    posX = posX,
                    posY = posY,
                    scale = scale,
                    rotation = rotation,
                    zIndex = zIndex,
                    badgeOffsetX = badgeOffsetX,
                    badgeOffsetY = badgeOffsetY,
                    badgeRotation = badgeRotation,
                ),
        )
}
