ALTER TABLE employee MODIFY salary DECIMAL(12, 2) NOT NULL CHECK (salary >= 0);
ALTER TABLE allowance
    MODIFY salary DECIMAL(12, 2) NOT NULL CHECK (salary >= 0),
    MODIFY rate DECIMAL(12, 2) NOT NULL CHECK (rate >= 0),
    MODIFY total_allowance DECIMAL(12, 2) NOT NULL CHECK (total_allowance >= 0);
ALTER TABLE deduction
    MODIFY salary DECIMAL(12, 2) NOT NULL CHECK (salary >= 0),
    MODIFY deduct_amount DECIMAL(12, 2) NOT NULL CHECK (deduct_amount >= 0);
