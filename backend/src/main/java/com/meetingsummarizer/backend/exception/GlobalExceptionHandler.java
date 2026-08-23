package com.meetingsummarizer.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

import java.util.Map;

/**
 * Catches every exception thrown anywhere in the app and turns it into
 * a consistent { "message": "..." } JSON body, which is exactly what
 * frontend/src/App.jsx's resolveErrorMessage() reads.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadInput(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleTooLarge(MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(Map.of("message", "The audio file is too large. Please upload a smaller file."));
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<Map<String, String>> handleMultipartError(MultipartException ex) {
        return ResponseEntity.badRequest()
                .body(Map.of("message", "No audio file was received. Please choose a file and try again."));
    }

    @ExceptionHandler(EmptyTranscriptException.class)
    public ResponseEntity<Map<String, String>> handleEmptyTranscript(EmptyTranscriptException ex) {
        return ResponseEntity.unprocessableEntity().body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(TranscriptionException.class)
    public ResponseEntity<Map<String, String>> handleTranscriptionFailure(TranscriptionException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("message", "Transcription failed: " + ex.getMessage()));
    }

    @ExceptionHandler(SummarizationException.class)
    public ResponseEntity<Map<String, String>> handleSummarizationFailure(SummarizationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("message", "Summary generation failed: " + ex.getMessage()));
    }

    @ExceptionHandler(MeetingNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(MeetingNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Something went wrong while processing the meeting. Please try again."));
    }

}
