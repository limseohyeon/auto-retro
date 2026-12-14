package com.devlog.auto_retro.devrecord.application.dto;

public record DevRecordCreateWithTagsResult(
    long id,
    boolean taggingSucceeded
) {
}
