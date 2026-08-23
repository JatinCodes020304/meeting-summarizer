package com.meetingsummarizer.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * One row per processed meeting.
 *
 * keyDecisionsJson / actionItemsJson store their data as JSON text
 * rather than separate tables — the assignment brief explicitly says
 * to keep the schema simple, and a meeting's decisions/action items
 * are always read and written together as a unit, so a second table
 * would add joins without adding real value here.
 */
@Entity
@Table(name = "meetings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Meeting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String filename;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String transcript;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String summary;

    /** JSON array of strings, e.g. ["Deploy on AWS", "Ship by Friday"] */
    @Lob
    @Column(name = "key_decisions", columnDefinition = "TEXT")
    private String keyDecisionsJson;

    /** JSON array of {task, person, deadline} objects */
    @Lob
    @Column(name = "action_items", columnDefinition = "TEXT")
    private String actionItemsJson;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

}
