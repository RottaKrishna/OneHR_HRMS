-- Drop existing foreign key constraint (if it exists)
ALTER TABLE attendances DROP CONSTRAINT IF EXISTS attendances_user_id_fkey;

-- Add new foreign key constraint to reference employee_id
ALTER TABLE attendances 
ADD CONSTRAINT attendances_user_id_fkey 
FOREIGN KEY (user_id) REFERENCES users(employee_id);