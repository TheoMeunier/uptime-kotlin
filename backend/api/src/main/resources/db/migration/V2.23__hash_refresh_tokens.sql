ALTER TABLE refresh_token
    ADD COLUMN refresh_token_hash VARCHAR(64);

UPDATE refresh_token
SET refresh_token_hash = encode(sha256(convert_to(refresh_token::text, 'UTF8')), 'hex');

ALTER TABLE refresh_token
    ALTER COLUMN refresh_token_hash SET NOT NULL;

CREATE UNIQUE INDEX refresh_token_hash_idx ON refresh_token (refresh_token_hash);

DROP INDEX IF EXISTS refresh_token_token_idx;

ALTER TABLE refresh_token
    DROP COLUMN refresh_token;
