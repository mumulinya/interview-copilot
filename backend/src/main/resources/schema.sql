CREATE TABLE IF NOT EXISTS interview_session (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  job_type VARCHAR(32) NOT NULL,
  interview_mode VARCHAR(32) NOT NULL,
  difficulty VARCHAR(16) NOT NULL,
  total_rounds INT NOT NULL,
  current_round INT NOT NULL,
  status VARCHAR(16) NOT NULL,
  started_at DATETIME,
  ended_at DATETIME,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS interview_message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  role VARCHAR(16) NOT NULL,
  round_no INT NOT NULL,
  content CLOB NOT NULL,
  message_type VARCHAR(16) NOT NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS interview_report (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  overall_score INT NOT NULL,
  summary CLOB,
  strengths CLOB,
  weaknesses CLOB,
  suggestions CLOB,
  metrics CLOB,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_interview_session_user_created
  ON interview_session (user_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_interview_message_session_created
  ON interview_message (session_id, created_at ASC);

CREATE UNIQUE INDEX IF NOT EXISTS uk_interview_report_session
  ON interview_report (session_id);
