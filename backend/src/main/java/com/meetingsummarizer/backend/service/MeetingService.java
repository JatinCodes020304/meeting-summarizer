package com.meetingsummarizer.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meetingsummarizer.backend.dto.ActionItemDto;
import com.meetingsummarizer.backend.dto.MeetingAnalysis;
import com.meetingsummarizer.backend.dto.MeetingResponse;
import com.meetingsummarizer.backend.exception.EmptyTranscriptException;
import com.meetingsummarizer.backend.exception.MeetingNotFoundException;
import com.meetingsummarizer.backend.model.Meeting;
import com.meetingsummarizer.backend.repository.MeetingRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;

@Service
public class MeetingService {

    private final DeepgramService deepgramService;
    private final GeminiService geminiService;
    private final MeetingRepository meetingRepository;
    private final ObjectMapper objectMapper;

    public MeetingService(
            DeepgramService deepgramService,
            GeminiService geminiService,
            MeetingRepository meetingRepository,
            ObjectMapper objectMapper
    ) {
        this.deepgramService = deepgramService;
        this.geminiService = geminiService;
        this.meetingRepository = meetingRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Full pipeline: audio -> Whisper -> transcript -> Gemini ->
     * summary/decisions/action items -> saved row -> response.
     */
    public MeetingResponse processMeeting(MultipartFile audioFile) {
        if (audioFile == null || audioFile.isEmpty()) {
            throw new IllegalArgumentException("Please choose an audio file before uploading.");
        }

        String transcript = deepgramService.transcribe(audioFile);

        if (transcript == null || transcript.isBlank()) {
            throw new EmptyTranscriptException(
                    "Transcription came back empty. Please try a clearer recording.");
        }

        MeetingAnalysis analysis = geminiService.analyze(transcript);

        Meeting meeting = Meeting.builder()
                .filename(audioFile.getOriginalFilename())
                .transcript(transcript)
                .summary(analysis.getSummary())
                .keyDecisionsJson(toJson(analysis.getKeyDecisions()))
                .actionItemsJson(toJson(analysis.getActionItems()))
                .build();

        Meeting saved = meetingRepository.save(meeting);

        return toResponse(saved);
    }

    public List<MeetingResponse> listMeetings() {
        return meetingRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public MeetingResponse getMeeting(Long id) {
        Meeting meeting = meetingRepository.findById(id)
                .orElseThrow(() -> new MeetingNotFoundException(id));
        return toResponse(meeting);
    }

    private MeetingResponse toResponse(Meeting meeting) {
        return MeetingResponse.builder()
                .id(meeting.getId())
                .filename(meeting.getFilename())
                .transcript(meeting.getTranscript())
                .summary(meeting.getSummary())
                .keyDecisions(fromJsonList(meeting.getKeyDecisionsJson(), String.class))
                .actionItems(fromJsonList(meeting.getActionItemsJson(), ActionItemDto.class))
                .createdAt(meeting.getCreatedAt())
                .build();
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize meeting analysis result.", e);
        }
    }

    private <T> List<T> fromJsonList(String json, Class<T> elementType) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            var collectionType = objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, elementType);
            return objectMapper.readValue(json, collectionType);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

}
