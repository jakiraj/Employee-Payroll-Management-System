ALTER TABLE allowance
    MODIFY medical DECIMAL(12, 2) NOT NULL CHECK (medical >= 0),
    MODIFY bonus DECIMAL(12, 2) NOT NULL CHECK (bonus >= 0),
    MODIFY other DECIMAL(12, 2) NOT NULL CHECK (other >= 0);
