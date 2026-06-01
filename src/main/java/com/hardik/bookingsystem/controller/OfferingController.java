package com.hardik.bookingsystem.controller;

import com.hardik.bookingsystem.dto.CreateOfferingRequest;
import com.hardik.bookingsystem.dto.CreateSessionRequest;
import com.hardik.bookingsystem.dto.OfferingResponse;
import com.hardik.bookingsystem.dto.ParentOfferingResponse;
import com.hardik.bookingsystem.dto.SessionResponse;
import com.hardik.bookingsystem.dto.TeacherOfferingResponse;
import com.hardik.bookingsystem.service.OfferingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/offerings")
@RequiredArgsConstructor
public class OfferingController {

    private final OfferingService offeringService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OfferingResponse createOffering(@Valid @RequestBody CreateOfferingRequest request) {
        return offeringService.createOffering(request);
    }

    @PostMapping("/{offeringId}/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse addSession(@PathVariable Long offeringId, @Valid @RequestBody CreateSessionRequest request) {
        return offeringService.addSession(offeringId, request);
    }

    @GetMapping("/teacher/{teacherId}")
    public List<TeacherOfferingResponse> getTeacherOfferings(@PathVariable Long teacherId) {
        return offeringService.getTeacherOfferings(teacherId);
    }

    @GetMapping("/parents/{parentId}/available-offerings")
    public List<ParentOfferingResponse> getAvailableOfferings(@PathVariable Long parentId) {
        return offeringService.getAllAvailableOfferings(parentId);
    }
}