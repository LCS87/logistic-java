package com.logistic.health;

import java.time.Instant;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PingController {

    private final JdbcTemplate jdbcTemplate;

    public PingController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/ping")
    public PingResponse ping() {
        String database = "up";
        try {
            jdbcTemplate.queryForObject("select 1", Integer.class);
        } catch (RuntimeException ex) {
            database = "down";
        }
        return new PingResponse("ok", database, Instant.now());
    }
}
