package com.meetingsummarizer.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.meetingsummarizer.backend.exception.TranscriptionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Talks to Deepgram's speech-to-text API.
 * Docs: https://developers.deepgram.com/reference/speech-to-text-api/listen
 *
 * Chosen over OpenAI Whisper's hosted API because Deepgram gives new
 * accounts free credit with no credit card required — the assignment
 * brief lists ASR provider as an open choice ("Google, Azure, OpenAI
 * Whisper, etc."), so this is a like-for-like swap of the same role
 * in the pipeline.
 */
@Service
public class DeepgramService {

    private final RestTemplate restTemplate;
    private final String apiKey;
    private final String apiUrl;
    private final String model;

    public DeepgramService(
            RestTemplate restTemplate,
            @Value("${deepgram.api.key}") String apiKey,
            @Value("${deepgram.api.url}") String apiUrl,
            @Value("${deepgram.api.model}") String model
    ) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.model = model;
    }

    public String transcribe(MultipartFile audioFile) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new TranscriptionException(
                    "DEEPGRAM_API_KEY is not configured on the server.");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.AUTHORIZATION, "Token " + apiKey);
            headers.setContentType(resolveAudioContentType(audioFile));

            HttpEntity<byte[]> request = new HttpEntity<>(audioFile.getBytes(), headers);

            String url = apiUrl + "?model=" + model + "&smart_format=true";
            JsonNode response = restTemplate.postForObject(url, request, JsonNode.class);

            if (response == null) {
                throw new TranscriptionException("Deepgram API returned an empty response.");
            }

            JsonNode transcriptNode = response
                    .path("results").path("channels").path(0)
                    .path("alternatives").path(0).path("transcript");

            if (transcriptNode.isMissingNode()) {
                throw new TranscriptionException("Deepgram API returned an unexpected response shape.");
            }

            return transcriptNode.asText();

        } catch (IOException e) {
            throw new TranscriptionException("Could not read the uploaded audio file.", e);
        } catch (RestClientException e) {
            throw new TranscriptionException("Could not reach the Deepgram API: " + e.getMessage(), e);
        }
    }

    private MediaType resolveAudioContentType(MultipartFile audioFile) {
        String contentType = audioFile.getContentType();
        if (contentType != null && !contentType.isBlank()) {
            try {
                return MediaType.parseMediaType(contentType);
            } catch (Exception ignored) {
                // fall through to default below
            }
        }
        return MediaType.valueOf("audio/mpeg");
    }

}
