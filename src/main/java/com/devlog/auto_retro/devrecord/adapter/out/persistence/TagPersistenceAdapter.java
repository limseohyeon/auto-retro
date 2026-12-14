package com.devlog.auto_retro.devrecord.adapter.out.persistence;

import com.devlog.auto_retro.aigeneration.application.port.in.CreatedTag;
import com.devlog.auto_retro.common.error.BusinessException;
import com.devlog.auto_retro.devrecord.adapter.out.persistence.entity.RecordTagJpaEntity;
import com.devlog.auto_retro.devrecord.adapter.out.persistence.entity.TagJpaEntity;
import com.devlog.auto_retro.devrecord.adapter.out.persistence.repository.DevRecordJpaRepository;
import com.devlog.auto_retro.devrecord.adapter.out.persistence.repository.RecordTagJpaRepository;
import com.devlog.auto_retro.devrecord.adapter.out.persistence.repository.TagJpaRepository;
import com.devlog.auto_retro.devrecord.application.dto.SavedTag;
import com.devlog.auto_retro.devrecord.application.port.out.TagSavePort;
import com.devlog.auto_retro.devrecord.error.DevRecordErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
public class TagPersistenceAdapter implements TagSavePort {

    private final DevRecordJpaRepository devRecordJpaRepository;
    private final RecordTagJpaRepository recordTagJpaRepository;
    private final TagJpaRepository tagJpaRepository;

    @Override
    @Transactional
    public List<SavedTag> save(long recordId, List<CreatedTag> tags) {
        if (tags.isEmpty()) {
            throw new IllegalArgumentException("At least one tag is required to replace record tags");
        }

        devRecordJpaRepository.findByIdForUpdate(recordId)
            .orElseThrow(() -> new BusinessException(DevRecordErrorCode.RECORD_NOT_FOUND));

        List<SavedTag> savedTags = tags.stream()
            .map(this::findOrSaveTag)
            .map(entity -> new SavedTag(
                entity.getId(),
                entity.getTagName(),
                entity.getCategory()
            ))
            .distinct()
            .toList();

        recordTagJpaRepository.deleteLinksByRecordId(recordId);
        recordTagJpaRepository.saveAll(savedTags.stream()
            .map(tag -> new RecordTagJpaEntity(recordId, tag.id()))
            .toList());

        return savedTags;
    }

    private TagJpaEntity findOrSaveTag(CreatedTag tag) {
        String category = tag.category();
        return tagJpaRepository.findReusableTag(tag.name(), category)
            .orElseGet(() -> tagJpaRepository.save(TagJpaEntity.create(null, tag.name(), category)));
    }
}
