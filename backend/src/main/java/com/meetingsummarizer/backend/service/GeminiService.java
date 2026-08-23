package com.meetingsummarizer.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meetingsummarizer.backend.dto.ActionItemDto;
import com.meetingsummarizer.backend.dto.MeetingAnalysis;
import com.meetingsummarizer.backend.exception.SummarizationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Talks to Google's Gemini API to turn a raw transcript into a
 * structured summary, key decisions, and action items.
 * Docs: https://ai.google.dev/gemini-api/docs/text-generation
 */
@Service
public class GeminiService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String apiUrl;

    public GeminiService(
            RestTemplate restTemplate,
            ObjectMapper objectMapper,
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.api.url}") String apiUrl
    ) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
    }

    public MeetingAnalysis analyze(String transcript) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new SummarizationException("GEMINI_API_KEY is not configured on the server.");
        }

        String rawJson = callGemini(buildPrompt(transcript));
        return parseAnalysis(rawJson);
    }

    private String buildPrompt(String transcript) {
        return """
                You are analyzing a meeting transcript. Read it carefully and return
                ONLY a single JSON object (no markdown code fences, no commentary
                before or after it) with exactly this shape:

                {
                  "summary": "A concise 2-4 sentence summary of the meeting.",
                  "keyDecisions": ["Decision one", "Decision two"],
                  "actionItems": [
                    { "task": "...", "person": "..." or null, "deadline": "..." or null }
                  ]
                }

                Rules you must follow:
                - Never invent or assume information that is not present in the transcript.
                - Only include a "person" for an action item if the transcript explicitly
                  names who is responsible. Otherwise use null.
                - Only include a "deadline" if the transcript explicitly states one.
                  Otherwise use null.
                - Only include decisions that are actually and clearly stated as agreed
                  upon in the transcript.
                - If the transcript contains no clear decisions, return an empty array
                  for "keyDecisions". If it contains no clear tasks, return an empty
                  array for "actionItems".
                - Return valid JSON only — it will be parsed programmatically.

                Meeting Transcript:
                %s
                """.formatted(transcript);
    }

    private String callGemini(String prompt) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            var partNode = objectMapper.createObjectNode().put("text", prompt);
            var contentNode = objectMapper.createObjectNode();
            contentNode.putArray("parts").add(partNode);
            var requestBody = objectMapper.createObjectNode();
            requestBody.putArray("contents").add(contentNode);

            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            String urlWithKey = apiUrl + "?key=" + apiKey;

            JsonNode response = restTemplate.postForObject(urlWithKey, request, JsonNode.class);

            if (response == null) {
                throw new SummarizationException("Gemini API returned an empty response.");
            }

            JsonNode textNode = response
                    .path("candidates").path(0)
                    .path("content").path("parts").path(0)
                    .path("text");

            if (textNode.isMissingNode() || textNode.asText().isBlank()) {
                throw new SummarizationException("Gemini API response did not contain any text.");
            }

            return textNode.asText();

        } catch (RestClientException e) {
            throw new SummarizationException("Could not reach the Gemini API: " + e.getMessage(), e);
        }
    }

    private MeetingAnalysis parseAnalysis(String rawJson) {
        String cleaned = stripMarkdownFences(rawJson);

        try {
            JsonNode root = objectMapper.readTree(cleaned);

            String summary = root.path("summary").asText("");

            List<String> keyDecisions = new ArrayList<>();
            for (JsonNode d : root.path("keyDecisions")) {
                keyDecisions.add(d.asText());
            }

            List<ActionItemDto> actionItems = new ArrayList<>();
            for (JsonNode item : root.path("actionItems")) {
                String task = item.path("task").asText(null);
                String person = item.hasNonNull("person") ? item.path("person").asText() : null;
                String deadline = item.hasNonNull("deadline") ? item.path("deadline").asText() : null;
                if (task != null && !task.isBlank()) {
                    actionItems.add(new ActionItemDto(task, person, deadline));
                }
            }

            return new MeetingAnalysis(summary, keyDecisions, actionItems);

        } catch (Exception e) {
            throw new SummarizationException(
                    "Gemini returned a response that could not be parsed as JSON.", e);
        }
    }

    /** Gemini sometimes wraps JSON in ```json ... ``` even when told not to — strip it defensively. */
    private String stripMarkdownFences(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```[a-zA-Z]*\\s*", "");
            trimmed = trimmed.replaceFirst("```\\s*$", "");
        }
        return trimmed.trim();
    }

}
