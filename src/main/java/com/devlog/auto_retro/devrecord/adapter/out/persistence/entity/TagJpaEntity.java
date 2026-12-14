package com.devlog.auto_retro.devrecord.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "tags")
public class TagJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tag_id")
    private Long id;

    @Column(name = "tag_name", nullable = false, length = 100)
    private String tagName;

    @Column(name = "category", nullable = false, length = 20)
    private String category;

    public TagJpaEntity(Long id, String tagName, String category) {
        this.id = id;
        this.tagName = tagName;
        this.category = category;
    }

    public static TagJpaEntity create(Long id, String tagName, String category) {
        return new TagJpaEntity(id, tagName, category);
    }
}
