-- Create all databases for CyberLearnix LMS microservices.
-- PostgreSQL does not support CREATE DATABASE IF NOT EXISTS,
-- so we use conditional CREATE statements via psql \gexec.

SELECT 'CREATE DATABASE lms_user_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_user_db')\gexec

SELECT 'CREATE DATABASE lms_admin_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_admin_db')\gexec

SELECT 'CREATE DATABASE lms_course_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_course_db')\gexec

SELECT 'CREATE DATABASE lms_cart_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_cart_db')\gexec

SELECT 'CREATE DATABASE lms_coupon_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_coupon_db')\gexec

SELECT 'CREATE DATABASE lms_order_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_order_db')\gexec

SELECT 'CREATE DATABASE lms_payment_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_payment_db')\gexec

SELECT 'CREATE DATABASE lms_review_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_review_db')\gexec

SELECT 'CREATE DATABASE lms_instructor_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_instructor_db')\gexec

SELECT 'CREATE DATABASE lms_wishlist_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_wishlist_db')\gexec

SELECT 'CREATE DATABASE lms_notification_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_notification_db')\gexec

SELECT 'CREATE DATABASE lms_file_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_file_db')\gexec

SELECT 'CREATE DATABASE lms_ai_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lms_ai_db')\gexec

-- Create dedicated least-privilege user for ai-service
DO $$
BEGIN
  IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'ai_service_user') THEN
    -- Initial provision placeholder; actual password configured via AI_DB_PASSWORD environment variable
    CREATE USER ai_service_user WITH PASSWORD 'CHANGE_ME_AI_DB_PASSWORD';
  END IF;
END
$$;

GRANT ALL PRIVILEGES ON DATABASE lms_ai_db TO ai_service_user;

-- Revoke CONNECT from PUBLIC on LMS databases and grant only to primary user
REVOKE CONNECT ON DATABASE lms_course_db FROM PUBLIC;
GRANT CONNECT ON DATABASE lms_course_db TO cyberlearnix;
REVOKE CONNECT ON DATABASE lms_user_db FROM PUBLIC;
GRANT CONNECT ON DATABASE lms_user_db TO cyberlearnix;
REVOKE CONNECT ON DATABASE lms_admin_db FROM PUBLIC;
GRANT CONNECT ON DATABASE lms_admin_db TO cyberlearnix;
REVOKE CONNECT ON DATABASE lms_order_db FROM PUBLIC;
GRANT CONNECT ON DATABASE lms_order_db TO cyberlearnix;
REVOKE CONNECT ON DATABASE lms_payment_db FROM PUBLIC;
GRANT CONNECT ON DATABASE lms_payment_db TO cyberlearnix;
REVOKE CONNECT ON DATABASE lms_cart_db FROM PUBLIC;
GRANT CONNECT ON DATABASE lms_cart_db TO cyberlearnix;
REVOKE CONNECT ON DATABASE lms_coupon_db FROM PUBLIC;
GRANT CONNECT ON DATABASE lms_coupon_db TO cyberlearnix;
REVOKE CONNECT ON DATABASE lms_review_db FROM PUBLIC;
GRANT CONNECT ON DATABASE lms_review_db TO cyberlearnix;
REVOKE CONNECT ON DATABASE lms_wishlist_db FROM PUBLIC;
GRANT CONNECT ON DATABASE lms_wishlist_db TO cyberlearnix;
REVOKE CONNECT ON DATABASE lms_instructor_db FROM PUBLIC;
GRANT CONNECT ON DATABASE lms_instructor_db TO cyberlearnix;
REVOKE CONNECT ON DATABASE lms_notification_db FROM PUBLIC;
GRANT CONNECT ON DATABASE lms_notification_db TO cyberlearnix;
