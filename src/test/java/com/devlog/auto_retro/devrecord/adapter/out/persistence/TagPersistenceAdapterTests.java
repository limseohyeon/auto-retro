package com.devlog.auto_retro.devrecord.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devlog.auto_retro.TestcontainersConfiguration;
import com.devlog.auto_retro.aigeneration.application.port.in.CreatedTag;
import com.devlog.auto_retro.devrecord.application.dto.SavedTag;
import com.devlog.auto_retro.devrecord.application.port.out.TagSavePort;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@DataJpaTest
@ActiveProfiles("test")
@Import({TagPersistenceAdapter.class, TestcontainersConfiguration.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class TagPersistenceAdapterTests {

    @Autowired
    private TagSavePort tagSavePort;

    @Autowired
    private JdbcClient jdbcClient;

    private long userId;

    @BeforeEach
    void setUp() {
        userId = jdbcClient.sql("insert into users (user_nm) values (:name) returning user_id")
            .param("name", "tag-test-" + UUID.randomUUID())
            .query(Long.class)
            .single();
    }

    @Test
    void 저장된_태그_ID를_기록에_연결한다() {
        long recordId = createRecord();

        List<SavedTag> savedTags = tagSavePort.save(recordId, List.of(
            new CreatedTag("Java", "LANGUAGE"),
            new CreatedTag("Spring Boot", "FRAMEWORK")
        ));

        assertThat(savedTags).extracting(SavedTag::name).containsExactly("Java", "Spring Boot");
        assertThat(linkedTagIds(recordId)).containsExactlyInAnyOrderElementsOf(
            savedTags.stream().map(SavedTag::id).toList()
        );
    }

    @Test
    void 태그를_재사용하고_해당_기록의_연결만_교체한다() {
        long recordId = createRecord();
        long otherRecordId = createRecord();
        CreatedTag sharedTag = new CreatedTag("TypeScript", "LANGUAGE");

        long sharedTagId = tagSavePort.save(otherRecordId, List.of(sharedTag)).getFirst().id();
        tagSavePort.save(recordId, List.of(sharedTag, new CreatedTag("React", "FRAMEWORK")));

        List<SavedTag> replacement = tagSavePort.save(recordId, List.of(
            new CreatedTag("TYPESCRIPT", "LANGUAGE"),
            new CreatedTag("Vue", "FRAMEWORK")
        ));

        assertThat(replacement.getFirst().id()).isEqualTo(sharedTagId);
        assertThat(linkedTagIds(recordId)).containsExactlyInAnyOrder(sharedTagId, replacement.getLast().id());
        assertThat(linkedTagIds(otherRecordId)).containsExactly(sharedTagId);
    }

    @Test
    void 새_연결_저장이_실패하면_기존_연결과_태그_상태를_복구한다() {
        long recordId = createRecord();
        long originalTagId = tagSavePort.save(recordId, List.of(
            new CreatedTag("PostgreSQL", "DB")
        )).getFirst().id();
        String newTagName = "rollback-" + UUID.randomUUID();

        // Keep the existing row valid for the test, but reject new rows for this fixture.
        jdbcClient.sql("""
            alter table record_tags add constraint ck_record_tags_reject_test_insert
            check (record_id <> %d) not valid
            """.formatted(recordId)).update();
        try {
            assertThatThrownBy(() -> tagSavePort.save(recordId, List.of(
                new CreatedTag(newTagName, "DB")
            ))).isInstanceOf(DataIntegrityViolationException.class);
        } finally {
            jdbcClient.sql("alter table record_tags drop constraint ck_record_tags_reject_test_insert").update();
        }

        assertThat(linkedTagIds(recordId)).containsExactly(originalTagId);
        assertThat(jdbcClient.sql("select tag_id from tags where tag_name = :name")
            .param("name", newTagName)
            .query(Long.class)
            .list()).isEmpty();
    }

    private long createRecord() {
        return jdbcClient.sql("""
            insert into dev_records (user_id, title, work_content, status, record_date)
            values (:userId, '기록', '작업 내용', 'NORMAL', current_date)
            returning record_id
            """)
            .param("userId", userId)
            .query(Long.class)
            .single();
    }

    private List<Long> linkedTagIds(long recordId) {
        return jdbcClient.sql("select tag_id from record_tags where record_id = :recordId")
            .param("recordId", recordId)
            .query(Long.class)
            .list();
    }
}
