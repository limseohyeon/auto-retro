package com.devlog.auto_retro.devrecord.adapter.in.web.request;

import com.devlog.auto_retro.devrecord.application.dto.DevRecordUpdateCommand;
import com.devlog.auto_retro.devrecord.domain.DevRecordStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record DevRecordUpdateRequest(

    @NotBlank
    String title,

    @NotBlank
    String workContent,

    String problemContent,

    String solutionContent,

    String learnedContent,

    @NotNull
    DevRecordStatus status,

    @NotNull
    LocalDate recordDate
) {

    public DevRecordUpdateCommand toCommand(long recordId, long userId){
        return new DevRecordUpdateCommand(
            recordId,
            userId,
            title,
            workContent,
            problemContent,
            solutionContent,
            learnedContent,
            status,
            recordDate
        );
    }
}
