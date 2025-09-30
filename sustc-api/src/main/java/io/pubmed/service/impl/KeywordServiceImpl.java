package io.pubmed.service.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.pubmed.service.KeywordService;

@Service
public class KeywordServiceImpl implements KeywordService {

    @Autowired
    private DataSource dataSource;

    @Override
    public int[] getArticleCountByKeywordInPastYears(String keyword) {

        String sql = """
                select count(a.id), extract(year from a.date_created)
                from article a
                    join article_keywords ak
                        on a.id = ak.article_id
                    join keywords k on
                        ak.keyword_id = k.id
                where keyword = ? group by extract(year from a.date_created)
                order by extract(year from a.date_created) desc
                """;
        List<Integer> articleIds = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, keyword);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()){
                articleIds.add(rs.getInt(1));
            }
        } catch (SQLException e) {
            return new int[0];
        }
        return articleIds.stream().mapToInt(Integer::intValue).toArray();
    }
}
