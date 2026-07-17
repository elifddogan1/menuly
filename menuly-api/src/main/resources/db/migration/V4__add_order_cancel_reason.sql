-- Add cancel_reason column to orders table
ALTER TABLE orders ADD COLUMN cancel_reason VARCHAR(255);
