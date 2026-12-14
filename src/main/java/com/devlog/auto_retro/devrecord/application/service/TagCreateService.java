package com.devlog.auto_retro.devrecord.application.service;

import com.devlog.auto_retro.aigeneration.application.port.in.CreatedTag;
import com.devlog.auto_retro.aigeneration.application.port.in.TagCreateCommand;
import com.devlog.auto_retro.aigeneration.application.port.in.TagCreatePort;
import com.devlog.auto_retro.aigeneration.domain.tagging.ValidatedTag;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class TagCreateService {

    private final TagCreatePort tagCreatePort;

    public boolean create(TagCreateCommand tagCreateCommand){
        CreatedTag createdTag = tagCreatePort.create(tagCreateCommand);


        if(createdTag != null){
            return true;
        }
        return false;
    }
}
