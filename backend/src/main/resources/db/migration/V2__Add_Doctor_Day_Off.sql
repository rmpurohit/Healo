-- Add day_off column to doctors table
-- Stores the optional weekday off for doctors (MONDAY through FRIDAY only, or NULL)
ALTER TABLE doctors ADD COLUMN day_off VARCHAR(20);
