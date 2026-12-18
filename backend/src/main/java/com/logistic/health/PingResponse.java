package com.logistic.health;

import java.time.Instant;

public record PingResponse(String status, String database, Instant timestamp) {
}
