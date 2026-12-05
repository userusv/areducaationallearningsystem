package com.areducation.model;

public class Student extends User {

    public Student() {
        setRole("STUDENT");
    }

    public Student(
            int userId,
            String name,
            String email,
            String password,
            String status) {

        super(
                userId,
                name,
                email,
                password,
                "STUDENT",
                status
        );
    }

    @Override
    public String getDashboardPath() {
        return "/student/dashboard";
    }
}
