CREATE TABLE IF NOT EXISTS user_account (
    account_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_account VARCHAR(250) NOT NULL UNIQUE,   
    user_password VARCHAR(250) NOT NULL,         
    username VARCHAR(250) NOT NULL
);

CREATE TABLE IF NOT EXISTS gift_recipient (
    recipient_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id INT NOT NULL REFERENCES user_account(account_id) ON DELETE CASCADE,
    recipient_name VARCHAR(250) NOT NULL
);

CREATE TABLE IF NOT EXISTS gift (
    gift_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id INT NOT NULL REFERENCES user_account(account_id) ON DELETE CASCADE,
    recipient_id INT NOT NULL REFERENCES gift_recipient(recipient_id) ON DELETE CASCADE,
    gift_name VARCHAR(250)  NOT NULL,
    gift_url VARCHAR(2050) NOT NULL,
    requested_gift_amount INT NOT NULL CHECK (requested_gift_amount > 0),
    cost_of_gift DECIMAL(10, 2) NOT NULL CHECK (cost_of_gift >= 0),
    gift_color VARCHAR(250),
    gift_size VARCHAR(250)
);

CREATE INDEX IF NOT EXISTS idx_gift_recipient ON gift(recipient_id);

INSERT INTO user_account (user_account, user_password, username)
VALUES ($1, $2, $3)
RETURNING account_id;


INSERT INTO gift_recipient (account_id, recipient_name)
VALUES ($1, $2)
RETURNING recipient_id;


INSERT INTO gift (account_id, recipient_id, gift_name, gift_url,
                  requested_gift_amount, cost_of_gift, gift_color, gift_size)
VALUES ($1, $2, $3, $4, $5, $6, $7, $8)
RETURNING gift_id;


UPDATE gift
SET gift_name             = $1,
    gift_url              = $2,
    requested_gift_amount = $3,
    cost_of_gift          = $4,
    gift_color            = $5,
    gift_size             = $6
WHERE gift_id = $7 AND account_id = $8;


DELETE FROM gift
WHERE gift_id = $1 AND account_id = $2;


SELECT g.gift_id, g.gift_name, g.gift_url, g.requested_gift_amount,
       g.cost_of_gift, g.gift_color, g.gift_size, r.recipient_name
FROM gift g
JOIN gift_recipient r ON r.recipient_id = g.recipient_id
WHERE g.recipient_id = $1 AND g.account_id = $2
ORDER BY g.gift_name;