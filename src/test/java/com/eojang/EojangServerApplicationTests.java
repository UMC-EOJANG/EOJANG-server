package com.eojang;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class EojangServerApplicationTests {

    @Test
    void DB_세션은_한국_시간을_사용한다(@Autowired JdbcTemplate jdbc) {
        assertThat(jdbc.queryForObject("SHOW TIME ZONE", String.class))
            .isEqualTo("Asia/Seoul");
    }

    @Test
    void Redis에_저장한_값을_조회한다(@Autowired StringRedisTemplate redis) {
        redis.opsForValue().set("test:startup", "ok");

        assertThat(redis.opsForValue().get("test:startup"))
            .isEqualTo("ok");
    }
}
