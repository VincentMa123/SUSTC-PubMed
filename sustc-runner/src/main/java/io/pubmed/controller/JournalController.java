package io.pubmed.controller;

import io.pubmed.dto.Journal;
import io.pubmed.model.UpdateJournalRequest;
import io.pubmed.service.JournalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/journal")
public class JournalController {

    @Autowired
    private JournalService journalService;

    @GetMapping("/impact-factor")
    public double getImpactFactor(@RequestParam String journalId, @RequestParam int year) {
        return journalService.getImpactFactor(journalId, year);
    }

    @PostMapping("/update-name")
    public boolean updateJournalName(@RequestBody UpdateJournalRequest request) {
        Journal journal = new Journal();
        journal.setId(request.getJournalId());
        journal.setTitle(request.getCurrentName());
        return journalService.updateJournalName(journal, request.getYear(), request.getNewName(), request.getNewId());
    }
}

//class UpdateJournalRequest {
//    private String journalId;
//    private String currentName;
//    private int year;
//    private String newName;
//    private String newId;
//
//    public String getJournalId() {
//        return journalId;
//    }
//
//    public void setJournalId(String journalId) {
//        this.journalId = journalId;
//    }
//
//    public String getCurrentName() {
//        return currentName;
//    }
//
//    public void setCurrentName(String currentName) {
//        this.currentName = currentName;
//    }
//
//    public int getYear() {
//        return year;
//    }
//
//    public void setYear(int year) {
//        this.year = year;
//    }
//
//    public String getNewName() {
//        return newName;
//    }
//
//    public void setNewName(String newName) {
//        this.newName = newName;
//    }
//
//    public String getNewId() {
//        return newId;
//    }
//
//    public void setNewId(String newId) {
//        this.newId = newId;
//    }
//    // Getters and Setters
//}
