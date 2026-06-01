package com.hardik.bookingsystem.service;

import java.util.List;

import com.hardik.bookingsystem.dto.CreateOfferingRequest;
import com.hardik.bookingsystem.dto.CreateSessionRequest;
import com.hardik.bookingsystem.dto.OfferingResponse;
import com.hardik.bookingsystem.dto.ParentOfferingResponse;
import com.hardik.bookingsystem.dto.SessionResponse;
import com.hardik.bookingsystem.dto.TeacherOfferingResponse;

public interface OfferingService {

    OfferingResponse createOffering(CreateOfferingRequest request);
    SessionResponse addSession(Long offeringId, CreateSessionRequest request);
    List<TeacherOfferingResponse> getTeacherOfferings(Long teacherId);
    List<ParentOfferingResponse> getAllAvailableOfferings(Long parentId);
}