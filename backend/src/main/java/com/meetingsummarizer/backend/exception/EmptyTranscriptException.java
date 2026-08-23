package com.meetingsummarizer.backend.exception;

public class EmptyTranscriptException extends RuntimeException {
    public EmptyTranscriptException(String message) {
        super(message);
    }
}
