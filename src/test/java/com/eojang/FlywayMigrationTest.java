package com.eojang;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class FlywayMigrationTest {

    @Test
    void 초기_스키마가_적용되고_재실행해도_중복_적용되지_않는다(@Autowired Flyway flyway) {
        flyway.validate();

        var info = flyway.info();
        assertThat(info.applied())
            .extracting(MigrationInfo::getScript)
            .containsOnlyOnce("V1__init_schema.sql");
        assertThat(info.pending()).isEmpty();
        assertThat(flyway.migrate().migrationsExecuted).isZero();
    }

    @Test
    void 초기_스키마의_테이블이_모두_생성된다(@Autowired JdbcTemplate jdbc) {
        var tables = jdbc.queryForList("""
            SELECT table_name
            FROM information_schema.tables
            WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
            """, String.class);

        assertThat(tables).contains(
            "member", "social_account", "auth_session", "terms", "member_consent",
            "fishing_trip", "trip_environment", "trip_report", "catch_record",
            "species", "species_alias", "species_regulation",
            "media_asset", "ai_config", "ai_analysis", "ai_candidate",
            "level_definition", "experience_ledger", "badge_definition", "member_badge",
            "outbox_event", "friendship", "notification",
            "post", "post_image", "companion_recruitment", "post_comment", "content_report",
            "aquarium_entry", "decoration_definition", "aquarium_decoration"
        );
    }
}
