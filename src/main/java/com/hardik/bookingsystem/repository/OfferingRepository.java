package com.hardik.bookingsystem.repository;

import com.hardik.bookingsystem.entity.Offering;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OfferingRepository extends JpaRepository<Offering, Long> {
    List<Offering> findAllByTeacherId(Long teacherId);
}