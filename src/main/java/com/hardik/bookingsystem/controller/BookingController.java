package com.hardik.bookingsystem.controller;

import com.hardik.bookingsystem.dto.BookingDetailsResponse;
import com.hardik.bookingsystem.dto.BookingResponse;
import com.hardik.bookingsystem.service.BookingService;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parents")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/{parentId}/book/{offeringId}")
    public BookingResponse bookOffering(@PathVariable Long parentId, @PathVariable Long offeringId) {
        return bookingService.bookOffering(parentId, offeringId);
    }

    @GetMapping("/{parentId}/bookings")
    public List<BookingDetailsResponse> getBookings(@PathVariable Long parentId) {
        return bookingService.getBookings(parentId);
    }
}