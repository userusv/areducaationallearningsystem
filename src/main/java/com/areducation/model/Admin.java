package com.areducation.model;

public class Admin extends User {

    public Admin() {
        setRole("ADMIN");
    }

    public Admin(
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
                "ADMIN",
                status
        );
    }

    @Override
    public String getDashboardPath() {
        return "/admin/dashboard";
    }
}
