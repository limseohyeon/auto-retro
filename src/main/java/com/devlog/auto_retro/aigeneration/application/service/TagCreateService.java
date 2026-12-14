package com.devlog.auto_retro.aigeneration.application.service;

import com.devlog.auto_retro.aigeneration.application.port.in.CreatedTag;
import com.devlog.auto_retro.aigeneration.application.port.in.TagCreateCommand;
import com.devlog.auto_retro.aigeneration.application.port.in.TagCreatePort;
import com.devlog.auto_retro.aigeneration.domain.tagging.ValidatedTag;
import org.springframework.stereotype.Service;

@Service
public class TagCreateService implements TagCreatePort {

    @Override
    public CreatedTag create(TagCreateCommand  tagCreateCommand) {
        return null;
    }
}
