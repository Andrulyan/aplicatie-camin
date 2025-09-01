START TRANSACTION;

INSERT INTO preference_profiles (
  student_id,
  cleanliness, quiet_hours, smoker, ac_usage,
  sociability, bedtime,
  w_cleanliness, w_quiet_hours, w_smoker, w_ac_usage, w_sociability, w_bedtime,
  updated_at
)
SELECT
  u.id,
  5, 5, 0, 5,     -- valori neutre / medii; smoker=0
  5, 5,
  5, 5, 5, 5, 5, 5,
  NOW()
FROM users u
LEFT JOIN preference_profiles p ON p.student_id = u.id
WHERE u.role = 'STUDENT' AND p.student_id IS NULL;

-- cate randuri s-au inserat
SELECT ROW_COUNT() AS inserted;

-- verifica rapid cateva
SELECT * FROM preference_profiles
WHERE updated_at >= NOW() - INTERVAL 2 MINUTE
ORDER BY student_id
LIMIT 50;

-- daca totul arata ok:
COMMIT;
-- daca nu:
-- ROLLBACK;
