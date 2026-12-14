package com.devlog.auto_retro.devrecord.adapter.out.persistence.repository;

import com.devlog.auto_retro.devrecord.adapter.out.persistence.entity.TagJpaEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TagJpaRepository extends JpaRepository<TagJpaEntity, Long> {

    @Query(value = """
        select tag_id, tag_name, category
        from tags
        where lower(tag_name) = lower(:name) and category = :category
        order by tag_id
        limit 1
        """, nativeQuery = true)
    Optional<TagJpaEntity> findReusableTag(@Param("name") String name, @Param("category") String category);
}
