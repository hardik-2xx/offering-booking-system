package com.hardik.bookingsystem.config;

import com.hardik.bookingsystem.entity.Course;
import com.hardik.bookingsystem.entity.Parent;
import com.hardik.bookingsystem.entity.Teacher;
import com.hardik.bookingsystem.repository.CourseRepository;
import com.hardik.bookingsystem.repository.ParentRepository;
import com.hardik.bookingsystem.repository.TeacherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final TeacherRepository teacherRepository;
    private final ParentRepository parentRepository;
    private final CourseRepository courseRepository;

    @Override
    public void run(String... args) {

        if (teacherRepository.count() == 0) {
            teacherRepository.save(
                Teacher.builder()
                .name("John Smith")
                .timezone("Asia/Kolkata")
                .build()
            );

            teacherRepository.save(
                Teacher.builder()
                .name("Sarah Wilson")
                .timezone("Europe/London")
                .build()
            );
        }

        if (parentRepository.count() == 0) {
            parentRepository.save(
                Parent.builder()
                .name("Alice Johnson")
                .timezone("America/New_York")
                .build()
            );

            parentRepository.save(
                Parent.builder()
                .name("Bob Lee")
                .timezone("Asia/Singapore")
                .build()
            );
        }

        if (courseRepository.count() == 0) {
            courseRepository.save(
                Course.builder()
                .name("Python Coding")
                .description("Learn Python fundamentals")
                .build()
            );

            courseRepository.save(
                Course.builder()
                .name("Public Speaking")
                .description("Improve communication skills")
                .build()
            );
        }
    }
}