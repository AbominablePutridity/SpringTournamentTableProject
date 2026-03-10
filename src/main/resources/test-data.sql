-- Test data for Tournament Database
-- Run this script after tables are created

-- Insert users (password is 'password123' encoded with BCrypt)
INSERT INTO users (username, password, role, created_at) VALUES 
('admin', '$2a$10$WHzAQ0TmapKG8/52QepTe.3b5VrVu.uyCLvI7aEGlgc97RMLiSylG', 'ADMIN', NOW()),
('judge1', '$2a$10$WHzAQ0TmapKG8/52QepTe.3b5VrVu.uyCLvI7aEGlgc97RMLiSylG', 'JUDGE', NOW()),
('player1', '$2a$10$WHzAQ0TmapKG8/52QepTe.3b5VrVu.uyCLvI7aEGlgc97RMLiSylG', 'PLAYER', NOW()),
('player2', '$2a$10$WHzAQ0TmapKG8/52QepTe.3b5VrVu.uyCLvI7aEGlgc97RMLiSylG', 'PLAYER', NOW());

-- Insert players
INSERT INTO players (name, email, country, created_at) VALUES 
('Ivan Petrov', 'ivan@player.com', 'Russia', NOW()),
('John Smith', 'john@player.com', 'USA', NOW()),
('Carlos Garcia', 'carlos@player.com', 'Spain', NOW()),
('Hans Mueller', 'hans@player.com', 'Germany', NOW()),
('Takeshi Yamamoto', 'takeshi@player.com', 'Japan', NOW()),
('Pierre Dubois', 'pierre@player.com', 'France', NOW()),
('Marco Rossi', 'marco@player.com', 'Italy', NOW()),
('David Johnson', 'david@player.com', 'UK', NOW());

-- Insert judges
INSERT INTO judges (name, email, license_number, created_at) VALUES 
('Sergey Volkov', 'sergey@judge.com', 'JL-001', NOW()),
('Michael Brown', 'michael@judge.com', 'JL-002', NOW()),
('Robert Wilson', 'robert@judge.com', 'JL-003', NOW());

-- Insert tournaments
INSERT INTO tournaments (name, description, start_date, end_date, status, created_at) VALUES 
('Spring Championship 2026', 'Annual spring tennis tournament', '2026-03-01', '2026-03-15', 'ACTIVE', NOW()),
('Winter Cup', 'Indoor winter tournament', '2026-01-15', '2026-01-30', 'COMPLETED', NOW()),
('Summer Open', 'Open summer championship', '2026-06-01', '2026-06-20', 'ACTIVE', NOW());

-- Insert matches for Spring Championship 2026 (tournament id = 1)
INSERT INTO matches (tournament_id, player1_id, player2_id, winner_id, judge_id, match_date, score, status, created_at)
SELECT 1, 
    (SELECT id FROM players WHERE name = 'Ivan Petrov'),
    (SELECT id FROM players WHERE name = 'John Smith'),
    (SELECT id FROM players WHERE name = 'Ivan Petrov'),
    (SELECT id FROM judges WHERE name = 'Sergey Volkov'),
    TIMESTAMP '2026-03-05 10:00:00', '6-4, 6-3', 'COMPLETED', NOW();

INSERT INTO matches (tournament_id, player1_id, player2_id, winner_id, judge_id, match_date, score, status, created_at)
SELECT 1, 
    (SELECT id FROM players WHERE name = 'Carlos Garcia'),
    (SELECT id FROM players WHERE name = 'Hans Mueller'),
    (SELECT id FROM players WHERE name = 'Carlos Garcia'),
    (SELECT id FROM judges WHERE name = 'Sergey Volkov'),
    TIMESTAMP '2026-03-05 14:00:00', '7-5, 6-3', 'COMPLETED', NOW();

INSERT INTO matches (tournament_id, player1_id, player2_id, winner_id, judge_id, match_date, score, status, created_at)
SELECT 1, 
    (SELECT id FROM players WHERE name = 'Takeshi Yamamoto'),
    (SELECT id FROM players WHERE name = 'Pierre Dubois'),
    (SELECT id FROM players WHERE name = 'Takeshi Yamamoto'),
    (SELECT id FROM judges WHERE name = 'Michael Brown'),
    TIMESTAMP '2026-03-06 10:00:00', '6-4, 4-6, 6-4', 'COMPLETED', NOW();

INSERT INTO matches (tournament_id, player1_id, player2_id, winner_id, judge_id, match_date, score, status, created_at)
SELECT 1, 
    (SELECT id FROM players WHERE name = 'Marco Rossi'),
    (SELECT id FROM players WHERE name = 'David Johnson'),
    (SELECT id FROM players WHERE name = 'David Johnson'),
    (SELECT id FROM judges WHERE name = 'Michael Brown'),
    TIMESTAMP '2026-03-06 14:00:00', '4-6, 6-3, 6-4', 'COMPLETED', NOW();

INSERT INTO matches (tournament_id, player1_id, player2_id, winner_id, judge_id, match_date, score, status, created_at)
SELECT 1, 
    (SELECT id FROM players WHERE name = 'Ivan Petrov'),
    (SELECT id FROM players WHERE name = 'Carlos Garcia'),
    (SELECT id FROM players WHERE name = 'Ivan Petrov'),
    (SELECT id FROM judges WHERE name = 'Robert Wilson'),
    TIMESTAMP '2026-03-10 10:00:00', '6-3, 6-4', 'COMPLETED', NOW();

INSERT INTO matches (tournament_id, player1_id, player2_id, winner_id, judge_id, match_date, score, status, created_at)
SELECT 1, 
    (SELECT id FROM players WHERE name = 'Takeshi Yamamoto'),
    (SELECT id FROM players WHERE name = 'David Johnson'),
    (SELECT id FROM players WHERE name = 'Takeshi Yamamoto'),
    (SELECT id FROM judges WHERE name = 'Robert Wilson'),
    TIMESTAMP '2026-03-10 14:00:00', '6-2, 6-5', 'COMPLETED', NOW();

INSERT INTO matches (tournament_id, player1_id, player2_id, winner_id, judge_id, match_date, score, status, created_at)
SELECT 1, 
    (SELECT id FROM players WHERE name = 'Ivan Petrov'),
    (SELECT id FROM players WHERE name = 'Takeshi Yamamoto'),
    (SELECT id FROM players WHERE name = 'Ivan Petrov'),
    (SELECT id FROM judges WHERE name = 'Sergey Volkov'),
    TIMESTAMP '2026-03-15 12:00:00', '7-6, 6-4', 'COMPLETED', NOW();

-- Insert matches for Summer Open (tournament id = 3)
INSERT INTO matches (tournament_id, player1_id, player2_id, winner_id, judge_id, match_date, score, status, created_at)
SELECT 3, 
    (SELECT id FROM players WHERE name = 'John Smith'),
    (SELECT id FROM players WHERE name = 'Hans Mueller'),
    (SELECT id FROM players WHERE name = 'John Smith'),
    (SELECT id FROM judges WHERE name = 'Sergey Volkov'),
    TIMESTAMP '2026-06-05 10:00:00', '6-3, 6-2', 'COMPLETED', NOW();

INSERT INTO matches (tournament_id, player1_id, player2_id, winner_id, judge_id, match_date, score, status, created_at)
SELECT 3, 
    (SELECT id FROM players WHERE name = 'Pierre Dubois'),
    (SELECT id FROM players WHERE name = 'Marco Rossi'),
    (SELECT id FROM players WHERE name = 'Marco Rossi'),
    (SELECT id FROM judges WHERE name = 'Michael Brown'),
    TIMESTAMP '2026-06-05 14:00:00', '3-6, 6-3, 6-4', 'COMPLETED', NOW();

-- Note: Password is 'password123' - BCrypt hash $2a$10$N9qo8uLOickgx2ZMRZoMye.p5rLjWVxNM4n0J8Vn8l2aXvVZ1JVmG
