package com.eojang.common.response;

import com.eojang.common.code.BaseSuccessCode;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

public record ApiResponse<T>(
    String code,
    String message,
    T data,
    @JsonInclude(JsonInclude.Include.NON_NULL) PageMeta meta
) {

    public static <T> ApiResponse<T> success(BaseSuccessCode code, T data) {
        return new ApiResponse<>(code.getCode(), code.getMessage(), data, null);
    }

    public static ApiResponse<Void> success(BaseSuccessCode code) {
        return success(code, null);
    }

    public static <T> ApiResponse<List<T>> page(BaseSuccessCode code, List<T> data, PageMeta meta) {
        return new ApiResponse<>(code.getCode(), code.getMessage(), data, meta);
    }

    public sealed interface PageMeta permits CursorMeta, OffsetMeta {
    }

    public record CursorMeta(String nextCursor, boolean hasNext) implements PageMeta {
    }

    public record OffsetMeta(int page, int size, long totalElements) implements PageMeta {
    }
}
