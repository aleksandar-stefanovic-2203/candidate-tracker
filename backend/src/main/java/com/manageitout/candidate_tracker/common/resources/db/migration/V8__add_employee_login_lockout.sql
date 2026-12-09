ALTER TABLE "employee"
  ADD COLUMN "failed_login_attempts" integer NOT NULL DEFAULT 0;

ALTER TABLE "employee"
  ADD COLUMN "locked_until" timestamptz;
