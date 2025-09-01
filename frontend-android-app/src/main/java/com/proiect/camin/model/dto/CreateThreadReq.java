package com.proiect.camin.model.dto;

public class CreateThreadReq {
    private String title;

    // Constructors
    public CreateThreadReq() {}

    public CreateThreadReq(String title) {
        this.title = title;
    }

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
}
