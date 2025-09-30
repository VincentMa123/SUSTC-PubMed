package io.pubmed.service.impl;

import io.pubmed.dto.Article;
import io.pubmed.service.ArticleService;
import io.pubmed.service.JournalService;

import java.util.Calendar;
import java.util.List;
import java.util.ArrayList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;
import java.sql.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JournalService journalService;

    @Override
    public int getArticleCitationsByYear(int id, int year) {

         String sql = "SELECT citation_count\n" +
                      "FROM article_citations\n" +
                      "WHERE citation_year = ? AND article_id = ?;";


        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, year);
            stmt.setInt(2, id);
            
            ResultSet resultSet = stmt.executeQuery();
            resultSet.next();
            return resultSet.getInt("citation_count");
            
        } catch (SQLException e) {
            return 0;
        }
    }

    @Override
    public double addArticleAndUpdateIF(Article article) {

        PreparedStatement[] stmt = new PreparedStatement[8];

        try (Connection conn = dataSource.getConnection()) {

            stmt[0] = conn.prepareStatement("insert into article(id,title,pub_model,date_created,date_completed)"
                    + " values(?,?,?,?,?)");
            stmt[1] = conn.prepareStatement("insert into journal(id,country,issn,title,volume,issue)"
                    + " values(?,?,?,?,?,?)");
            stmt[2] = conn.prepareStatement("insert into article_journal(journal_id,article_id)"
                    + " values(?,?)");
            stmt[3] = conn.prepareStatement("insert into article_references(article_id,reference_id)"
                    + " values(?,?)");
            stmt[4] = conn.prepareStatement("DELETE FROM article WHERE id = ?");
            stmt[5] = conn.prepareStatement("DELETE FROM journal WHERE id = ?");
            
            //Insert Article            
            stmt[0].setInt(1, article.getId());
            stmt[0].setString(2, article.getTitle());
            stmt[0].setString(3, article.getPub_model());
            stmt[0].setDate(4, new java.sql.Date(article.getCreated().getTime()));
            stmt[0].setDate(5, new java.sql.Date(article.getCompleted().getTime()));
            stmt[0].executeUpdate();
            
            //Insert Journal if hasn't existed yet
            boolean journalIsNew = ! journalAlreadyExist(article.getJournal().getId(), conn);
            if (journalIsNew) {
                stmt[1].setString(1, article.getJournal().getId());
                stmt[1].setString(2, article.getJournal().getCountry());
                stmt[1].setString(3, article.getJournal().getIssn());
                stmt[1].setString(4, article.getJournal().getTitle());
                stmt[1].setString(5, article.getJournal().getIssue().getVolume());
                stmt[1].setString(6, article.getJournal().getIssue().getIssue());
                stmt[1].executeUpdate();
            }
            
            //Insert Article_Journal
            stmt[2].setString(1, article.getJournal().getId());
            stmt[2].setInt(2, article.getId());
            stmt[2].executeUpdate();
            
            //Insert Article_References if exist
            if (article.getReferences() != null) {
                
                stmt[3].setInt(1, article.getId());
                
                for (String reference_id : article.getReferences()) {
                    stmt[3].setInt(2, Integer.parseInt(reference_id));
                    stmt[3].addBatch();
                }
                stmt[3].executeBatch();
            }
            
            //Get Impact Factor
            Calendar created = Calendar.getInstance();
            created.setTime(article.getCreated());
            double impactFactor = journalService.getImpactFactor(article.getJournal().getId(), created.get(Calendar.YEAR) + 1);

            //Article_Journal is ON DELETE CASCADE
            
            //Article_References is ON DELETE CASCADE
            
            //Delete Article
            stmt[4].setInt(1, article.getId());
            stmt[4].executeUpdate();
            
            //Delete Journal if its a new Journal
            if (journalIsNew) {
                stmt[5].setString(1, article.getJournal().getId());
                stmt[5].executeUpdate();
            }
            
            return impactFactor;
            
        } catch (SQLException e) {
            return 0;
        }
    }

    static boolean journalAlreadyExist(String journal_id, Connection conn) {

        String sql = "SELECT * FROM journal WHERE id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, journal_id);
            
            ResultSet resultSet = stmt.executeQuery();
            return resultSet.next();
            
        } catch (SQLException e) {
            return false;
        }
    }
}
