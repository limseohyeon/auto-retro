package com.devlog.auto_retro.devrecord.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import com.devlog.auto_retro.common.error.BusinessException;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordDetail;
import com.devlog.auto_retro.devrecord.application.port.out.DevRecordDeletePort;
import com.devlog.auto_retro.devrecord.application.port.out.DevRecordLoadPort;
import com.devlog.auto_retro.devrecord.domain.DevRecordStatus;
import com.devlog.auto_retro.devrecord.error.DevRecordErrorCode;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DevRecordDeleteServiceTests {

    @Mock
    private DevRecordLoadPort devRecordLoadPort;

    @Mock
    private DevRecordDeletePort devRecordDeletePort;

    @InjectMocks
    private DevRecordDeleteService devRecordDeleteService;

    private final long recordId = 1L;
    private final long userId = 1L;
    private final DevRecordDetail devRecordDetail = new DevRecordDetail(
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

    @Test
    void 존재하지_않는_기록을_삭제하면_예외가_발생한다(){
        //given
        given(devRecordLoadPort.loadDetail(2L)).willReturn(Optional.empty());

        //when
        BusinessException exception = catchThrowableOfType(
            BusinessException.class,
            () -> devRecordDeleteService.delete(2L, userId)
        );

        //then
        assertThat(exception).isNotNull();
        assertThat(exception.errorCode())
            .isEqualTo(DevRecordErrorCode.RECORD_NOT_FOUND);
        then(devRecordDeletePort).should(never()).delete(anyLong());
    }

    @Test
    void 개발기록의_소유자와_일치하지_않은_사용자가_요청하면_예외가_발생한다(){
        //given
        given(devRecordLoadPort.loadDetail(recordId)).willReturn(Optional.of(devRecordDetail));

        //when
        BusinessException exception = catchThrowableOfType(
            BusinessException.class,
            () -> devRecordDeleteService.delete(recordId, 2L)
        );

        //then
        assertThat(exception).isNotNull();
        assertThat(exception.errorCode())
            .isEqualTo(DevRecordErrorCode.RECORD_NOT_FOUND);
        then(devRecordDeletePort).should(never()).delete(anyLong());


    }

    @Test
    void 정상적인_요청인_경우_삭제에_성공한다(){
        //given
        given(devRecordLoadPort.loadDetail(recordId)).willReturn(Optional.of(devRecordDetail));

        //when
        devRecordDeleteService.delete(recordId, userId);

        //then
        then(devRecordDeletePort).should().delete(recordId);
    }
}
