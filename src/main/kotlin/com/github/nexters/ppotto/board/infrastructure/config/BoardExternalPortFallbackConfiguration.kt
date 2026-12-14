package com.github.nexters.ppotto.board.infrastructure.config

import com.github.nexters.ppotto.board.application.port.BoardActiveAnalysisPort
import com.github.nexters.ppotto.board.application.port.BoardAnalysisActivityPort
import com.github.nexters.ppotto.board.application.port.BoardStickerCommandPort
import com.github.nexters.ppotto.board.application.port.BoardStickerLayoutCommand
import com.github.nexters.ppotto.board.application.port.BoardStickerQueryPort
import com.github.nexters.ppotto.board.application.port.BoardStickerSummaryPort
import com.github.nexters.ppotto.global.identifier.BoardId
import com.github.nexters.ppotto.global.identifier.StickerId
import com.github.nexters.ppotto.global.identifier.UserId
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class BoardExternalPortFallbackConfiguration {
    @Bean
    @ConditionalOnMissingBean
    fun boardAnalysisActivityPort(): BoardAnalysisActivityPort = BoardAnalysisActivityPort { error("AnalysisQueryService 연동이 필요합니다.") }

    @Bean
    @ConditionalOnMissingBean
    fun boardActiveAnalysisPort(): BoardActiveAnalysisPort = BoardActiveAnalysisPort { error("AnalysisQueryService 연동이 필요합니다.") }

    @Bean
    @ConditionalOnMissingBean
    fun boardStickerSummaryPort(): BoardStickerSummaryPort = BoardStickerSummaryPort { _, _ -> error("StickerQueryService 연동이 필요합니다.") }

    @Bean
    @ConditionalOnMissingBean
    fun boardStickerQueryPort(): BoardStickerQueryPort = BoardStickerQueryPort { _, _ -> error("StickerQueryService 연동이 필요합니다.") }

    @Bean
    @ConditionalOnMissingBean
    fun boardStickerCommandPort(): BoardStickerCommandPort =
        object : BoardStickerCommandPort {
            override fun findDeletedIds(
                boardId: BoardId,
                stickerIds: Set<StickerId>,
            ): Set<StickerId> = error("StickerCommandService 연동이 필요합니다.")

            override fun ownsAll(
                boardId: BoardId,
                stickerIds: Set<StickerId>,
            ): Boolean = error("StickerCommandService 연동이 필요합니다.")

            override fun updateLayouts(
                boardId: BoardId,
                userId: UserId,
                layouts: List<BoardStickerLayoutCommand>,
            ) = error("StickerCommandService 연동이 필요합니다.")

            override fun deleteAllByBoardId(boardId: BoardId) = error("StickerCommandService 연동이 필요합니다.")

            override fun deleteAllCreatedBy(
                boardId: BoardId,
                userId: UserId,
            ) = error("StickerCommandService 연동이 필요합니다.")
        }
}
