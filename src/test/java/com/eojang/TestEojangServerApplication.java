package com.eojang;

import org.springframework.boot.SpringApplication;

public class TestEojangServerApplication {

    public static void main(String[] args) {
        SpringApplication.from(EojangServerApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
