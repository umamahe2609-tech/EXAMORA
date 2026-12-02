package com.exam.onlineexam.service;

public class AdminDetails {

    private Long id;
    private String name;
    private String email;

    public AdminDetails() {
    }

    public AdminDetails(
            Long id,
            String name,
            String email) {

        this.id = id;
        this.name = name;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
