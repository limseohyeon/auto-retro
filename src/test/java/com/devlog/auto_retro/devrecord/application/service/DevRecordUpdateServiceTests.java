package com.devlog.auto_retro.devrecord.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.catchThrowableOfType;

import com.devlog.auto_retro.common.error.BusinessException;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordDetail;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordSearchCondition;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordSummaryPage;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordUpdateCommand;
import com.devlog.auto_retro.devrecord.application.port.out.DevRecordLoadPort;
import com.devlog.auto_retro.devrecord.application.port.out.DevRecordUpdatePort;
import com.devlog.auto_retro.devrecord.domain.DevRecordStatus;
import com.devlog.auto_retro.devrecord.error.DevRecordErrorCode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class DevRecordUpdateServiceTests {

    private final long recordId = 1L;
    private final long ownerId = 1L;
    private final long otherUserId = 2L;
    private final DevRecordDetail original = new DevRecordDetail(
        recordId,
        ownerId,
        "기존 제목",
        "기존 작업 내용",
        "기존 문제",
        "기존 해결",
        "기존 배운 점",
        DevRecordStatus.EASY,
        LocalDate.of(2026, 10, 13)
    );

    private InMemoryDevRecordStore store;
    private DevRecordUpdateService devRecordUpdateService;

    @BeforeEach
    void setUp() {
        store = new InMemoryDevRecordStore();
        devRecordUpdateService = new DevRecordUpdateService(store, store);
    }

    @Nested
    @DisplayName("성공")
    class Success {

        @Test
        @DisplayName("작성자가 수정하면 모든 수정 가능 필드가 요청 값으로 바뀐 상세 정보를 반환한다")
        void 작성자가_수정하면_변경된_상세_정보를_반환한다() {
            // given
            store.put(original);
            DevRecordUpdateCommand command = new DevRecordUpdateCommand(
                recordId,
                ownerId,
                "수정 제목",
                "수정 작업 내용",
                "수정 문제",
                "수정 해결",
                "수정 배운 점",
                DevRecordStatus.DIFFICULT,
                LocalDate.of(2026, 11, 1)
            );

            // when
            DevRecordDetail result = devRecordUpdateService.update(command);

            // then
            DevRecordDetail expected = new DevRecordDetail(
                recordId,
                ownerId,
                "수정 제목",
                "수정 작업 내용",
                "수정 문제",
                "수정 해결",
                "수정 배운 점",
                DevRecordStatus.DIFFICULT,
                LocalDate.of(2026, 11, 1)
            );
            assertThat(result).isEqualTo(expected);
            assertThat(store.find(recordId)).contains(expected);
        }

        @Test
        @DisplayName("선택 입력 필드를 null로 수정하면 기존 값이 비워진다")
        void 선택_입력_필드를_null로_수정하면_비워진다() {
            // given
            store.put(original);
            DevRecordUpdateCommand command = new DevRecordUpdateCommand(
                recordId,
                ownerId,
                "수정 제목",
                "수정 작업 내용",
                null,
                null,
                null,
                DevRecordStatus.NORMAL,
                LocalDate.of(2026, 10, 13)
            );

            // when
            DevRecordDetail result = devRecordUpdateService.update(command);

            // then
            assertThat(result.problemContent()).isNull();
            assertThat(result.solutionContent()).isNull();
            assertThat(result.learnedContent()).isNull();
            assertThat(store.find(recordId)).contains(result);
        }
    }

    @Nested
    @DisplayName("실패")
    class Failure {

        @Test
        @DisplayName("존재하지 않는 기록을 수정하면 RECORD_NOT_FOUND 예외가 발생하고 저장소는 변경되지 않는다")
        void 존재하지_않는_기록을_수정하면_실패한다() {
            // given
            DevRecordUpdateCommand command = updateCommand(ownerId);

            // when
            BusinessException exception = catchThrowableOfType(
                BusinessException.class,
                () -> devRecordUpdateService.update(command)
            );

            // then
            assertThat(exception).isNotNull();
            assertThat(exception.errorCode()).isEqualTo(DevRecordErrorCode.RECORD_NOT_FOUND);
            assertThat(store.updateCount).isZero();
            assertThat(store.find(recordId)).isEmpty();
        }

        @Test
        @DisplayName("다른 사용자의 기록을 수정하면 존재를 숨기는 RECORD_NOT_FOUND 예외가 발생하고 원본은 유지된다")
        void 본인_소유가_아닌_기록을_수정하면_실패한다() {
            // given
            store.put(original);
            DevRecordUpdateCommand command = updateCommand(otherUserId);

            // when
            BusinessException exception = catchThrowableOfType(
                BusinessException.class,
                () -> devRecordUpdateService.update(command)
            );

            // then
            assertThat(exception).isNotNull();
            assertThat(exception.errorCode()).isEqualTo(DevRecordErrorCode.RECORD_NOT_FOUND);
            assertThat(store.updateCount).isZero();
            assertThat(store.find(recordId)).contains(original);
        }
    }

    private DevRecordUpdateCommand updateCommand(long userId) {
        return new DevRecordUpdateCommand(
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
    }

    /**
     * 조회 후 수정하는 서비스 흐름의 결과 상태를 검증하기 위한 메모리 기반 포트 구현이다.
     * Fake 객체
     */
    private static class InMemoryDevRecordStore implements DevRecordLoadPort, DevRecordUpdatePort {

        private final Map<Long, DevRecordDetail> records = new HashMap<>();
        private int updateCount;

        void put(DevRecordDetail detail) {
            records.put(detail.recordId(), detail);
        }

        Optional<DevRecordDetail> find(long recordId) {
            return Optional.ofNullable(records.get(recordId));
        }

        @Override
        public Optional<DevRecordDetail> loadDetail(long recordId) {
            return find(recordId);
        }

        @Override
        public DevRecordDetail update(DevRecordUpdateCommand command) {
            updateCount++;
            DevRecordDetail current = records.get(command.recordId());
            DevRecordDetail updated = new DevRecordDetail(
                current.recordId(),
                current.userId(),
                command.title(),
                command.workContent(),
                command.problemContent(),
                command.solutionContent(),
                command.learnedContent(),
                command.status(),
                command.recordDate()
            );
            records.put(updated.recordId(), updated);
            return updated;
        }

        @Override
        public DevRecordSummaryPage loadPage(DevRecordSearchCondition condition) {
            throw new UnsupportedOperationException();
        }
    }
}
