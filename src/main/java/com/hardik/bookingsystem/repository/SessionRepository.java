package com.hardik.bookingsystem.repository;

import com.hardik.bookingsystem.entity.Session;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findAllByOfferingIdIn(List<Long> offeringIds);
}