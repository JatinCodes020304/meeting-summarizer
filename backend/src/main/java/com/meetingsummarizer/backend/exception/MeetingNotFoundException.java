package com.meetingsummarizer.backend.exception;

public class MeetingNotFoundException extends RuntimeException {
    public MeetingNotFoundException(Long id) {
        super("No meeting found with id " + id);
    }
}
