package io.pubmed.service.impl;

import io.pubmed.dto.Author;
import io.pubmed.service.AuthorService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthorServiceImpl implements AuthorService {

    @Autowired
    private DataSource dataSource;

    @Override
    public int[] getArticlesByAuthorSortedByCitations(Author author) {
        int authorId = getAuthorId(author);
        if (authorId == 0) {
            return new int[0];
        }

        String sql = """
                SELECT aa.article_id, COALESCE(COUNT(ar.article_id), 0) AS citation_count
                FROM article_authors aa
                LEFT JOIN article_references ar ON aa.article_id = ar.reference_id
                WHERE author_id = ?
                GROUP BY aa.article_id
                ORDER BY citation_count DESC;
                """;

        List<Integer> articleIds = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)){
            stmt.setInt(1, authorId);
            try (ResultSet resultSet = stmt.executeQuery()){
                while(resultSet.next()){
                    articleIds.add(resultSet.getInt(1));
                }
            }

        } catch (SQLException e) {
            return new int[0];
        }
        return articleIds.stream().mapToInt(Integer::intValue).toArray();
    }

    @Override
    public String getJournalWithMostArticlesByAuthor(Author author) {
        int authorId = getAuthorId(author);
        if (authorId == 0) {
            return "";
        }

        String sql = """
                select j.title
                   from Journal j
                   join article_journal aj on j.id = aj.journal_id
                   join article_authors aa on aj.article_id = aa.article_id
                   where aa.author_id = ?
                   group by  j.title
                   order by count(aj.article_id) desc
                   limit 1
                """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, authorId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString(1);
            }
            else {
                return "";
            }
        } catch (SQLException e) {
            return "";
        }
    }

    @Override
    public int getMinArticlesToLinkAuthors(Author A, Author E) {
        Integer authorIdA = getAuthorId(A);
        Integer authorIdE = getAuthorId(E);

        String sqlGetArticleId = "SELECT article_id\n" +
                                "FROM article_authors\n" +
                                "WHERE author_id = ?;";

        String sqlGetReference = "SELECT reference_id\n" +
                                "FROM article_references\n" +
                                "WHERE article_id IN (";

        HashSet<Integer> visited = new HashSet<>();
        HashSet<Integer> Earticles = new HashSet<>();
        Queue<Integer> AQueue = new LinkedList<>();
        ResultSet resultSet;
        int index, id, depth;

        try (Connection conn = dataSource.getConnection()) {

            PreparedStatement stmtGetArticle = conn.prepareStatement(sqlGetArticleId);
            //Get A's Articles
            stmtGetArticle.setInt(1, authorIdA);
            resultSet = stmtGetArticle.executeQuery();
            while (resultSet.next()) {
                id = resultSet.getInt("article_id");

                if (! visited.contains(id)) {
                    AQueue.offer(id); //For BFS initial Queue
                    visited.add(id);
                }
            }

            //Get E's Articles
            stmtGetArticle.setInt(1, authorIdE);
            resultSet = stmtGetArticle.executeQuery();
            while (resultSet.next()) {
                id = resultSet.getInt("article_id");
                Earticles.add(id);

                if (! visited.contains(id)) {
                    visited.add(id);
                }
                else {
                    return 1;
                }
            }

            //BFS
            depth = 2;
            while (! AQueue.isEmpty()) {

                //Get A's References
                index = 1;
                String placeholders = String.join(", ", "?".repeat(AQueue.size()).split("")) + ");";

                     PreparedStatement stmtGetReference = conn.prepareStatement(sqlGetReference + placeholders);

                    stmtGetReference.clearParameters();
                    while (!AQueue.isEmpty()) {
                        stmtGetReference.setInt(index, AQueue.poll());
                        index++;
                    }
                    resultSet = stmtGetReference.executeQuery();
                    while (resultSet.next()) {
                        id = resultSet.getInt("reference_id");

                        if (Earticles.contains(id)) {
                            return depth;
                        }

                        if (!visited.contains(id)) {
                            AQueue.offer(id);
                            visited.add(id);
                        }
                    }
                    depth++;

            }
        } catch (SQLException e) {
            return -1;
        }

        return -1; // No connection found
    }
    
    // Helper method to fetch author_id
    private Integer getAuthorId(Author author) {

        String sql;

        if (author.getFore_name() != null) {
            sql = "SELECT author_id\n" +
                    "FROM authors\n" +
                    "WHERE fore_name = ? AND last_name = ?";


            if (author.getInitials() != null) {
                sql += "\n  AND initials = ?;";
            }
            else {
                sql += ";";
            }
        }
        else {
            sql = "SELECT author_id\n" +
                    "FROM authors\n" +
                    "WHERE last_name = ?";

            if (author.getInitials() != null) {
                sql += "\n AND initials = ?;";
            }
            else {
                sql += ";";
            }
        }

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            //Fore_Name
            if (author.getFore_name() != null) {
                stmt.setString(1, author.getFore_name());
                stmt.setString(2, author.getLast_name());

                if (author.getInitials() != null) {
                    stmt.setString(3, author.getInitials());
                }
            }
            else {
                stmt.setString(1, author.getLast_name());

                if (author.getInitials() != null) {
                    stmt.setString(3, author.getInitials());
                }
            }

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("author_id");
            }
            else {
                return -1; //Author Not Found
            }

        } catch (SQLException e) {
            return -1;
        }
    }
}
