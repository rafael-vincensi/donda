CREATE TABLE servers (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    icon_url VARCHAR(255),
    invite_code VARCHAR(255) NOT NULL UNIQUE,
    owner_id UUID NOT NULL,
    max_members INTEGER NOT NULL DEFAULT 20,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ,

    CONSTRAINT fk_servers_owner
    FOREIGN KEY (owner_id)
    REFERENCES users (id)
);

CREATE INDEX idx_servers_owner_id ON servers (owner_id);

CREATE TABLE channels (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    server_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ,

    CONSTRAINT fk_channels_server
    FOREIGN KEY (server_id)
    REFERENCES servers (id)
    ON DELETE CASCADE
);

CREATE INDEX idx_channels_server_id ON channels (server_id);

CREATE TABLE messages (
    id UUID PRIMARY KEY,
    content TEXT NOT NULL,
    author_id UUID NOT NULL,
    channel_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ,

    CONSTRAINT fk_messages_author
    FOREIGN KEY (author_id)
    REFERENCES users (id),

    CONSTRAINT fk_messages_channel
    FOREIGN KEY (channel_id)
    REFERENCES channels (id)
    ON DELETE CASCADE
);

CREATE INDEX idx_messages_author_id ON messages (author_id);
CREATE INDEX idx_messages_channel_id ON messages (channel_id);
CREATE INDEX idx_messages_channel_created_at ON messages (channel_id, created_at);