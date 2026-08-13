-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(50) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50) NOT NULL,
    college VARCHAR(100),
    role VARCHAR(30) NOT NULL DEFAULT 'STUDENT',
    phone VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS clubs (
    club_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(20) NOT NULL,
    leader_id VARCHAR(50),
    department VARCHAR(100),
    annual_budget DECIMAL(12,2) DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    description CLOB,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS activities (
    activity_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    category VARCHAR(30),
    club_id BIGINT NOT NULL,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    participant_count INT DEFAULT 0,
    plan_file VARCHAR(500),
    budget DECIMAL(12,2) DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    reject_reason CLOB,
    description CLOB,
    creator_id VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS venues (
    venue_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    area VARCHAR(50),
    capacity INT DEFAULT 0,
    facilities CLOB,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS venue_reservations (
    reservation_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    venue_id BIGINT NOT NULL,
    activity_id BIGINT,
    club_id BIGINT NOT NULL,
    user_id VARCHAR(50) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    purpose VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    reject_reason CLOB,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS finances (
    finance_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    activity_id BIGINT,
    club_id BIGINT NOT NULL,
    category VARCHAR(50),
    amount DECIMAL(12,2) NOT NULL,
    invoice_file VARCHAR(500),
    description CLOB,
    type VARCHAR(20) NOT NULL DEFAULT 'BUDGET',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    approver_id VARCHAR(50),
    reject_reason CLOB,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS approvals (
    approval_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type VARCHAR(30) NOT NULL,
    target_id BIGINT NOT NULL,
    approver_id VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    comment CLOB,
    approve_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS messages (
    message_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_id VARCHAR(50),
    receiver_id VARCHAR(50) NOT NULL,
    title VARCHAR(200),
    content CLOB NOT NULL,
    type VARCHAR(30) DEFAULT 'SYSTEM',
    is_read BOOLEAN DEFAULT FALSE,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS club_members (
    member_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    club_id BIGINT NOT NULL,
    user_id VARCHAR(50) NOT NULL,
    position VARCHAR(50) DEFAULT 'MEMBER',
    join_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    UNIQUE (club_id, user_id)
);

CREATE INDEX IF NOT EXISTS idx_activities_club ON activities(club_id);
CREATE INDEX IF NOT EXISTS idx_activities_status ON activities(status);
CREATE INDEX IF NOT EXISTS idx_reservations_venue ON venue_reservations(venue_id);
CREATE INDEX IF NOT EXISTS idx_reservations_time ON venue_reservations(start_time, end_time);
CREATE INDEX IF NOT EXISTS idx_finances_club ON finances(club_id);
CREATE INDEX IF NOT EXISTS idx_approvals_target ON approvals(type, target_id);
CREATE INDEX IF NOT EXISTS idx_messages_receiver ON messages(receiver_id, is_read);
