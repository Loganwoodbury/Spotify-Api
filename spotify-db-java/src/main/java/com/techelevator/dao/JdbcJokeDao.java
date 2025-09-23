package com.techelevator.dao;

import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.List;

public class JdbcJokeDao implements JokeDao{

    private JdbcTemplate jdbcTemplate;

    public JdbcJokeDao(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public void insertJoke(int user_id, String joke) {
        String sql = "INSERT INTO joke (user_id, joke) VALUES (?,?)";
        jdbcTemplate.update(sql, user_id, joke);

    }

    @Override
    public List<String> getAllJokesByUserId(int user_id) {
        return List.of();
    }
}
