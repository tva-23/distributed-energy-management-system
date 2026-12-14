CREATE DATABASE IF NOT EXISTS support_db;
CREATE USER IF NOT EXISTS 'support_app'@'%' IDENTIFIED BY 'support_dev_pass';
GRANT ALL PRIVILEGES ON support_db.* TO 'support_app'@'%';
