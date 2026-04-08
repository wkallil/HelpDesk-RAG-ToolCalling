DROP TABLE vector_store;

CREATE TABLE vector_store (
                              id UUID PRIMARY KEY,
                              content TEXT,
                              metadata JSONB,
                              embedding vector(768)
);