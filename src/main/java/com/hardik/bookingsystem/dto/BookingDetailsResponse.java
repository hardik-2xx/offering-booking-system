package com.hardik.bookingsystem.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BookingDetailsResponse {

    private Long bookingId;
    private Long offeringId;
    private String offeringName;
    private List<ParentSessionResponse> sessions;
}