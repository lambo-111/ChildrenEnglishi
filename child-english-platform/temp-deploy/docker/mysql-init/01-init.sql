CREATE DATABASE IF NOT EXISTS child_english_stat DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE child_english_stat;

CREATE TABLE IF NOT EXISTS stat_user (
  user_id BIGINT NOT NULL,
  user_name VARCHAR(30) NOT NULL,
  nick_name VARCHAR(30) NOT NULL,
  user_type VARCHAR(2) DEFAULT '00',
  status CHAR(1) DEFAULT '0',
  create_time DATETIME DEFAULT NULL,
  update_time DATETIME DEFAULT NULL,
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_user_name (user_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS stat_class (
  class_id BIGINT NOT NULL,
  class_name VARCHAR(100) NOT NULL,
  class_category VARCHAR(20) DEFAULT NULL,
  grade_level VARCHAR(50) NOT NULL,
  age_range VARCHAR(50) NOT NULL,
  max_students INT DEFAULT 30,
  current_students INT DEFAULT 0,
  teacher_id BIGINT DEFAULT NULL,
  status CHAR(1) DEFAULT '0',
  create_time DATETIME DEFAULT NULL,
  update_time DATETIME DEFAULT NULL,
  PRIMARY KEY (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS stat_study_plan (
  plan_id BIGINT NOT NULL,
  parent_id BIGINT NOT NULL,
  child_id BIGINT NOT NULL,
  plan_name VARCHAR(200) NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  module VARCHAR(50) DEFAULT 'other',
  duration INT DEFAULT 15,
  status CHAR(1) DEFAULT '0',
  create_time DATETIME DEFAULT NULL,
  update_time DATETIME DEFAULT NULL,
  PRIMARY KEY (plan_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS stat_message (
  id BIGINT NOT NULL,
  sender_id BIGINT NOT NULL,
  receiver_id BIGINT NOT NULL,
  message_type VARCHAR(20) DEFAULT 'text',
  read_status INT DEFAULT 0,
  create_time DATETIME DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
