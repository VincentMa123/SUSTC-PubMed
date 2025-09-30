package io.pubmed.controller;

import io.pubmed.dto.Author;
import io.pubmed.service.AuthorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    @Autowired
    private AuthorService authorService;

    @GetMapping("/articles-citations")
    public ResponseEntity<List<Map<String, Object>>> getArticlesByAuthorSortedByCitations(
            @RequestParam(required = false) String forename,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String initials,
            @RequestParam(required = false) String collection_name){
        // Default to null if input is missing or empty
        forename = (forename == null || forename.isBlank()) ? null : forename;
        lastName = (lastName == null || lastName.isBlank()) ? null : lastName;
        initials = (initials == null || initials.isBlank()) ? null : initials;
        collection_name = (collection_name == null || collection_name.isBlank()) ? null : collection_name;
        Author author = new Author();
        author.setFore_name(forename);
        author.setLast_name(lastName);
        author.setInitials(initials);

        if (collection_name != null) {
            author.setLast_name(collection_name);
            author.setCollective_name("t");
            author.setFore_name("");
        }
        else {
            author.setCollective_name("f");
        }

        int[] articleIds = authorService.getArticlesByAuthorSortedByCitations(author);

        // Construct a response with article IDs
        List<Map<String, Object>> response = Arrays.stream(articleIds)
                .mapToObj(id -> Map.of("articleId", (Object) id))
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/most-articles-journal")
    public ResponseEntity<String> getJournalWithMostArticlesByAuthor(
            @RequestParam(required = false) String forename,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String initials,
            @RequestParam(required = false) String collection_name) {
        forename = (forename == null || forename.isBlank()) ? null : forename;
        lastName = (lastName == null || lastName.isBlank()) ? null : lastName;
        initials = (initials == null || initials.isBlank()) ? null : initials;
        collection_name = (collection_name == null || collection_name.isBlank()) ? null : collection_name;

        Author author = new Author();
        author.setFore_name(forename);
        author.setLast_name(lastName);
        author.setInitials(initials);
        author.setCollective_name(collection_name);

        if (collection_name != null) {
            author.setLast_name(collection_name);
            author.setCollective_name("t");
            author.setFore_name("");
        }
        else {
            author.setCollective_name("f");
        }

        String journal = authorService.getJournalWithMostArticlesByAuthor(author);
        return ResponseEntity.ok(journal);
    }

    @GetMapping("/link-authors")
    public ResponseEntity<Integer> getMinArticlesToLinkAuthors(
            @RequestParam(required = false) String author1Forename,
            @RequestParam(required = false) String author1LastName,
            @RequestParam(required = false) String author1Initials,
            @RequestParam(required = false) String author1CollectiveName,
            @RequestParam(required = false) String author2Forename,
            @RequestParam(required = false) String author2LastName,
            @RequestParam(required = false) String author2Initials,
            @RequestParam(required = false) String author2CollectionName,
            Model model) {
        author1Forename = (author1Forename == null || author1Forename.isBlank()) ? null : author1Forename;
        author1LastName = (author1LastName == null || author1LastName.isBlank()) ? null : author1LastName;
        author1Initials = (author1Initials == null || author1Initials.isBlank()) ? null : author1Initials;
        author1CollectiveName = (author1CollectiveName == null || author1CollectiveName.isBlank()) ? null : author1CollectiveName;
        author2Forename = (author2Forename == null || author2Forename.isBlank()) ? null : author2Forename;
        author2LastName = (author2LastName == null || author2LastName.isBlank()) ? null : author2LastName;
        author2Initials = (author2Initials == null || author2Initials.isBlank()) ? null : author2Initials;
        author2CollectionName = (author2CollectionName == null || author2CollectionName.isBlank()) ? null : author2CollectionName;
        Author authorA = new Author();
        authorA.setFore_name(author1Forename);
        authorA.setLast_name(author1LastName);
        authorA.setInitials(author1Initials);

        if (author1CollectiveName != null) {
            authorA.setLast_name(author1CollectiveName);
            authorA.setFore_name("");
            authorA.setCollective_name("t");
        }
        else {
            authorA.setCollective_name("f");
        }

        authorA.setCollective_name(author1CollectiveName);
        Author authorE = new Author();
        authorE.setFore_name(author2Forename);
        authorE.setLast_name(author2LastName);
        authorE.setInitials(author2Initials);

        if (author2CollectionName != null) {
            authorE.setLast_name(author2CollectionName);
            authorE.setFore_name("");
            authorE.setCollective_name("t");
        }
        else {
            authorE.setCollective_name("f");
        }

        try {
            int distance = authorService.getMinArticlesToLinkAuthors(authorA, authorE);
            return ResponseEntity.ok(distance);
        } catch (IllegalArgumentException e) {
            model.addAttribute("authorNameErrorMessage", "Author not found, add more detail");
        }
        return null;
    }
}
