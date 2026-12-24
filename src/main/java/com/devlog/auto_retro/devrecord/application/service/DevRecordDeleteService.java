package com.devlog.auto_retro.devrecord.application.service;

import com.devlog.auto_retro.common.error.BusinessException;
import com.devlog.auto_retro.devrecord.application.port.out.DevRecordDeletePort;
import com.devlog.auto_retro.devrecord.application.port.out.DevRecordLoadPort;
import com.devlog.auto_retro.devrecord.error.DevRecordErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DevRecordDeleteService {

    private final DevRecordLoadPort devRecordLoadPort;
    private final DevRecordDeletePort devRecordDeletePort;

    public void delete(long recordId, long userId) {
        devRecordLoadPort.loadDetail(recordId)
            .filter(detail -> detail.userId() == userId)
            .orElseThrow(() ->
                new BusinessException(DevRecordErrorCode.RECORD_NOT_FOUND)
            );

        devRecordDeletePort.delete(recordId);
    }
}
