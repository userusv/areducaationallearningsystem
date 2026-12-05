package com.areducation.model;

public class Teacher extends User {

    public Teacher() {
        setRole("TEACHER");
    }

    public Teacher(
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
                "TEACHER",
                status
        );
    }

    @Override
    public String getDashboardPath() {
        return "/teacher/dashboard";
    }
}
