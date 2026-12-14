package com.devlog.auto_retro.devrecord.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "record_tags")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RecordTagJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_tag_id")
    private Long id;

    @Column(name = "record_id", nullable = false)
    private long recordId;

    @Column(name = "tag_id", nullable = false)
    private long tagId;

    public RecordTagJpaEntity(long recordId, long tagId) {
        this.recordId = recordId;
        this.tagId = tagId;
    }
}
