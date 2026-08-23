package com.meetingsummarizer.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ActionItemDto {

    private String task;

    /** null when the transcript never named who's responsible */
    private String person;

    /** null when the transcript never mentioned a deadline */
    private String deadline;

}
