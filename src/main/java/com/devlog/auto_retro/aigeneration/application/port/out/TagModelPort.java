package com.devlog.auto_retro.aigeneration.application.port.out;

import com.devlog.auto_retro.aigeneration.application.dto.RawTag;
import com.devlog.auto_retro.aigeneration.application.port.in.TagCreateCommand;

import java.util.List;

public interface TagModelPort {
    List<RawTag> create(TagCreateCommand tagCreateCommand);
}
