INSERT INTO cities (name, state)
VALUES ('Mathura', 'Uttar Pradesh')
ON CONFLICT (name, state) DO NOTHING;
