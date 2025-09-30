package io.pubmed.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.pubmed.service.KeywordService;

@RestController
public class KeywordController {

    @Autowired
    private KeywordService keywordService;

    @GetMapping("/api/keywords/article-count")
    public int[] getArticleCountByKeyword(@RequestParam String keyword) {
        return keywordService.getArticleCountByKeywordInPastYears(keyword);
    }
}
