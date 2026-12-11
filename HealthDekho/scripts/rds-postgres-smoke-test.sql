-- Run only against the disposable local database initialized by
-- docker-compose.rds-test.yml. This script is read-only.
DO $$
DECLARE
    actual_tables integer;
    actual_customers integer;
    actual_products integer;
    actual_policies integer;
    actual_payments integer;
    unique_reference_constraints integer;
BEGIN
    SELECT COUNT(*) INTO actual_tables
    FROM information_schema.tables
    WHERE table_schema = 'public' AND table_type = 'BASE TABLE';
    IF actual_tables <> 7 THEN
        RAISE EXCEPTION 'Expected exactly 7 trainer tables, found %', actual_tables;
    END IF;

    SELECT COUNT(*) INTO actual_customers FROM customers;
    SELECT COUNT(*) INTO actual_products FROM insurance_products;
    SELECT COUNT(*) INTO actual_policies FROM customer_policies;
    SELECT COUNT(*) INTO actual_payments FROM premium_payments;

    IF actual_customers <> 5 THEN
        RAISE EXCEPTION 'Expected 5 trainer customers, found %', actual_customers;
    END IF;
    IF actual_products <> 4 THEN
        RAISE EXCEPTION 'Expected 4 trainer products, found %', actual_products;
    END IF;
    IF actual_policies <> 3 THEN
        RAISE EXCEPTION 'Expected 3 trainer policies, found %', actual_policies;
    END IF;
    IF actual_payments <> 3 THEN
        RAISE EXCEPTION 'Expected 3 trainer payment rows, found %', actual_payments;
    END IF;

    SELECT COUNT(*) INTO unique_reference_constraints
    FROM pg_constraint c
    JOIN pg_class t ON t.oid = c.conrelid
    JOIN pg_namespace n ON n.oid = t.relnamespace
    WHERE n.nspname = 'public'
      AND t.relname = 'premium_payments'
      AND c.contype IN ('u', 'p')
      AND pg_get_constraintdef(c.oid) ILIKE '%transaction_reference%';

    IF unique_reference_constraints < 1 THEN
        RAISE EXCEPTION 'Missing UNIQUE constraint on premium_payments.transaction_reference';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM premium_installments pi
        LEFT JOIN (
            SELECT installment_id,
                   SUM(premium_paid + COALESCE(penalty_paid, 0)) AS total_collected,
                   SUM(COALESCE(penalty_paid, 0)) AS total_penalty
            FROM premium_payments
            GROUP BY installment_id
        ) p ON p.installment_id = pi.installment_id
        WHERE COALESCE(pi.amount_paid, 0) <> COALESCE(p.total_collected, 0)
           OR COALESCE(pi.penalty_amount, 0) <> COALESCE(p.total_penalty, 0)
    ) THEN
        RAISE EXCEPTION 'Installment paid/penalty totals do not match trainer seed accounting';
    END IF;

    RAISE NOTICE 'PASS: 7 tables, seed counts, unique transaction reference, and installment accounting verified.';
END $$;

SELECT 'customers' AS table_name, COUNT(*) AS rows FROM customers
UNION ALL SELECT 'insurance_products', COUNT(*) FROM insurance_products
UNION ALL SELECT 'customer_policies', COUNT(*) FROM customer_policies
UNION ALL SELECT 'premium_installments', COUNT(*) FROM premium_installments
UNION ALL SELECT 'premium_payments', COUNT(*) FROM premium_payments
UNION ALL SELECT 'policy_recommendations', COUNT(*) FROM policy_recommendations
UNION ALL SELECT 'insurance_claims', COUNT(*) FROM insurance_claims
ORDER BY table_name;
