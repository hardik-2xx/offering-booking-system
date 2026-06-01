package com.hardik.bookingsystem.dto;

import java.time.Instant;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SessionResponse {

    private Long id;
    private Long offeringId;
    private Instant startTimeUtc;
    private Instant endTimeUtc;
}