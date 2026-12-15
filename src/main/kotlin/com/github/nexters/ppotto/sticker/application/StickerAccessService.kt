package com.github.nexters.ppotto.sticker.application

import com.github.nexters.ppotto.analysis.application.AnalysisQueryService
import com.github.nexters.ppotto.board.application.BoardAccessService
import com.github.nexters.ppotto.global.error.ForbiddenException
import com.github.nexters.ppotto.global.error.NotFoundException
import com.github.nexters.ppotto.global.identifier.StickerId
import com.github.nexters.ppotto.global.identifier.UserId
import com.github.nexters.ppotto.sticker.domain.Sticker
import com.github.nexters.ppotto.sticker.domain.StickerErrorCode
import com.github.nexters.ppotto.sticker.infrastructure.StickerRepository
import org.springframework.stereotype.Service

@Service
class StickerAccessService(
    private val stickerRepository: StickerRepository,
    private val boardAccessService: BoardAccessService,
    private val analysisQueryService: AnalysisQueryService,
) {
    fun getAccessible(
        userId: UserId,
        stickerId: StickerId,
    ): Sticker = getAccessible(userId, stickerId, lockBoard = false)

    fun getAccessibleForUpdate(
        userId: UserId,
        stickerId: StickerId,
    ): Sticker = getAccessible(userId, stickerId, lockBoard = true)

    fun getCreatedBy(
        userId: UserId,
        stickerId: StickerId,
    ): Sticker = getAccessible(userId, stickerId).also { requireCreatedBy(userId, listOf(it)) }

    fun getCreatedByForUpdate(
        userId: UserId,
        stickerId: StickerId,
    ): Sticker = getAccessibleForUpdate(userId, stickerId).also { requireCreatedBy(userId, listOf(it)) }

    fun requireCreatedBy(
        userId: UserId,
        stickers: Collection<Sticker>,
    ) {
        if (stickers.isEmpty()) return
        val analysisIds = stickers.mapTo(mutableSetOf()) { it.analysisId }
        val creatorIds = analysisQueryService.findCreatorIds(analysisIds)
        check(creatorIds.keys.containsAll(analysisIds)) { "스티커 분석의 생성자 정보가 누락되었습니다." }
        if (stickers.any { creatorIds[it.analysisId] != userId }) throw ForbiddenException()
    }

    private fun getAccessible(
        userId: UserId,
        stickerId: StickerId,
        lockBoard: Boolean,
    ): Sticker {
        val sticker =
            stickerRepository.findById(stickerId)
                ?: throw NotFoundException(StickerErrorCode.STICKER_NOT_FOUND)
        try {
            if (lockBoard) {
                boardAccessService.getAccessibleByIdForUpdate(sticker.boardId, userId)
            } else {
                boardAccessService.getAccessibleById(sticker.boardId, userId)
            }
        } catch (_: NotFoundException) {
            throw NotFoundException(StickerErrorCode.STICKER_NOT_FOUND)
        }
        return sticker
    }
}
