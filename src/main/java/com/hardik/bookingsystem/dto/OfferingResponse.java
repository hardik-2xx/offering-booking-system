package com.hardik.bookingsystem.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OfferingResponse {

    private Long id;
    private String name;
    private Long courseId;
    private Long teacherId;
}