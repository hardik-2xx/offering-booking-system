package com.hardik.bookingsystem.service;

import java.util.List;

import com.hardik.bookingsystem.dto.BookingDetailsResponse;
import com.hardik.bookingsystem.dto.BookingResponse;

public interface BookingService {
    BookingResponse bookOffering(Long parentId, Long offeringId);
    List<BookingDetailsResponse> getBookings(Long parentId);
}