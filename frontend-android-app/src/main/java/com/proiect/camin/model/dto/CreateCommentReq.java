package com.proiect.camin.model.dto;

public class CreateCommentReq {
    private String message;

    public CreateCommentReq() {}

    public CreateCommentReq(String message) {
        this.message = message;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
