package com.devlog.auto_retro.devrecord.adapter.in.web.controller;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devlog.auto_retro.common.error.BusinessException;
import com.devlog.auto_retro.devrecord.adapter.in.web.request.DevRecordCreateRequest;
import com.devlog.auto_retro.devrecord.adapter.in.web.request.DevRecordUpdateRequest;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordDetail;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordSearchCondition;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordSummary;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordSummaryPage;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordUpdateCommand;
import com.devlog.auto_retro.devrecord.application.service.DevRecordCreateService;
import com.devlog.auto_retro.devrecord.application.service.DevRecordDetailService;
import com.devlog.auto_retro.devrecord.application.service.DevRecordListService;
import com.devlog.auto_retro.devrecord.application.service.DevRecordUpdateService;
import com.devlog.auto_retro.devrecord.domain.DevRecordStatus;
import com.devlog.auto_retro.devrecord.error.DevRecordErrorCode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(DevRecordController.class)
class DevRecordControllerTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    DevRecordCreateService devRecordCreateService;

    @MockitoBean
    DevRecordDetailService devRecordDetailService;

    @MockitoBean
    DevRecordListService devRecordListService;

    @MockitoBean
    DevRecordUpdateService devRecordUpdateService;

    @Nested
    @DisplayName("개발 기록 생성")
    class CreateDevRecord{

        @Test
        void 개발_기록_생성한다() throws Exception {

            // given
            DevRecordCreateRequest request = new DevRecordCreateRequest(
                1l,
                "테스트용 제목",
                "작업 내용",
                "작업 중 문제 기록",
                "문제 해결 내용",
                "배운 점",
                DevRecordStatus.EASY,
                LocalDate.of(2026, 9, 24)
            );
            given(devRecordCreateService.create(request.toCommand())).willReturn(1l);

            // when & then
            mockMvc.perform(post("/api/dev-records")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/dev-records/1"))
                .andExpect(jsonPath("$.data.recordId").value("1"));
        }

        @Test
        void 제목이_비어있으면_개발_기록_생성에_실패한다() throws Exception{

            // given
            DevRecordCreateRequest request = new DevRecordCreateRequest(
                1l,
                "",
                "작업 내용",
                "작업 중 문제 기록",
                "문제 해결 내용",
                "배운 점",
                DevRecordStatus.EASY,
                LocalDate.of(2026, 9, 24)
            );
            //when & then
            mockMvc.perform(post("/api/dev-records")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

            verifyNoInteractions(devRecordCreateService);
        }
    }

    @Nested
    @DisplayName("개발 기록 상세 조회")
    class GetDetailDevRecord{

        long recordId = 1L;
        long userId = 1L;

        @Test
        void 개발_기록_상세조회에_성공한다() throws Exception{

            //given
            DevRecordDetail devRecordDetail = new DevRecordDetail(
                recordId,
                userId,
                "테스트용 제목",
                "작업 내용",
                "작업 중 문제 기록",
                "문제 해결 내용",
                "배운 점",
                DevRecordStatus.EASY,
                LocalDate.of(2026, 10, 13)
            );
            given(devRecordDetailService.getDetail(recordId, userId)).willReturn(devRecordDetail);

            //when & then
            mockMvc.perform(get("/api/dev-records/{recordId}", recordId)
                .param("userId", String.valueOf(userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("테스트용 제목"));
        }

        @Test
        void 존재하지_않는_기록의_상세_조회시_404를_반환한다() throws Exception{

            // given
            given(devRecordDetailService.getDetail(recordId, userId))
                .willThrow(new BusinessException(DevRecordErrorCode.RECORD_NOT_FOUND));

            //when & then
            mockMvc.perform(get("/api/dev-records/{recordId}", recordId)
                    .param("userId", String.valueOf(userId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECORD-001"))
                .andExpect(jsonPath("$.message").value("개발 기록을 찾을 수 없습니다."));
        }

        @Test
        void userId가_없으면_상세_조회시_400을_반환한다() throws Exception{

            //when & then
            mockMvc.perform(get("/api/dev-records/{recordId}", recordId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON-001"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("userId"));

            verifyNoInteractions(devRecordDetailService);
        }
    }

    @Nested
    @DisplayName("개발 기록 목록 조회")
    class GetDevRecords{

        long userId = 1L;

        @Test
        void 개발_기록_목록_조회에_성공한다() throws Exception{

            // given
            DevRecordSearchCondition condition =
                new DevRecordSearchCondition(userId, "JPA", DevRecordStatus.NORMAL, 1);
            DevRecordSummary summary = new DevRecordSummary(
                15L,
                "JPA 공부",
                DevRecordStatus.NORMAL,
                "작업 내용",
                LocalDate.of(2025, 3, 5)
            );
            given(devRecordListService.getList(condition))
                .willReturn(new DevRecordSummaryPage(List.of(summary), 1, 11L, 2));

            // when & then
            mockMvc.perform(get("/api/dev-records")
                    .param("userId", String.valueOf(userId))
                    .param("page", "1")
                    .param("keyword", "JPA")
                    .param("difficulty", "NORMAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].recordId").value("15"))
                .andExpect(jsonPath("$.data.content[0].title").value("JPA 공부"))
                .andExpect(jsonPath("$.data.content[0].difficulty").value("NORMAL"))
                .andExpect(jsonPath("$.data.content[0].workPreview").value("작업 내용"))
                .andExpect(jsonPath("$.data.content[0].tags").isArray())
                .andExpect(jsonPath("$.data.content[0].tags").isEmpty())
                .andExpect(jsonPath("$.data.content[0].recordDate").value("2025-03-05"))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(11))
                .andExpect(jsonPath("$.data.totalPages").value(2));
        }

        @Test
        void page를_생략하면_0페이지를_조회한다() throws Exception{

            // given
            DevRecordSearchCondition condition = new DevRecordSearchCondition(userId, null, null, 0);
            given(devRecordListService.getList(condition))
                .willReturn(new DevRecordSummaryPage(List.of(), 0, 0L, 0));

            // when & then
            mockMvc.perform(get("/api/dev-records")
                    .param("userId", String.valueOf(userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(0));

            verify(devRecordListService).getList(condition);
        }

        @Test
        void 조회_결과가_없으면_200과_빈_목록을_반환한다() throws Exception{

            // given
            given(devRecordListService.getList(new DevRecordSearchCondition(userId, null, null, 0)))
                .willReturn(new DevRecordSummaryPage(List.of(), 0, 0L, 0));

            // when & then
            mockMvc.perform(get("/api/dev-records")
                    .param("userId", String.valueOf(userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content").isEmpty())
                .andExpect(jsonPath("$.data.totalElements").value(0))
                .andExpect(jsonPath("$.data.totalPages").value(0));
        }

        @Test
        void userId가_없으면_400을_반환한다() throws Exception{

            // when & then
            mockMvc.perform(get("/api/dev-records"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON-001"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("userId"));

            verifyNoInteractions(devRecordListService);
        }

        @ParameterizedTest(name = "{0}={1}")
        @CsvSource({
            "userId, abc",
            "page, -1",
            "page, abc",
            "difficulty, HARD"
        })
        void 잘못된_요청값이면_400을_반환한다(String name, String value) throws Exception{

            // given
            var request = get("/api/dev-records").param(name, value);
            if (!name.equals("userId")) {
                request.param("userId", String.valueOf(userId));
            }

            // when & then
            mockMvc.perform(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON-001"))
                .andExpect(jsonPath("$.message").value("입력값이 올바르지 않습니다."))
                .andExpect(jsonPath("$.fieldErrors[0].field").value(name));

            verifyNoInteractions(devRecordListService);
        }

        @Test
        void page가_상한값이면_데이터가_없어도_200과_빈_목록을_반환한다() throws Exception{

            // given
            int maxPage = DevRecordSearchCondition.MAX_PAGE;
            DevRecordSearchCondition condition = new DevRecordSearchCondition(userId, null, null, maxPage);
            given(devRecordListService.getList(condition))
                .willReturn(new DevRecordSummaryPage(List.of(), maxPage, 1L, 1));

            // when & then
            mockMvc.perform(get("/api/dev-records")
                    .param("userId", String.valueOf(userId))
                    .param("page", String.valueOf(maxPage)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isEmpty())
                .andExpect(jsonPath("$.data.page").value(maxPage))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.totalPages").value(1));

            verify(devRecordListService).getList(condition);
        }

        @Test
        void page가_상한값을_넘으면_400을_반환한다() throws Exception{

            // when & then
            mockMvc.perform(get("/api/dev-records")
                    .param("userId", String.valueOf(userId))
                    .param("page", String.valueOf(DevRecordSearchCondition.MAX_PAGE + 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON-001"))
                .andExpect(jsonPath("$.message").value("입력값이 올바르지 않습니다."))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("page"));

            verifyNoInteractions(devRecordListService);
        }
    }

    @Nested
    @DisplayName("개발 기록 수정")
    class UpdateDevRecord {

        long recordId = 1L;
        long userId = 1L;

        @Test
        @DisplayName("수정에 성공하면 경로의 recordId와 userId, 본문을 조합한 명령을 전달하고 200과 수정된 상세 정보를 반환한다")
        void 개발_기록_수정에_성공한다() throws Exception {

            // given
            DevRecordUpdateRequest request = new DevRecordUpdateRequest(
                "수정 제목",
                "수정 작업 내용",
                "수정 문제",
                "수정 해결",
                "수정 배운 점",
                DevRecordStatus.DIFFICULT,
                LocalDate.of(2026, 11, 1)
            );
            DevRecordUpdateCommand expectedCommand = new DevRecordUpdateCommand(
                recordId,
                userId,
                "수정 제목",
                "수정 작업 내용",
                "수정 문제",
                "수정 해결",
                "수정 배운 점",
                DevRecordStatus.DIFFICULT,
                LocalDate.of(2026, 11, 1)
            );
            given(devRecordUpdateService.update(expectedCommand)).willReturn(new DevRecordDetail(
                recordId,
                userId,
                "수정 제목",
                "수정 작업 내용",
                "수정 문제",
                "수정 해결",
                "수정 배운 점",
                DevRecordStatus.DIFFICULT,
                LocalDate.of(2026, 11, 1)
            ));

            // when & then
            mockMvc.perform(put("/api/dev-records/{recordId}", recordId)
                    .param("userId", String.valueOf(userId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.recordId").value("1"))
                .andExpect(jsonPath("$.data.title").value("수정 제목"))
                .andExpect(jsonPath("$.data.workContent").value("수정 작업 내용"))
                .andExpect(jsonPath("$.data.problemContent").value("수정 문제"))
                .andExpect(jsonPath("$.data.solutionContent").value("수정 해결"))
                .andExpect(jsonPath("$.data.learnedContent").value("수정 배운 점"))
                .andExpect(jsonPath("$.data.status").value("DIFFICULT"))
                .andExpect(jsonPath("$.data.recordDate").value("2026-11-01"));
        }

        @Test
        @DisplayName("선택 입력 필드를 생략해도 null로 전달되어 수정에 성공한다")
        void 선택_입력_필드를_생략해도_수정에_성공한다() throws Exception {

            // given
            Map<String, Object> body = validBody();
            body.remove("problemContent");
            body.remove("solutionContent");
            body.remove("learnedContent");
            DevRecordUpdateCommand expectedCommand = new DevRecordUpdateCommand(
                recordId,
                userId,
                "수정 제목",
                "수정 작업 내용",
                null,
                null,
                null,
                DevRecordStatus.NORMAL,
                LocalDate.of(2026, 11, 1)
            );
            given(devRecordUpdateService.update(expectedCommand)).willReturn(new DevRecordDetail(
                recordId,
                userId,
                "수정 제목",
                "수정 작업 내용",
                null,
                null,
                null,
                DevRecordStatus.NORMAL,
                LocalDate.of(2026, 11, 1)
            ));

            // when & then
            mockMvc.perform(put("/api/dev-records/{recordId}", recordId)
                    .param("userId", String.valueOf(userId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.problemContent").value(nullValue()))
                .andExpect(jsonPath("$.data.solutionContent").value(nullValue()))
                .andExpect(jsonPath("$.data.learnedContent").value(nullValue()));
        }

        @Test
        @DisplayName("존재하지 않거나 본인 소유가 아닌 기록을 수정하면 404와 RECORD-001 오류 응답을 반환한다")
        void 존재하지_않는_기록을_수정하면_404를_반환한다() throws Exception {

            // given
            given(devRecordUpdateService.update(any()))
                .willThrow(new BusinessException(DevRecordErrorCode.RECORD_NOT_FOUND));

            // when & then
            mockMvc.perform(put("/api/dev-records/{recordId}", recordId)
                    .param("userId", String.valueOf(userId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validBody())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("RECORD-001"))
                .andExpect(jsonPath("$.message").value("개발 기록을 찾을 수 없습니다."));
        }

        @ParameterizedTest(name = "{0}={1}")
        @CsvSource(value = {
            "title, ''",
            "title, '   '",
            "title, NULL",
            "workContent, ''",
            "workContent, NULL",
            "status, NULL",
            "recordDate, NULL"
        }, nullValues = "NULL")
        @DisplayName("필수 입력값이 비어 있으면 서비스를 호출하지 않고 400과 해당 필드 오류를 반환한다")
        void 필수_입력값이_비어있으면_400을_반환한다(String field, String value) throws Exception {

            // given
            Map<String, Object> body = validBody();
            body.put(field, value);

            // when & then
            mockMvc.perform(put("/api/dev-records/{recordId}", recordId)
                    .param("userId", String.valueOf(userId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON-001"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value(field));

            verifyNoInteractions(devRecordUpdateService);
        }

        @Test
        @DisplayName("정의되지 않은 난도 값이면 서비스를 호출하지 않고 400을 반환한다")
        void 정의되지_않은_난도이면_400을_반환한다() throws Exception {

            // given
            Map<String, Object> body = validBody();
            body.put("status", "HARD");

            // when & then
            mockMvc.perform(put("/api/dev-records/{recordId}", recordId)
                    .param("userId", String.valueOf(userId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON-001"));

            verifyNoInteractions(devRecordUpdateService);
        }

        @Test
        @DisplayName("userId가 없으면 서비스를 호출하지 않고 400과 userId 필드 오류를 반환한다")
        void userId가_없으면_400을_반환한다() throws Exception {

            // when & then
            mockMvc.perform(put("/api/dev-records/{recordId}", recordId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validBody())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON-001"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("userId"));

            verifyNoInteractions(devRecordUpdateService);
        }

        @Test
        @DisplayName("recordId가 숫자가 아니면 서비스를 호출하지 않고 400과 recordId 필드 오류를 반환한다")
        void recordId가_숫자가_아니면_400을_반환한다() throws Exception {

            // when & then
            mockMvc.perform(put("/api/dev-records/{recordId}", "abc")
                    .param("userId", String.valueOf(userId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validBody())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON-001"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("recordId"));

            verifyNoInteractions(devRecordUpdateService);
        }

        private Map<String, Object> validBody() {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("title", "수정 제목");
            body.put("workContent", "수정 작업 내용");
            body.put("problemContent", "수정 문제");
            body.put("solutionContent", "수정 해결");
            body.put("learnedContent", "수정 배운 점");
            body.put("status", "NORMAL");
            body.put("recordDate", "2026-11-01");
            return body;
        }
    }
}
