CREATE TABLE server_members (
    id UUID PRIMARY KEY,
    server_id UUID NOT NULL,
    user_id UUID NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'MEMBER',
    joined_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_server_members_server
    FOREIGN KEY (server_id)
    REFERENCES servers (id)
    ON DELETE CASCADE,
    CONSTRAINT fk_server_members_user
    FOREIGN KEY (user_id)
    REFERENCES users (id)
    ON DELETE CASCADE,
    CONSTRAINT uq_server_members_server_user
    UNIQUE (server_id, user_id)
);

CREATE INDEX idx_server_members_user_id ON server_members (user_id);
CREATE INDEX idx_server_members_server_id ON server_members (server_id);