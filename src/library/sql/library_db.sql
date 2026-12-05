-- Library System database
-- Creates library_db with all tables and fills them with sample data.
-- Run in MySQL Workbench (Execute) or: mysql -u root -p < sql/library_db.sql
-- Warning: running it again deletes all existing data in these tables.

CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- loans is dropped first because it references books and members
DROP TABLE IF EXISTS loans;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS members;

CREATE TABLE books (
    book_id   INT PRIMARY KEY AUTO_INCREMENT,
    type      VARCHAR(10)  NOT NULL DEFAULT 'BOOK',
    title     VARCHAR(100) NOT NULL,
    author    VARCHAR(60)  NOT NULL,
    year      INT,
    available BOOLEAN DEFAULT TRUE
);

CREATE TABLE members (
    member_id INT PRIMARY KEY AUTO_INCREMENT,
    name      VARCHAR(60) NOT NULL,
    email     VARCHAR(60)
);

CREATE TABLE loans (
    loan_id     INT PRIMARY KEY AUTO_INCREMENT,
    book_id     INT  NOT NULL,
    member_id   INT  NOT NULL,
    loan_date   DATE NOT NULL,
    due_date    DATE NOT NULL,
    return_date DATE,
    FOREIGN KEY (book_id)   REFERENCES books(book_id),
    FOREIGN KEY (member_id) REFERENCES members(member_id)
);

-- Sample data

INSERT INTO books (type, title, author, year, available) VALUES
    ('BOOK',     'Clean Code',                     'Robert C. Martin',    2008, FALSE),
    ('BOOK',     'Effective Java',                 'Joshua Bloch',        2018, FALSE),
    ('BOOK',     'Head First Java',                'Kathy Sierra',        2005, TRUE),
    ('BOOK',     'The Pragmatic Programmer',       'Andrew Hunt',         2019, TRUE),
    ('BOOK',     'Design Patterns',                'Erich Gamma',         1994, TRUE),
    ('BOOK',     'Introduction to Algorithms',     'Thomas H. Cormen',    2009, TRUE),
    ('MAGAZINE', 'National Geographic',            'National Geographic', 2025, FALSE),
    ('MAGAZINE', 'Scientific American',            'Springer Nature',     2025, TRUE),
    ('MAGAZINE', 'Wired',                          'Conde Nast',          2026, TRUE);

INSERT INTO members (name, email) VALUES
    ('Aziza Karimova',   'aziza.k@mail.uz'),
    ('Timur Rakhimov',   'timur.r@mail.uz'),
    ('Dilnoza Yusupova', 'dilnoza.y@mail.uz'),
    ('Sardor Aliev',     'sardor.a@mail.uz');

-- Dates are relative to today so the demo always shows
-- one active loan, one overdue loan and returned loans.
INSERT INTO loans (book_id, member_id, loan_date, due_date, return_date) VALUES
    -- active: Clean Code, due in 10 days
    (1, 1, CURDATE() - INTERVAL 4 DAY,  CURDATE() + INTERVAL 10 DAY, NULL),
    -- overdue: Effective Java, 6 days late
    (2, 2, CURDATE() - INTERVAL 20 DAY, CURDATE() - INTERVAL 6 DAY,  NULL),
    -- active: National Geographic (magazine, 7 days)
    (7, 3, CURDATE() - INTERVAL 2 DAY,  CURDATE() + INTERVAL 5 DAY,  NULL),
    -- returned on time
    (3, 4, CURDATE() - INTERVAL 30 DAY, CURDATE() - INTERVAL 16 DAY, CURDATE() - INTERVAL 18 DAY),
    -- returned late
    (5, 1, CURDATE() - INTERVAL 40 DAY, CURDATE() - INTERVAL 26 DAY, CURDATE() - INTERVAL 23 DAY),
    -- older returned loans, so the statistics have some history
    (1, 3, CURDATE() - INTERVAL 70 DAY, CURDATE() - INTERVAL 56 DAY, CURDATE() - INTERVAL 58 DAY),
    (1, 4, CURDATE() - INTERVAL 50 DAY, CURDATE() - INTERVAL 36 DAY, CURDATE() - INTERVAL 37 DAY),
    (2, 1, CURDATE() - INTERVAL 60 DAY, CURDATE() - INTERVAL 46 DAY, CURDATE() - INTERVAL 47 DAY),
    (7, 2, CURDATE() - INTERVAL 25 DAY, CURDATE() - INTERVAL 18 DAY, CURDATE() - INTERVAL 15 DAY);
