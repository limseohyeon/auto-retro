package com.devlog.auto_retro.devrecord.application.service;

import com.devlog.auto_retro.aigeneration.application.port.in.TagCreateCommand;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordCreateCommand;
import com.devlog.auto_retro.devrecord.application.dto.DevRecordCreateWithTagsResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class DevRecordCreateWithTagsService {

    private final DevRecordCreateService devRecordCreateService;
    private final TagCreateService tagCreateService;

    public DevRecordCreateWithTagsResult create(DevRecordCreateCommand command) {
        long recordId = devRecordCreateService.create(command);

        TagCreateCommand tagCreateCommand = new TagCreateCommand(
            command.title(),
            command.workContent(),
            command.problemContent(),
            command.solutionContent(),
            command.learnedContent()
        );

        tagCreateService.create(recordId, tagCreateCommand);
        return new DevRecordCreateWithTagsResult(recordId, true);
    }
}
