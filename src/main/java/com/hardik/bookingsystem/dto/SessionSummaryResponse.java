package com.hardik.bookingsystem.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SessionSummaryResponse {

    private Long sessionId;
    private String startTime;
    private String endTime;
}