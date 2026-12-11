package com.devlog.auto_retro.devrecord.application.port.out;

import com.devlog.auto_retro.devrecord.application.dto.DevRecordDetail;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordUpdateCommand;

public interface DevRecordUpdatePort {

    DevRecordDetail update(DevRecordUpdateCommand command);
}
