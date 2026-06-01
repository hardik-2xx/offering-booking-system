package com.hardik.bookingsystem.service.impl;

import com.hardik.bookingsystem.dto.BookingDetailsResponse;
import com.hardik.bookingsystem.dto.BookingResponse;
import com.hardik.bookingsystem.dto.ParentSessionResponse;
import com.hardik.bookingsystem.entity.Booking;
import com.hardik.bookingsystem.entity.Offering;
import com.hardik.bookingsystem.entity.Parent;
import com.hardik.bookingsystem.entity.Session;
import com.hardik.bookingsystem.exception.ResourceNotFoundException;
import com.hardik.bookingsystem.repository.BookingRepository;
import com.hardik.bookingsystem.repository.OfferingRepository;
import com.hardik.bookingsystem.repository.ParentRepository;
import com.hardik.bookingsystem.repository.SessionRepository;
import com.hardik.bookingsystem.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final ParentRepository parentRepository;
    private final OfferingRepository offeringRepository;
    private final BookingRepository bookingRepository;
    private final SessionRepository sessionRepository;

    @Override
    @Transactional
    public BookingResponse bookOffering(Long parentId, Long offeringId) {
        // 1. Fetch parent
        Parent parent = parentRepository.findWithLockById(parentId)
            .orElseThrow(() -> new ResourceNotFoundException("Parent not found"));

        // 2. Fetch offering
        Offering offering = offeringRepository.findById(offeringId)
            .orElseThrow(() -> new ResourceNotFoundException("Offering not found"));

        // 3. Get sessions of the new offering
        List<Session> newSessions = sessionRepository.findAllByOfferingIdIn(List.of(offeringId));

        // 4. Get existing bookings of parent
        List<Booking> existingBookings = bookingRepository.findByParentId(parentId);

        // 5. Get existing sessions
        List<Long> existingOfferingIds = existingBookings.stream().map(b -> b.getOffering().getId()).toList();
        List<Session> existingSessions = sessionRepository.findAllByOfferingIdIn(existingOfferingIds);

        // 6. Conflict detection
        boolean hasConflict = newSessions.stream().anyMatch(newSession ->
                existingSessions.stream().anyMatch(existingSession ->
                        newSession.getStartTime().isBefore(existingSession.getEndTime())
                                && existingSession.getStartTime().isBefore(newSession.getEndTime())
                )
        );

        if (hasConflict) {
            throw new IllegalArgumentException("Booking conflicts with existing schedule");
        }

        // 7. Create booking
        Booking booking = Booking.builder()
                .parent(parent)
                .offering(offering)
                .bookedAt(Instant.now())
                .build();

        Booking saved = bookingRepository.save(booking);

        return BookingResponse.builder()
                .bookingId(saved.getId())
                .parentId(parentId)
                .offeringId(offeringId)
                .build();
    }

    @Override
    public List<BookingDetailsResponse> getBookings(Long parentId) {
        Parent parent = parentRepository.findById(parentId)
            .orElseThrow(() -> new ResourceNotFoundException("Parent not found"));

        String parentTimezone = parent.getTimezone();

        List<Booking> bookings = bookingRepository.findByParentId(parentId);

        List<Long> offeringIds = bookings.stream()
            .map(b -> b.getOffering().getId())
            .toList();

        List<Session> allSessions = sessionRepository.findAllByOfferingIdIn(offeringIds);

        return bookings.stream()
                .map(booking -> {
                    Long offeringId = booking.getOffering().getId();
                    List<ParentSessionResponse> sessionResponses = allSessions.stream()
                        .filter(session -> session.getOffering().getId().equals(offeringId))
                        .map(session -> ParentSessionResponse.builder()
                                .sessionId(session.getId())
                                .startTime(session.getStartTime().atZone(ZoneId.of(parentTimezone)).toString())
                                .endTime(session.getEndTime().atZone(ZoneId.of(parentTimezone)).toString())
                                .build()).toList();

                return BookingDetailsResponse.builder()
                        .bookingId(booking.getId())
                        .offeringId(offeringId)
                        .offeringName(booking.getOffering().getName())
                        .sessions(sessionResponses)
                        .build();
            }).toList();
    }
}