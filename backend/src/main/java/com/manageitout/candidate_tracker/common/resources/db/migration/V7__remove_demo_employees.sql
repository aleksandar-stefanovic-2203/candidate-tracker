DELETE FROM "employee"
WHERE LOWER("email") IN (
  'markop@gmail.com',
  'nikola.lazarevic@gmail.com'
);
