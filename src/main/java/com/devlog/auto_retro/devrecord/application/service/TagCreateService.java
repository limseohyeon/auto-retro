package com.devlog.auto_retro.devrecord.application.service;

import com.devlog.auto_retro.aigeneration.application.port.in.CreatedTag;
import com.devlog.auto_retro.aigeneration.application.port.in.TagCreateCommand;
import com.devlog.auto_retro.aigeneration.application.port.in.TagCreatePort;
import com.devlog.auto_retro.devrecord.application.dto.SavedTag;
import com.devlog.auto_retro.devrecord.application.port.out.TagSavePort;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TagCreateService {

    private final TagCreatePort tagCreatePort;
    private final TagSavePort tagSavePort;

    public List<SavedTag> create(long recordId, TagCreateCommand tagCreateCommand) {
        List<CreatedTag> tags = tagCreatePort.create(tagCreateCommand);
        return tagSavePort.save(recordId, tags);
    }
}
