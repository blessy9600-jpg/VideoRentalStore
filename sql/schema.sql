-- Video Rental Store System : MySQL schema + sample data
-- Run:  mysql -u root -p < sql/schema.sql
-- (or open this file in MySQL Workbench and execute it)

DROP DATABASE IF EXISTS video_rental_db;
CREATE DATABASE video_rental_db;
USE video_rental_db;

CREATE TABLE store (
    store_id INT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    city     VARCHAR(60),
    phone    VARCHAR(20)
);

CREATE TABLE movie (
    movie_id         INT AUTO_INCREMENT PRIMARY KEY,
    store_id         INT NOT NULL,
    title            VARCHAR(150) NOT NULL,
    genre            VARCHAR(50),
    language         VARCHAR(30) NOT NULL DEFAULT 'English',
    release_year     INT,
    rent_per_day     DECIMAL(8,2) NOT NULL,
    total_copies     INT NOT NULL,
    available_copies INT NOT NULL,
    FOREIGN KEY (store_id) REFERENCES store(store_id)
);

CREATE TABLE member (
    member_id INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    phone     VARCHAR(20),
    email     VARCHAR(100),
    join_date DATE NOT NULL
);

CREATE TABLE rental (
    rental_id   INT AUTO_INCREMENT PRIMARY KEY,
    movie_id    INT NOT NULL,
    member_id   INT NOT NULL,
    rent_date   DATE NOT NULL,
    due_date    DATE NOT NULL,
    return_date DATE NULL,
    rent_amount DECIMAL(8,2) NOT NULL,
    status      VARCHAR(10) NOT NULL DEFAULT 'ISSUED',   -- ISSUED / RETURNED
    FOREIGN KEY (movie_id)  REFERENCES movie(movie_id),
    FOREIGN KEY (member_id) REFERENCES member(member_id)
);

CREATE TABLE fine (
    fine_id   INT AUTO_INCREMENT PRIMARY KEY,
    rental_id INT NOT NULL,
    member_id INT NOT NULL,
    days_late INT NOT NULL,
    amount    DECIMAL(8,2) NOT NULL,
    paid      BOOLEAN NOT NULL DEFAULT FALSE,
    fine_date DATE NOT NULL,
    FOREIGN KEY (rental_id) REFERENCES rental(rental_id),
    FOREIGN KEY (member_id) REFERENCES member(member_id)
);

-- Small key/value table (holds the demo clock offset used by the website's "+1 day" buttons)
CREATE TABLE app_setting (
    name  VARCHAR(50) PRIMARY KEY,
    value VARCHAR(100) NOT NULL
);

-- Sample data is loaded automatically by the desktop app the first time it starts
-- (and again whenever you press "Reset sample data" in Settings).
