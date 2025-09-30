package io.pubmed.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateJournalRequest {
    private String journalId;
    private String currentName;
    private int year;
    private String newName;
    private String newId;
}