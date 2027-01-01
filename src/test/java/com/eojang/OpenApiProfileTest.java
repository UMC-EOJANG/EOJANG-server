package com.eojang;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class OpenApiProfileTest {

    @SpringBootTest
    @AutoConfigureMockMvc
    @Import(TestcontainersConfiguration.class)
    @DirtiesContext
    abstract static class ProfileTest {

        @Autowired
        MockMvc mvc;
    }

    abstract static class Enabled extends ProfileTest {

        @Test
        void Swagger_UI와_API_명세를_제공한다() throws Exception {
            mvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());

            mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("어장관리 API"))
                .andExpect(jsonPath("$.info.version").value("v1"));
        }
    }

    abstract static class Disabled extends ProfileTest {

        @Test
        void Swagger_UI와_API_명세를_제공하지_않는다() throws Exception {
            mvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isNotFound());

            mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isNotFound());
        }
    }

    @Nested
    @TestPropertySource(properties = "spring.profiles.active=local")
    class Local extends Enabled {
    }

    @Nested
    @TestPropertySource(properties = "spring.profiles.active=dev")
    class Dev extends Enabled {
    }

    @Nested
    @TestPropertySource(properties = "spring.profiles.active=prod")
    class Prod extends Disabled {
    }

    @Nested
    @TestPropertySource(properties = "spring.profiles.active=dev,prod")
    class DevAndProd extends Disabled {
    }

    @Nested
    @TestPropertySource(properties = "spring.profiles.active=default")
    class DefaultProfile extends Disabled {
    }
}
