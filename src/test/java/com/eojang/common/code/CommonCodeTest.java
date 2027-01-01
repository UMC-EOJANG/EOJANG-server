package com.eojang.common.code;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class CommonCodeTest {

    @Test
    void 공통_코드는_중복이_없고_HTTP_상태와_일치한다() {
        Set<String> codes = new HashSet<>();

        for (var success : GeneralSuccessCode.values()) {
            assertThat(success.getHttpStatus().is2xxSuccessful()).isTrue();
            verify(codes, success.getCode(), success.getHttpStatus(), success.getMessage());
        }

        for (var error : GeneralErrorCode.values()) {
            assertThat(error.getHttpStatus().isError()).isTrue();
            verify(codes, error.getCode(), error.getHttpStatus(), error.getMessage());
        }
    }

    private void verify(Set<String> codes, String code, HttpStatus status, String message) {
        assertThat(code).matches("COMMON" + status.value() + "_[1-9][0-9]*");
        assertThat(codes.add(code)).as("중복 응답 코드 %s", code).isTrue();
        assertThat(message).isNotBlank();
    }
}
