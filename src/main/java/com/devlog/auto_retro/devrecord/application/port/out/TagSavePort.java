package com.devlog.auto_retro.devrecord.application.port.out;

import com.devlog.auto_retro.aigeneration.application.port.in.CreatedTag;
import com.devlog.auto_retro.devrecord.application.dto.SavedTag;

import java.util.List;

public interface TagSavePort {
    List<SavedTag> save(long recordId, List<CreatedTag> tags);
}
