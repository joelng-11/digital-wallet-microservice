-- TABLE CREATIONS
-- > USERS ( PK : id )
CREATE TABLE users (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	name VARCHAR(255) NOT NULL,
	email VARCHAR(255) UNIQUE NOT NULL,
	balance DECIMAL(19,2) NOT NULL,
	version BIGINT NOT NULL
);

-- > TRANSACTIONS ( PK : id )
CREATE TABLE transactions (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	type VARCHAR(20) NOT NULL,
	amount DECIMAL(19,2) NOT NULL,
	sender_id BIGINT,
	recipient_id BIGINT,
	timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

	CONSTRAINT fk_sender
		FOREIGN KEY (sender_id)
		REFERENCES users(id),
	CONSTRAINT fk_recipient
		FOREIGN KEY (recipient_id)
		REFERENCES users(id),
	CONSTRAINT chk_transaction_type
		CHECK (type IN ('CREDIT','DEBIT','TRANSFER')),
	CONSTRAINT chk_positive_amount
		CHECK (amount > 0),
	CONSTRAINT chk_not_self_transfer
		CHECK (sender_id IS NULL OR recipient_id IS NULL OR sender_id <> recipient_id)
);

-- INDEXING
CREATE INDEX idx_sender_id ON transactions(sender_id);
CREATE INDEX idx_recipient_id ON transactions(recipient_id);