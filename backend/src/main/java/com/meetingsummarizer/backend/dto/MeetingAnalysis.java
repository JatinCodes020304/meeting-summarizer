package com.meetingsummarizer.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Parsed result of the Gemini analysis call. Internal to the service
 * layer — turned into a MeetingResponse (and persisted) afterwards.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MeetingAnalysis {

    private String summary;
    private List<String> keyDecisions;
    private List<ActionItemDto> actionItems;

}
