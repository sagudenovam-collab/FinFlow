CREATE TABLE accounts (
                          id UUID PRIMARY KEY,
                          user_id UUID NOT NULL REFERENCES users(id),
                          currency VARCHAR(3) NOT NULL,
                          balance NUMERIC(19, 4) NOT NULL DEFAULT 0,
                          version BIGINT NOT NULL DEFAULT 0,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE transactions (
                              id UUID PRIMARY KEY,
                              from_account_id UUID REFERENCES accounts(id),
                              to_account_id UUID REFERENCES accounts(id),
                              amount NUMERIC(19, 4) NOT NULL,
                              currency VARCHAR(3) NOT NULL,
                              status VARCHAR(20) NOT NULL,
                              idempotency_key VARCHAR(255) NOT NULL UNIQUE,
                              created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);