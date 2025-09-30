package io.pubmed.service.impl;

import io.pubmed.service.GrantService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GrantServiceImpl implements GrantService {

    @Autowired
    private DataSource dataSource;

    @Override
    public int[] getCountryFundPapers(String country) {
        String sql = """
                select ag.article_id 
                from grant_info g
                join article_grants ag on g.id = ag.grant_id
                where g.country = ?
                """;
        List<Integer> articleIds = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, country);
            try (ResultSet resultSet = stmt.executeQuery()) {
                while (resultSet.next()) {
                    articleIds.add(resultSet.getInt(1));
                }
            }
        } catch (Exception e) {
            return new int[0];
        }
        return articleIds.stream().mapToInt(Integer::intValue).toArray();
    }
    
}
