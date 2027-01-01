package com.eojang.common;

import static com.eojang.common.code.GeneralSuccessCode.COMMON_CREATED;
import static com.eojang.common.code.GeneralSuccessCode.COMMON_OK;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eojang.common.code.BaseErrorCode;
import com.eojang.common.exception.ProjectException;
import com.eojang.common.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@ActiveProfiles("test")
@WebMvcTest(controllers = CommonResponseTest.TestController.class)
@Import(CommonResponseTest.TestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class CommonResponseTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void 데이터가_없어도_data는_null로_남기고_meta는_생략한다() throws Exception {
        mvc.perform(get("/test/empty"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("COMMON200_1"))
            .andExpect(jsonPath("$.message").value(COMMON_OK.getMessage()))
            .andExpect(jsonPath("$.data").hasJsonPath())
            .andExpect(jsonPath("$.data").value(nullValue()))
            .andExpect(jsonPath("$.meta").doesNotHaveJsonPath())
            .andExpect(jsonPath("$.isSuccess").doesNotHaveJsonPath());
    }

    @Test
    void 생성_응답은_201과_생성한_데이터를_반환한다() throws Exception {
        mvc.perform(post("/test/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"광어"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.code").value("COMMON201_1"))
            .andExpect(jsonPath("$.data.name").value("광어"))
            .andExpect(jsonPath("$.meta").doesNotHaveJsonPath());
    }

    @Test
    void 커서_마지막_페이지는_nextCursor가_null이다() throws Exception {
        mvc.perform(get("/test/cursor"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data").isArray())
            .andExpect(jsonPath("$.meta.nextCursor").hasJsonPath())
            .andExpect(jsonPath("$.meta.nextCursor").value(nullValue()))
            .andExpect(jsonPath("$.meta.hasNext").value(false));
    }

    @Test
    void 오프셋_페이징은_페이지_정보를_반환한다() throws Exception {
        mvc.perform(get("/test/offset"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.meta.page").value(1))
            .andExpect(jsonPath("$.meta.size").value(10))
            .andExpect(jsonPath("$.meta.totalElements").value(1));
    }

    @Test
    void 상태가_204이면_본문이_없다() throws Exception {
        mvc.perform(get("/test/no-content"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));
    }

    @Test
    void 업무_예외는_해당_오류_코드와_상태를_반환한다() throws Exception {
        mvc.perform(get("/test/conflict"))
            .andExpect(status().isConflict())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.title").value("Conflict"))
            .andExpect(jsonPath("$.detail").value("이미 존재합니다."))
            .andExpect(jsonPath("$.code").value("TEST409_1"));
    }

    @Test
    void 잘못된_JSON은_요청_형식_오류로_처리한다() throws Exception {
        mvc.perform(post("/test/items").contentType(MediaType.APPLICATION_JSON).content("{"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("COMMON400_1"));
    }

    @Test
    void 요청_본문_검증에_실패하면_필드명과_메시지를_반환한다() throws Exception {
        mvc.perform(post("/test/items").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("COMMON400_2"))
            .andExpect(jsonPath("$.errors[0].field").value("name"))
            .andExpect(jsonPath("$.errors[0].message").value("이름을 입력해 주세요."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/test/query", "/test/query?size=abc", "/test/items/abc"})
    void 파라미터_누락과_타입_오류는_400을_반환한다(String url) throws Exception {
        mvc.perform(get(url))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("COMMON400_1"));
    }

    @Test
    void 쿼리_검증_오류에는_실제_요청_이름을_사용한다() throws Exception {
        mvc.perform(get("/test/query?size=0"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("COMMON400_2"))
            .andExpect(jsonPath("$.errors[0].field").value("size"));
    }

    @Test
    void 경로_검증_오류에는_실제_경로_변수명을_사용한다() throws Exception {
        mvc.perform(get("/test/items/0"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("COMMON400_2"))
            .andExpect(jsonPath("$.errors[0].field").value("id"));
    }

    @Test
    void 없는_경로는_404를_반환한다() throws Exception {
        mvc.perform(get("/test/no-such-route"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("COMMON404_1"));
    }

    @Test
    void 지원하지_않는_메서드는_405와_Allow_헤더를_반환한다() throws Exception {
        mvc.perform(get("/test/items"))
            .andExpect(status().isMethodNotAllowed())
            .andExpect(header().string("Allow", "POST"))
            .andExpect(jsonPath("$.code").value("COMMON405_1"));
    }

    @Test
    void 지원하지_않는_요청_형식은_415와_Accept_헤더를_반환한다() throws Exception {
        mvc.perform(post("/test/items").contentType(MediaType.TEXT_PLAIN).content("text"))
            .andExpect(status().isUnsupportedMediaType())
            .andExpect(header().exists("Accept"))
            .andExpect(jsonPath("$.code").value("COMMON415_1"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/test/invalid-return", "/test/unexpected"})
    void 서버_오류는_내부_예외_메시지를_노출하지_않는다(String url) throws Exception {
        mvc.perform(get(url))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.code").value("COMMON500_1"))
            .andExpect(jsonPath("$.detail").value("서버 오류가 발생했습니다."))
            .andExpect(content().string(not(containsString("internal-only"))));
    }

    @Test
    void ResponseStatus_어노테이션의_상태를_유지한다() throws Exception {
        mvc.perform(get("/test/gone")).andExpect(status().isGone());
    }

    @Test
    void ResponseStatusException의_상태를_유지한다() throws Exception {
        mvc.perform(get("/test/limit")).andExpect(status().isTooManyRequests());
    }

    record Input(@NotBlank(message = "이름을 입력해 주세요.") String name) {
    }

    @ResponseStatus(HttpStatus.GONE)
    static class GoneException extends RuntimeException {
    }

    enum TestErrorCode implements BaseErrorCode {
        TEST_CONFLICT;

        @Override
        public HttpStatus getHttpStatus() {
            return HttpStatus.CONFLICT;
        }

        @Override
        public String getCode() {
            return "TEST409_1";
        }

        @Override
        public String getMessage() {
            return "이미 존재합니다.";
        }
    }

    @TestComponent
    @RestController
    @RequestMapping("/test")
    static class TestController {

        @GetMapping("/empty")
        ApiResponse<Void> empty() {
            return ApiResponse.success(COMMON_OK);
        }

        @PostMapping("/items")
        ResponseEntity<ApiResponse<Input>> create(@Valid @RequestBody Input input) {
            return ResponseEntity.status(COMMON_CREATED.getHttpStatus())
                .body(ApiResponse.success(COMMON_CREATED, input));
        }

        @GetMapping("/cursor")
        ApiResponse<List<String>> cursor() {
            return ApiResponse.page(COMMON_OK, List.of(), new ApiResponse.CursorMeta(null, false));
        }

        @GetMapping("/offset")
        ApiResponse<List<Integer>> offset() {
            return ApiResponse.page(COMMON_OK, List.of(1), new ApiResponse.OffsetMeta(1, 10, 1));
        }

        @GetMapping("/no-content")
        ResponseEntity<Void> noContent() {
            return ResponseEntity.noContent().build();
        }

        @GetMapping("/conflict")
        String conflict() {
            throw new ProjectException(TestErrorCode.TEST_CONFLICT);
        }

        @GetMapping("/query")
        int query(@RequestParam("size") @Min(1) int requestedSize) {
            return requestedSize;
        }

        @GetMapping("/items/{id}")
        int item(@PathVariable("id") @Min(1) int itemId) {
            return itemId;
        }

        @GetMapping("/invalid-return")
        @NotBlank
        String invalidReturn() {
            return "";
        }

        @GetMapping("/unexpected")
        String unexpected() {
            throw new IllegalStateException("internal-only");
        }

        @GetMapping("/gone")
        String gone() {
            throw new GoneException();
        }

        @GetMapping("/limit")
        String limit() {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        }
    }
}
