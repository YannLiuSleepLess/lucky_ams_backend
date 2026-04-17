-- employee-attendance schema (MySQL 8.0)
SET NAMES utf8mb4;
SET
FOREIGN_KEY_CHECKS = 0;

-- Department
CREATE TABLE IF NOT EXISTS employee_department
(
    id
    BIGINT
    PRIMARY
    KEY,
    name
    VARCHAR
(
    64
) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_department_name
(
    name
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- User
CREATE TABLE IF NOT EXISTS employee_user
(
    id
    BIGINT
    PRIMARY
    KEY,
    username
    VARCHAR
(
    32
) NOT NULL,
    password_hash VARCHAR
(
    200
) NOT NULL,
    role VARCHAR
(
    32
) NOT NULL,
    department_id BIGINT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_username
(
    username
),
    KEY idx_user_department_id
(
    department_id
),
    CONSTRAINT fk_user_department
    FOREIGN KEY
(
    department_id
) REFERENCES employee_department
(
    id
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Attendance record (one per user per day)
CREATE TABLE IF NOT EXISTS attendance_record
(
    id
    BIGINT
    PRIMARY
    KEY,
    user_id
    BIGINT
    NOT
    NULL,
    work_date
    DATE
    NOT
    NULL,
    check_in_time
    TIME
    NULL,
    check_out_time
    TIME
    NULL,
    late_minutes
    INT
    NOT
    NULL
    DEFAULT
    0,
    early_leave_minutes
    INT
    NOT
    NULL
    DEFAULT
    0,
    version
    BIGINT
    NOT
    NULL
    DEFAULT
    0,
    created_at
    DATETIME
    NOT
    NULL
    DEFAULT
    CURRENT_TIMESTAMP,
    updated_at
    DATETIME
    NOT
    NULL
    DEFAULT
    CURRENT_TIMESTAMP
    ON
    UPDATE
    CURRENT_TIMESTAMP,
    UNIQUE
    KEY
    uk_attendance_user_date
(
    user_id,
    work_date
),
    KEY idx_attendance_user_date
(
    user_id,
    work_date
),
    CONSTRAINT fk_attendance_user
    FOREIGN KEY
(
    user_id
) REFERENCES employee_user
(
    id
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Overtime application (state machine)
CREATE TABLE IF NOT EXISTS overtime_application
(
    id
    BIGINT
    PRIMARY
    KEY,
    user_id
    BIGINT
    NOT
    NULL,
    department_id
    BIGINT
    NOT
    NULL,
    work_date
    DATE
    NOT
    NULL,
    start_time
    TIME
    NOT
    NULL,
    end_time
    TIME
    NOT
    NULL,
    requested_minutes
    BIGINT
    NOT
    NULL,
    approved_minutes
    BIGINT
    NOT
    NULL
    DEFAULT
    0,
    state
    VARCHAR
(
    16
) NOT NULL,
    reason VARCHAR
(
    500
) NULL,
    last_manager_id BIGINT NULL,
    last_manager_opinion VARCHAR
(
    500
) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_overtime_dedup
(
    user_id,
    work_date,
    start_time,
    end_time
),
    KEY idx_overtime_department_date
(
    department_id,
    work_date
),
    KEY idx_overtime_user_date
(
    user_id,
    work_date
),
    CONSTRAINT fk_overtime_user
    FOREIGN KEY
(
    user_id
) REFERENCES employee_user
(
    id
),
    CONSTRAINT fk_overtime_department
    FOREIGN KEY
(
    department_id
) REFERENCES employee_department
(
    id
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Approval record (audit trail)
CREATE TABLE IF NOT EXISTS approval_record
(
    id
    BIGINT
    PRIMARY
    KEY,
    overtime_application_id
    BIGINT
    NOT
    NULL,
    manager_id
    BIGINT
    NOT
    NULL,
    decision
    VARCHAR
(
    16
) NOT NULL,
    opinion VARCHAR
(
    500
) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_approval_overtime_id
(
    overtime_application_id
),
    CONSTRAINT fk_approval_overtime
    FOREIGN KEY
(
    overtime_application_id
) REFERENCES overtime_application
(
    id
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET
FOREIGN_KEY_CHECKS = 1;

