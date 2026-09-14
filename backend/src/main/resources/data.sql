-- Seed data for demo purposes. Loaded after Hibernate creates the schema
-- (see spring.jpa.defer-datasource-initialization in application.yml).

INSERT INTO investors (id, full_name, email, date_of_birth) VALUES
  (1, 'Jomo Sono', 'jomo.sono@example.com', '1955-07-17'),
  (2, 'Percy Tau', 'percy.tau@example.com', '1992-07-20'),
  (3, 'Pitso Mosimane', 'pitso.mosimane@example.com', '1964-07-26');

INSERT INTO products (id, investor_id, product_name, product_type, balance) VALUES
  (1, 1, 'Retirement Annuity Fund', 'RETIREMENT_ANNUITY', 750000.00),
  (2, 1, 'Flexible Unit Trust', 'UNIT_TRUST', 250000.00),
  (3, 2, 'Preservation Fund', 'PRESERVATION_FUND', 180000.00),
  (4, 2, 'Tax Free Savings Account', 'TAX_FREE_SAVINGS', 36000.00),
  (5, 3, 'Retirement Annuity Fund', 'RETIREMENT_ANNUITY', 920000.00);
