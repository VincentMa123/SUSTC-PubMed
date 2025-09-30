package io.pubmed.service.impl;

import io.pubmed.model.CostumerDetail;
import io.pubmed.service.CustomerDetailService;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Service
public class CostumerDetailServiceImpl implements CustomerDetailService {

    @Autowired
    DataSource dataSource;

    @Override
    public boolean authenticate(Authentication authentication) {

        String sql = "SELECT *\n" +
                    "FROM account\n" +
                    "WHERE username = ?\n" +
                    "LIMIT 1;";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, authentication.getName());

            ResultSet resultSet = stmt.executeQuery();

            if (resultSet.next()) {
                return (BCrypt.checkpw(authentication.getCredentials().toString(), resultSet.getString("password")));
            }
            return false;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getRole(Authentication authentication) {
        String sql = "SELECT *\n" +
                "FROM account\n" +
                "WHERE username = ?\n" +
                "LIMIT 1;";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, authentication.getName());

            ResultSet resultSet = stmt.executeQuery();

            if (resultSet.next()) {
                return resultSet.getString("role");
            }
            return "USER";

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean register(CostumerDetail costumerDetail) {
        String sql = "INSERT INTO account (username, password) VALUES (?, ?);";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, costumerDetail.getUsername());
            stmt.setString(2, BCrypt.hashpw(costumerDetail.getPassword(), BCrypt.gensalt()));

            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean usernameAlreadyExist(CostumerDetail costumerDetail) {
        String sql = "SELECT LOWER(username)\n" +
                "FROM account\n" +
                "WHERE username = ?\n" +
                "LIMIT 1;";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, costumerDetail.getUsername().toLowerCase());

            ResultSet resultSet = stmt.executeQuery();

            return resultSet.next();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
