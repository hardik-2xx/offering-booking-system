package com.hardik.bookingsystem.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TeacherOfferingResponse {

    private Long offeringId;
    private String offeringName;
    private String courseName;

    private List<SessionSummaryResponse> sessions;
}