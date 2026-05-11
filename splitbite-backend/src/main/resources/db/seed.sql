USE splitbite_db;

INSERT INTO `user` (username, password_hash, nickname, role, enabled)
VALUES
  ('user', '$2b$10$EICEvSf5hD3SSbyfekf1..9ja2YaLlWW5DvenisFuRh.qe.q5sKyK', 'User', 'USER', 1),
  ('admin', '$2b$10$EICEvSf5hD3SSbyfekf1..9ja2YaLlWW5DvenisFuRh.qe.q5sKyK', 'Admin', 'ADMIN', 1)
ON DUPLICATE KEY UPDATE
  password_hash = VALUES(password_hash),
  nickname = VALUES(nickname),
  role = VALUES(role),
  enabled = VALUES(enabled);
