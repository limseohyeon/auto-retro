package com.devlog.auto_retro.aigeneration.application.service;

import com.devlog.auto_retro.aigeneration.application.port.in.CreatedTag;
import com.devlog.auto_retro.aigeneration.application.port.in.TagCreateCommand;
import com.devlog.auto_retro.aigeneration.application.port.in.TagCreatePort;
import com.devlog.auto_retro.aigeneration.application.port.out.TagModelPort;
import com.devlog.auto_retro.aigeneration.domain.tagging.ValidatedTag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("aiTagCreateService")
@RequiredArgsConstructor
public class TagCreateService implements TagCreatePort {

    private final TagModelPort tagModelPort;

    @Override
    public List<CreatedTag> create(TagCreateCommand  tagCreateCommand) {

        return null;
    }
}
