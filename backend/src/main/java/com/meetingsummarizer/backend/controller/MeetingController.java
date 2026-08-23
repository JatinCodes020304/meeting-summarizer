package com.meetingsummarizer.backend.controller;

import com.meetingsummarizer.backend.dto.MeetingResponse;
import com.meetingsummarizer.backend.service.MeetingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/meetings")
public class MeetingController {

    private final MeetingService meetingService;

    public MeetingController(MeetingService meetingService) {
        this.meetingService = meetingService;
    }

    /**
     * Uploads meeting audio, runs it through the full pipeline
     * (Whisper -> Gemini -> save), and returns the processed result.
     */
    @PostMapping(value = "/process", consumes = "multipart/form-data")
    public ResponseEntity<MeetingResponse> process(@RequestParam("audio") MultipartFile audio) {
        MeetingResponse result = meetingService.processMeeting(audio);
        return ResponseEntity.ok(result);
    }

    /** Returns every previously processed meeting, most recent first. */
    @GetMapping
    public ResponseEntity<List<MeetingResponse>> list() {
        return ResponseEntity.ok(meetingService.listMeetings());
    }

    /** Returns one meeting's full detail (transcript, summary, decisions, action items). */
    @GetMapping("/{id}")
    public ResponseEntity<MeetingResponse> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(meetingService.getMeeting(id));
    }

}
