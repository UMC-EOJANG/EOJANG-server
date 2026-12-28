package com.eojang.common.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum GeneralErrorCode implements BaseErrorCode {

    COMMON_BAD_REQUEST(
        HttpStatus.BAD_REQUEST,
        "COMMON400_1",
        "잘못된 요청입니다."
    ),
    COMMON_VALIDATION_FAILED(
        HttpStatus.BAD_REQUEST,
        "COMMON400_2",
        "입력값을 확인해 주세요."
    ),
    COMMON_INTERNAL_SERVER_ERROR(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "COMMON500_1",
        "서버 오류가 발생했습니다."
    ),
    ;

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
