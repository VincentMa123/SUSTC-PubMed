package io.pubmed.controller;

import io.pubmed.service.GrantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grants")
public class GrantController {

    @Autowired
    private GrantService grantService;

    @GetMapping("/funded-papers")
    public ResponseEntity<int[]> getCountryFundPapers(@RequestParam String country) {
        try {
            int[] articleIds = grantService.getCountryFundPapers(country);
            return ResponseEntity.ok(articleIds);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }
}
