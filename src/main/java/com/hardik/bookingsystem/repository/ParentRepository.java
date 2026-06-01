package com.hardik.bookingsystem.repository;

import com.hardik.bookingsystem.entity.Parent;

import jakarta.persistence.LockModeType;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface ParentRepository extends JpaRepository<Parent, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Parent> findWithLockById(Long id);
}