package com.devlog.auto_retro.aigeneration.application.port.in;

import com.devlog.auto_retro.aigeneration.domain.tagging.ValidatedTag;

import java.util.List;

public interface TagCreatePort {
    List<CreatedTag> create(TagCreateCommand tagCreateCommand);
}
