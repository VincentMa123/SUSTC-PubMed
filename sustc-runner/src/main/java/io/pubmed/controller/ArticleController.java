package io.pubmed.controller;

import io.pubmed.dto.Article;
import io.pubmed.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @GetMapping("/citations")
    public int getCitationsByYear(@RequestParam("articleId") int id, @RequestParam int year) {
        return articleService.getArticleCitationsByYear(id, year);
    }
    @PostMapping("/add-and-update-if")
    public ResponseEntity<Double> addArticleAndUpdateIF(@RequestBody Article article) {
        double impactFactor = articleService.addArticleAndUpdateIF(article);
        return ResponseEntity.ok(impactFactor);
    }
}

