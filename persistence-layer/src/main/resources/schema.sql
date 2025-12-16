-- Drop tables if they exist (for clean restart)
DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS task_groups;

-- ============================================================================
-- Task Groups table
-- ============================================================================
CREATE TABLE task_groups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(1000),
    color VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- Tasks table
-- ============================================================================
CREATE TABLE tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Optimistic locking version (Exercise 3.4)
    version BIGINT NOT NULL DEFAULT 0,
    
    title VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(20) NOT NULL DEFAULT 'TODO',
    tags VARCHAR(1000) DEFAULT '',
    group_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date TIMESTAMP,
    
    -- Foreign key constraint
    FOREIGN KEY (group_id) REFERENCES task_groups(id) ON DELETE SET NULL
    
    -- ========================================================================
    -- EXERCISE 3.6: Database Constraints
    -- ========================================================================
    
    -- Exercise 3.6a: Check constraint for valid priority values
    -- TODO: Add a comma after the FOREIGN KEY line above, then uncomment:
    -- CONSTRAINT chk_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'))
    
    -- Exercise 3.6b: Check constraint for valid status values  
    -- TODO: Add comma after previous constraint, then uncomment:
    -- CONSTRAINT chk_status CHECK (status IN ('TODO', 'IN_PROGRESS', 'BLOCKED', 'DONE', 'CANCELLED'))
    
    -- Exercise 3.6c: Unique constraint - no duplicate titles within same group
    -- TODO: Add comma after previous constraint, then uncomment:
    -- CONSTRAINT uq_title_per_group UNIQUE (title, group_id)
);

-- ============================================================================
-- Indexes for performance (Exercise 3.6d: Study these patterns)
-- ============================================================================

-- Index on foreign key for JOIN performance
CREATE INDEX idx_tasks_group_id ON tasks(group_id);

-- Index on status for filtering
CREATE INDEX idx_tasks_status ON tasks(status);

-- Index on priority for filtering
CREATE INDEX idx_tasks_priority ON tasks(priority);

-- Index on created_at for sorting
CREATE INDEX idx_tasks_created_at ON tasks(created_at);

-- Composite index for common query pattern
CREATE INDEX idx_tasks_status_priority ON tasks(status, priority);

-- Index on due_date for overdue queries
CREATE INDEX idx_tasks_due_date ON tasks(due_date);

-- ============================================================================
-- Sample Data
-- ============================================================================
INSERT INTO task_groups (name, description, color) VALUES
    ('Work', 'Work-related tasks', '#3B82F6'),
    ('Personal', 'Personal tasks and errands', '#10B981'),
    ('Shopping', 'Shopping lists', '#F59E0B');

INSERT INTO tasks (title, description, priority, status, tags, group_id, due_date) VALUES
    ('Complete project proposal', 'Finish the Q1 project proposal document', 'HIGH', 'IN_PROGRESS', 'work,urgent', 1, DATEADD('DAY', 2, CURRENT_TIMESTAMP)),
    ('Review code PR', 'Review the pending pull requests', 'MEDIUM', 'TODO', 'work,development', 1, DATEADD('DAY', 1, CURRENT_TIMESTAMP)),
    ('Buy groceries', 'Weekly grocery shopping', 'LOW', 'TODO', 'personal,shopping', 3, DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
    ('Gym session', 'Morning workout routine', 'MEDIUM', 'TODO', 'personal,health', 2, NULL);
