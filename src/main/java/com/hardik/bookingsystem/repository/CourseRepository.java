package com.hardik.bookingsystem.repository;

import com.hardik.bookingsystem.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}