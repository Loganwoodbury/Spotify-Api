DROP TABLE IF EXISTS artist_users, artist, joke, users;

CREATE TABLE users (
  id serial PRIMARY KEY,
  username varchar(255) NOT NULL UNIQUE,     -- Username
  password varchar(32) NOT NULL,      -- Password (hashed, not plain-text)
  salt varchar(256) NOT NULL		  -- Password Salt
);

CREATE TABLE joke (
    joke_id serial PRIMARY KEY,
    joke varchar(1028) NOT NULL,
    user_id int NOT NULL,

    CONSTRAINT fk_users FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE artist (
    artist_id serial PRIMARY KEY,
    artist_name varchar(100),
    followers int,
    artist_spotify_id varchar(256) NOT NULL UNIQUE
);

--many to many relationship between the artist table and the users table
--need a join table
CREATE TABLE artist_users (
    user_id int,
    artist_spotify_id varchar(256),

    CONSTRAINT PK_users_artist PRIMARY KEY (user_id, artist_spotify_id),
    CONSTRAINT fk_users FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_artist_id FOREIGN KEY (artist_spotify_id) REFERENCES artist(artist_spotify_id)

)