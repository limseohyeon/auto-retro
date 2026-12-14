package com.devlog.auto_retro.devrecord.adapter.out.persistence.repository;

import com.devlog.auto_retro.devrecord.adapter.out.persistence.entity.RecordTagJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RecordTagJpaRepository extends JpaRepository<RecordTagJpaEntity, Long> {

    @Modifying
    @Query("delete from RecordTagJpaEntity link where link.recordId = :recordId")
    void deleteLinksByRecordId(@Param("recordId") long recordId);
}
