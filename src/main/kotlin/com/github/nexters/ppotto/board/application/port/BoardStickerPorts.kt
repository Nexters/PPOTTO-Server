package com.github.nexters.ppotto.board.application.port

import com.github.nexters.ppotto.board.domain.BoardStickerType
import com.github.nexters.ppotto.global.error.CommonErrorCode
import com.github.nexters.ppotto.global.error.InvalidInputException
import com.github.nexters.ppotto.global.identifier.BoardId
import com.github.nexters.ppotto.global.identifier.StickerId
import com.github.nexters.ppotto.global.identifier.UserId
import java.time.Instant

fun interface BoardStickerQueryPort {
    fun getByBoardId(
        boardId: BoardId,
        userId: UserId?,
    ): List<BoardStickerItem>
}

fun interface BoardStickerSummaryPort {
    fun getByBoardIds(
        boardIds: Set<BoardId>,
        previewImageCount: Int,
    ): Map<BoardId, BoardStickerSummary>
}

interface BoardStickerCommandPort {
    fun findDeletedIds(
        boardId: BoardId,
        stickerIds: Set<StickerId>,
    ): Set<StickerId>

    fun ownsAll(
        boardId: BoardId,
        stickerIds: Set<StickerId>,
    ): Boolean

    fun updateLayouts(
        boardId: BoardId,
        userId: UserId,
        layouts: List<BoardStickerLayoutCommand>,
    )

    fun deleteAllByBoardId(boardId: BoardId)

    fun deleteAllCreatedBy(
        boardId: BoardId,
        userId: UserId,
    )
}

data class BoardStickerItem(
    val id: StickerId,
    val title: String,
    val creatorName: String,
    val isCreator: Boolean,
    val isNew: Boolean,
    val type: BoardStickerType,
    val imageUrl: String?,
    val textContent: String?,
    val posX: Double?,
    val posY: Double?,
    val scale: Double,
    val rotation: Double,
    val zIndex: Int?,
    val badgeOffsetX: Double,
    val badgeOffsetY: Double,
    val badgeRotation: Double,
    val layoutVersion: Long,
)

data class BoardStickerSummary(
    val stickerCount: Int,
    val previewImageUrls: List<String>,
    val mainColor: String?,
    val lastAddedAt: Instant,
)

data class BoardStickerLayoutCommand(
    val id: StickerId,
    val title: String?,
    val posX: Double,
    val posY: Double,
    val scale: Double,
    val rotation: Double,
    val zIndex: Int,
    val badgeOffsetX: Double,
    val badgeOffsetY: Double,
    val badgeRotation: Double,
    val expectedLayoutVersion: Long? = null,
) {
    init {
        val invalid =
            !posX.isFinite() ||
                !posY.isFinite() ||
                !scale.isFinite() ||
                scale <= 0 ||
                !rotation.isFinite() ||
                !badgeOffsetX.isFinite() ||
                !badgeOffsetY.isFinite() ||
                !badgeRotation.isFinite() ||
                (expectedLayoutVersion != null && expectedLayoutVersion < 0)
        if (invalid) throw InvalidInputException(CommonErrorCode.INVALID_INPUT)
    }

    companion object {
        const val MAX_TITLE_LENGTH = 15
    }
}
