package com.github.nexters.ppotto.sticker.application.model

import com.github.nexters.ppotto.global.identifier.PhotoId
import com.github.nexters.ppotto.global.identifier.StickerId
import com.github.nexters.ppotto.sticker.domain.StickerType
import java.time.Instant
import java.util.UUID

data class StickerItemResult(
    val id: StickerId,
    val title: String,
    val creatorName: String,
    val isCreator: Boolean,
    val isNew: Boolean,
    val type: StickerType,
    val imageUrl: String?,
    val textContent: String?,
    val mainColor: String,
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

data class StickerBoardSummaryResult(
    val stickerCount: Int,
    val previewImageUrls: List<String>,
    val mainColor: String?,
    val lastAddedAt: Instant,
)

data class StickerRecapResult(
    val sticker: StickerItemResult,
    val summary: String,
    val share: RecapShareResult?,
    val comments: List<RecapCommentResult>,
    val photos: List<RecapPhotoResult>,
)

data class RecapShareResult(
    val photos: Boolean,
)

data class RecapCommentResult(
    val id: UUID,
    val content: String,
    val posX: Double?,
    val posY: Double?,
)

data class RecapPhotoResult(
    val id: PhotoId,
    val imageUrl: String,
    val takenAt: Instant,
    val isGroup: Boolean,
    val groupId: UUID?,
    val groupPhotos: List<RecapGroupPhotoResult>,
)

data class RecapGroupPhotoResult(
    val id: PhotoId,
    val imageUrl: String,
    val takenAt: Instant,
)
