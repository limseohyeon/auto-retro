package com.devlog.auto_retro.aigeneration.application.port.in;

import com.devlog.auto_retro.aigeneration.domain.tagging.TagCategory;

public record CreatedTag(
    String name,
    TagCategory category) {
}
