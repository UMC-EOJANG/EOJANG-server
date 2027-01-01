package com.eojang.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class TimeConfigTest {

    private final Clock clock = new TimeConfig().clock();

    @Test
    void 공통_시계는_한국_시간을_사용한다() {
        assertThat(clock.getZone()).isEqualTo(ZoneId.of("Asia/Seoul"));
    }

    @Test
    void 감사_시각은_한국_시간으로_기록하고_UTC로_변환할_수_있다() {
        Instant utc = Instant.parse("2026-12-29T15:00:00Z");
        Clock fixedClock = Clock.fixed(utc, clock.getZone());
        var provider = new JpaAuditingConfig().auditingDateTimeProvider(fixedClock);

        LocalDateTime kst = LocalDateTime.from(provider.getNow().orElseThrow());

        assertThat(kst).isEqualTo(LocalDateTime.of(2026, 12, 30, 0, 0));
        assertThat(kst.atZone(clock.getZone()).toInstant()).isEqualTo(utc);
    }
}
