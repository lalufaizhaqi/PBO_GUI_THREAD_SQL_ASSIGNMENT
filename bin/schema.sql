CREATE DATABASE IF NOT EXISTS db_film;
USE db_film;

CREATE TABLE IF NOT EXISTS film (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    judul       VARCHAR(150) NOT NULL,
    sutradara   VARCHAR(100) NOT NULL,
    genre       VARCHAR(50)  NOT NULL,
    tahun_rilis INT          NOT NULL,
    rating      DECIMAL(3,1) NOT NULL DEFAULT 0.0
);

INSERT INTO film (judul, sutradara, genre, tahun_rilis, rating) VALUES
('Inception', 'Christopher Nolan', 'Sci-Fi', 2010, 8.8),
('Parasite', 'Bong Joon-ho', 'Thriller', 2019, 8.5),
('The Godfather', 'Francis Ford Coppola', 'Crime', 1972, 9.2),
('Spirited Away', 'Hayao Miyazaki', 'Animation', 2001, 8.6);