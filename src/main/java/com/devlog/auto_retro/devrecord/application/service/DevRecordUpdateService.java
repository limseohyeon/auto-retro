package com.devlog.auto_retro.devrecord.application.service;

import com.devlog.auto_retro.common.error.BusinessException;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordDetail;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordUpdateCommand;
import com.devlog.auto_retro.devrecord.application.port.out.DevRecordLoadPort;
import com.devlog.auto_retro.devrecord.application.port.out.DevRecordUpdatePort;
import com.devlog.auto_retro.devrecord.error.DevRecordErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DevRecordUpdateService {

    private final DevRecordLoadPort devRecordLoadPort;
    private final DevRecordUpdatePort devRecordUpdatePort;

    public DevRecordDetail update(DevRecordUpdateCommand command) {
        devRecordLoadPort.loadDetail(command.recordId())
            .filter(detail -> detail.userId() == command.userId())
            .orElseThrow(() ->
                new BusinessException(DevRecordErrorCode.RECORD_NOT_FOUND)
            );

        return devRecordUpdatePort.update(command);
    }
}
