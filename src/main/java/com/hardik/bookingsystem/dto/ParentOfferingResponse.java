package com.hardik.bookingsystem.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ParentOfferingResponse {
    private Long offeringId;
    private String offeringName;
    private String courseName;
    private List<ParentSessionResponse> sessions;
}