package com.helpdesk.tracker.domain;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String what, long id) {
        super(what + " " + id + " was not found.");
    }
}
