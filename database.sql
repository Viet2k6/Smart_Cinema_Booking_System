DROP DATABASE IF EXISTS smart_cinema_system;
CREATE DATABASE smart_cinema_system;
USE smart_cinema_system;

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(150) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(150),
    email VARCHAR(150) UNIQUE,
    phone VARCHAR(20),
    role ENUM('ADMIN', 'STAFF', 'CUSTOMER') NOT NULL,
    status TINYINT(1) DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP, 
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP 
);

CREATE TABLE genres (
    genre_id INT PRIMARY KEY AUTO_INCREMENT,
    genre_name VARCHAR(255) NOT NULL
);

CREATE TABLE movies (
    movie_id INT PRIMARY KEY AUTO_INCREMENT,
    movie_title VARCHAR(255) NOT NULL,
    duration INT NOT NULL, 
    description TEXT,
    poster_url VARCHAR(255),
    trailer_url VARCHAR(255),
    released_date DATE,
    status VARCHAR(50) 
);

CREATE TABLE movie_genres (
    movie_id INT,
    genre_id INT,
    PRIMARY KEY (movie_id, genre_id),
    FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE,
    FOREIGN KEY (genre_id) REFERENCES genres(genre_id) ON DELETE CASCADE
);

CREATE TABLE rooms (
    room_id INT PRIMARY KEY AUTO_INCREMENT,
    room_name VARCHAR(150) NOT NULL,
    total_seat INT NOT NULL
);

CREATE TABLE seats (
    seat_id INT PRIMARY KEY AUTO_INCREMENT,
    seat_name VARCHAR(200) NOT NULL,
    room_id INT,
    seat_level ENUM('NORMAL', 'VIP') DEFAULT 'NORMAL',
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE
);

CREATE TABLE show_times (
    show_id INT PRIMARY KEY AUTO_INCREMENT,
    movie_id INT,
    room_id INT,
    start_at DATETIME NOT NULL,
    ended_at DATETIME NOT NULL,
    base_price DECIMAL(10,2) NOT NULL, 
    FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE
);

CREATE TABLE bookings (
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    total_amount DECIMAL(10,2),
    status ENUM('PENDING', 'CONFIRMED', 'CANCELLED'),
    booked_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE tickets (
    ticket_id INT PRIMARY KEY AUTO_INCREMENT,
    booking_id INT,
    show_id INT,
    seat_id INT,
    ticket_price DECIMAL(10,2),
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
    FOREIGN KEY (show_id) REFERENCES show_times(show_id) ON DELETE CASCADE,
    FOREIGN KEY (seat_id) REFERENCES seats(seat_id) ON DELETE CASCADE,
    UNIQUE(show_id, seat_id) 
);

INSERT INTO genres (genre_name) VALUES
('Hành động'), ('Hài hước'), ('Kinh dị'), ('Tình cảm'), ('Khoa học viễn tưởng');

INSERT INTO rooms (room_name, total_seat) VALUES 
('Phòng chiếu 1 (2D)', 100),
('Phòng chiếu 2 (3D)', 100);
