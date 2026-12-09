package com.github.nexters.ppotto.board.presentation.dto

import com.github.nexters.ppotto.board.domain.Board
import com.github.nexters.ppotto.board.domain.BoardShareScope
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

const val BOARD_NAME_PATTERN = "(?s).*\\S.*"

@Schema(description = "보드 생성 요청")
data class CreateBoardRequest(
    @field:Size(min = 1, max = Board.MAX_NAME_LENGTH)
    @field:Pattern(regexp = BOARD_NAME_PATTERN)
    @field:Schema(description = "보드 이름. 공백만으로는 만들 수 없고 최대 10자. 생략하면 '새 보드'로 생성함", example = "여름 휴가")
    val name: String? = null,
)

@Schema(description = "보드 이름 변경 요청")
data class RenameBoardRequest(
    @field:Size(min = 1, max = Board.MAX_NAME_LENGTH)
    @field:Pattern(regexp = BOARD_NAME_PATTERN)
    @field:Schema(description = "새 보드 이름. 공백만으로는 바꿀 수 없고 최대 10자", example = "뽀또의 보드")
    val name: String,
)

@Schema(description = "보드 공유 요청")
data class BoardShareRequest(
    @field:Schema(
        description = "공유 링크로 열람할 수 있는 범위. BOARD는 보드만, RECAP은 리캡까지, PHOTOS는 테마 속 사진까지",
        example = "RECAP",
        enumAsRef = true,
    )
    val scope: BoardShareScope,
)
