package io.pubmed.service.impl;

import io.pubmed.dto.Journal;
import io.pubmed.service.JournalService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class JournalServiceImpl implements JournalService {

    @Autowired
    private DataSource dataSource;
    
    @Override
    public double getImpactFactor(String journal_id, int year) {

        String sql = "WITH\r\n" + //
                    "    involvedArticle AS (\r\n" + //
                    "    SELECT *\r\n" + //
                    "    FROM article\r\n" + //
                    "    WHERE EXTRACT(YEAR FROM date_created) BETWEEN ? AND ?\r\n" + //
                    "        AND id IN (\r\n" + //
                    "            SELECT article_id\r\n" + //
                    "            FROM article_journal\r\n" + //
                    "            WHERE journal_id = ?\r\n" + //
                    "        )\r\n" + //
                    "),\r\n" + //
                    "    citationInYear AS (\r\n" + //
                    "    SELECT SUM(citation_count) AS citation_count\r\n" + //
                    "    FROM article_citations\r\n" + //
                    "    WHERE citation_year = ?\r\n" + //
                    "        AND article_id IN (SELECT id FROM involvedArticle)\r\n" + //
                    ")\r\n" + //
                    "SELECT\r\n" + //
                    "    CASE\r\n" + //
                    "        WHEN (SELECT citation_count FROM citationInYear) IS NULL OR NOT (SELECT EXISTS (SELECT 1 FROM involvedArticle)) THEN 0\r\n" + //
                    "        ELSE (SELECT citation_count FROM citationInYear) * 1.0 /\r\n" + //
                    "             (SELECT COUNT(*) FROM involvedArticle)\r\n" + //
                    "    END AS impact_factor;";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, year - 2);
            stmt.setInt(2, year - 1);
            stmt.setString(3, journal_id);
            stmt.setInt(4, year);
            
            ResultSet resultSet = stmt.executeQuery();
            resultSet.next();
            return resultSet.getDouble("impact_factor");
            
        } catch (SQLException e) {
            return 0;
        }
    }

    @Override
    public boolean updateJournalName(Journal journal, int year, String new_name, String new_id) {
        
        if (! journal.getTitle().equals(new_name)) {

            PreparedStatement[] stmt = new PreparedStatement[2];

            String sqlSelect = "SELECT *\r\n" + //
                                "FROM journal\r\n" + //
                                "WHERE id = ?;";

            String sqlInsert = "INSERT INTO journal (id, country, issn, title, volume, issue) VALUES (?,?,?,?,?,?);";

            String sqlUpdate = "UPDATE article_journal\r\n" + //
                                "SET journal_id = ?\r\n" + //
                                "WHERE journal_id = ?\r\n" + //
                                "    AND (SELECT EXTRACT(YEAR FROM date_created) >= ?\r\n" + //
                                "         FROM article\r\n" + //
                                "         WHERE id = article_journal.article_id);";

            try (Connection conn = dataSource.getConnection();
                PreparedStatement stmtSelect = conn.prepareStatement(sqlSelect);
                PreparedStatement stmtInsert = conn.prepareStatement(sqlInsert);
                PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate)) {

                stmtSelect.setString(1, journal.getId());
                ResultSet resultSet = stmtSelect.executeQuery();
                resultSet.next();
                
                stmtInsert.setString(1, new_id);
                stmtInsert.setString(2, resultSet.getString("country"));
                stmtInsert.setString(3, resultSet.getString("issn"));
                stmtInsert.setString(4, new_name);
                stmtInsert.setString(5, resultSet.getString("volume"));
                stmtInsert.setString(6, resultSet.getString("issue"));
                stmtInsert.executeUpdate();

                stmtUpdate.setString(1, new_id);
                stmtUpdate.setString(2, journal.getId());
                stmtUpdate.setInt(3, year);
                stmtUpdate.executeUpdate();

                return true;

            } catch (SQLException e) {
                return false;
            }
        }

        return false;
    }
    
}
