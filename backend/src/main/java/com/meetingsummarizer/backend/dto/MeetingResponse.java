package com.meetingsummarizer.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * What the frontend receives from POST /api/meetings/process,
 * GET /api/meetings, and GET /api/meetings/{id}.
 * Matches frontend/src/api/meetingShape.js exactly — keep both in sync.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeetingResponse {

    private Long id;
    private String filename;
    private String transcript;
    private String summary;
    private List<String> keyDecisions;
    private List<ActionItemDto> actionItems;
    private LocalDateTime createdAt;

}
