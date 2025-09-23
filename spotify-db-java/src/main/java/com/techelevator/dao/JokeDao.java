package com.techelevator.dao;

import java.util.List;

public interface JokeDao {

    void insertJoke(int user_id, String joke);

    List<String> getAllJokesByUserId(int user_id);
}
