package com.eojang.common.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum GeneralSuccessCode implements BaseSuccessCode {

    COMMON_OK(
        HttpStatus.OK,
        "COMMON200_1",
        "요청이 정상적으로 처리되었습니다."
    ),
    COMMON_CREATED(
        HttpStatus.CREATED,
        "COMMON201_1",
        "생성되었습니다."
    ),
    ;

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
