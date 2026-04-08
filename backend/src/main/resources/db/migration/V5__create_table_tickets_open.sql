CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE tickets_open (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                         username VARCHAR(255) NOT NULL,
                         email VARCHAR(255) NOT NULL,

                         suporte_agent VARCHAR(255),
                         suporte_agent_email VARCHAR(255),

                         description TEXT NOT NULL,

                         urgency VARCHAR(50) NOT NULL,

                         status VARCHAR(50) NOT NULL,

                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         updated_at TIMESTAMP
);