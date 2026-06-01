package com.hardik.bookingsystem.service.impl;

import com.hardik.bookingsystem.dto.CreateOfferingRequest;
import com.hardik.bookingsystem.dto.CreateSessionRequest;
import com.hardik.bookingsystem.dto.OfferingResponse;
import com.hardik.bookingsystem.dto.ParentOfferingResponse;
import com.hardik.bookingsystem.dto.ParentSessionResponse;
import com.hardik.bookingsystem.dto.SessionResponse;
import com.hardik.bookingsystem.dto.SessionSummaryResponse;
import com.hardik.bookingsystem.dto.TeacherOfferingResponse;
import com.hardik.bookingsystem.entity.Course;
import com.hardik.bookingsystem.entity.Offering;
import com.hardik.bookingsystem.entity.Parent;
import com.hardik.bookingsystem.entity.Session;
import com.hardik.bookingsystem.entity.Teacher;
import com.hardik.bookingsystem.exception.ResourceNotFoundException;
import com.hardik.bookingsystem.repository.CourseRepository;
import com.hardik.bookingsystem.repository.OfferingRepository;
import com.hardik.bookingsystem.repository.ParentRepository;
import com.hardik.bookingsystem.repository.SessionRepository;
import com.hardik.bookingsystem.repository.TeacherRepository;
import com.hardik.bookingsystem.service.OfferingService;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OfferingServiceImpl implements OfferingService {

    private final OfferingRepository offeringRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final SessionRepository sessionRepository;
    private final ParentRepository parentRepository;

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    @Override
    public OfferingResponse createOffering(CreateOfferingRequest request) {

        Course course = courseRepository.findById(request.getCourseId())
            .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
            .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        Offering offering = Offering.builder()
            .name(request.getName())
            .course(course)
            .teacher(teacher)
            .build();

        Offering savedOffering = offeringRepository.save(offering);

        return OfferingResponse.builder()
            .id(savedOffering.getId())
            .name(savedOffering.getName())
            .courseId(savedOffering.getCourse().getId())
            .teacherId(savedOffering.getTeacher().getId())
            .build();
    }

    @Override
    public SessionResponse addSession(Long offeringId, CreateSessionRequest request) {
        
        Offering offering = offeringRepository.findById(offeringId)
            .orElseThrow(() -> new ResourceNotFoundException("Offering not found"));
            
        ZoneId zoneId = ZoneId.of(offering.getTeacher().getTimezone());
        
        Instant startTimeUtc = request.getStartTime()
            .atZone(zoneId)
            .toInstant();
            
        Instant endTimeUtc = request.getEndTime()
            .atZone(zoneId)
            .toInstant();
            
        if (!endTimeUtc.isAfter(startTimeUtc)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        
        Session session = Session.builder()
            .offering(offering)
            .startTime(startTimeUtc)
            .endTime(endTimeUtc)
            .build();

        Session savedSession = sessionRepository.save(session);

        return SessionResponse.builder()
            .id(savedSession.getId())
            .offeringId(offeringId)
            .startTimeUtc(savedSession.getStartTime())
            .endTimeUtc(savedSession.getEndTime())
            .build();
    }
    
    // @Override
    // public List<TeacherOfferingResponse> getTeacherOfferings(Long teacherId) {
    //     teacherRepository.findById(teacherId)
    //         .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
            
    //     List<Offering> offerings = offeringRepository.findAllByTeacherId(teacherId);
    //     List<Long> offeringIds = offerings.stream().map(Offering::getId).toList();
    //     List<Session> allSessions = sessionRepository.findAllByOfferingIdIn(offeringIds);
        
    //     return offerings.stream().map(offering -> {
    //         List<SessionSummaryResponse> sessionSummaries = allSessions.stream()
    //             .filter(session -> session.getOffering().getId().equals(offering.getId()))
    //             .map(session -> SessionSummaryResponse.builder()
    //                 .sessionId(session.getId())
    //                 .startTime(session.getStartTime())
    //                 .endTime(session.getEndTime())
    //                 .build()).collect(Collectors.toList());

    //         return TeacherOfferingResponse.builder()
    //             .offeringId(offering.getId())
    //             .offeringName(offering.getName())
    //             .courseName(offering.getCourse().getName())
    //             .sessions(sessionSummaries)
    //             .build();
    //     }).collect(Collectors.toList());
    // }

    @Override
    public List<TeacherOfferingResponse> getTeacherOfferings(Long teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
            .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        String teacherTimezone = teacher.getTimezone();

        List<Offering> offerings = offeringRepository.findAllByTeacherId(teacherId);
        List<Long> offeringIds = offerings.stream().map(Offering::getId).toList();
        List<Session> allSessions = sessionRepository.findAllByOfferingIdIn(offeringIds);

        return offerings.stream().map(offering -> {
            List<SessionSummaryResponse> sessionSummaries = allSessions.stream()
                .filter(session -> session.getOffering().getId().equals(offering.getId()))
                .map(session -> SessionSummaryResponse.builder()
                        .sessionId(session.getId())
                        .startTime(formatForTimezone(session.getStartTime(), teacherTimezone))
                        .endTime(formatForTimezone(session.getEndTime(), teacherTimezone))
                        .build()).collect(Collectors.toList());

            return TeacherOfferingResponse.builder()
                .offeringId(offering.getId())
                .offeringName(offering.getName())
                .courseName(offering.getCourse().getName())
                .sessions(sessionSummaries)
                .build();
        }).collect(Collectors.toList());
    }

    @Override
    public List<ParentOfferingResponse> getAllAvailableOfferings(Long parentId) {
        Parent parent = parentRepository.findById(parentId)
            .orElseThrow(() -> new ResourceNotFoundException("Parent not found"));

        String parentTimezone = parent.getTimezone();
        List<Offering> offerings = offeringRepository.findAll();
        List<Long> offeringIds = offerings.stream().map(Offering::getId).toList();
        List<Session> allSessions = sessionRepository.findAllByOfferingIdIn(offeringIds);
        
        return offerings.stream().map(offering -> {
            List<ParentSessionResponse> sessionResponses = allSessions.stream()
                    .filter(session -> session.getOffering().getId().equals(offering.getId()))
                    .map(session -> ParentSessionResponse.builder()
                            .sessionId(session.getId())
                            .startTime(formatForTimezone(session.getStartTime(), parentTimezone))
                            .endTime(formatForTimezone(session.getEndTime(), parentTimezone))
                            .build()).collect(Collectors.toList());
            
            return ParentOfferingResponse.builder()
                    .offeringId(offering.getId())
                    .offeringName(offering.getName())
                    .courseName(offering.getCourse().getName())
                    .sessions(sessionResponses)
                    .build();
        }).collect(Collectors.toList());
    }

    private String formatForTimezone(Instant instant, String timezone) {
        return instant.atZone(ZoneId.of(timezone)).format(DISPLAY_FORMAT);
    }
}