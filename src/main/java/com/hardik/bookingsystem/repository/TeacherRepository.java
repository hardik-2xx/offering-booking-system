package com.hardik.bookingsystem.repository;

import com.hardik.bookingsystem.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
}