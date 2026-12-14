package com.devlog.auto_retro.aigeneration.application.port.in;

import com.devlog.auto_retro.aigeneration.domain.tagging.ValidatedTag;

public interface TagCreatePort {
    CreatedTag create(TagCreateCommand tagCreateCommand);
}
