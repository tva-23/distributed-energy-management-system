CREATE TABLE IF NOT EXISTS device_measurements (
 device_id VARCHAR(36) NOT NULL, measured_at DATETIME(0) NOT NULL,
 energy_kwh DECIMAL(12,5) NOT NULL, PRIMARY KEY(device_id, measured_at)
);
CREATE TABLE IF NOT EXISTS hourly_consumption (
 device_id VARCHAR(36) NOT NULL, hour_start DATETIME(0) NOT NULL,
 total_kwh DECIMAL(12,5) NOT NULL, PRIMARY KEY(device_id,hour_start)
);
-- Upgrade legacy BIGINT IDs without deleting existing Assignment 2 test measurements.
ALTER TABLE device_measurements MODIFY device_id VARCHAR(36) NOT NULL;
ALTER TABLE hourly_consumption MODIFY device_id VARCHAR(36) NOT NULL;
CREATE TABLE IF NOT EXISTS synchronized_devices (
 device_id VARCHAR(36) PRIMARY KEY, name VARCHAR(255) NOT NULL,
 assigned_user_id VARCHAR(36) NULL, max_consumption DECIMAL(12,2) NULL,
 INDEX idx_owner(assigned_user_id)
);

CREATE TABLE IF NOT EXISTS consumption_alerts (
 device_id VARCHAR(36) NOT NULL, hour_start DATETIME(0) NOT NULL,
 total_kwh DECIMAL(12,5) NOT NULL, threshold_kwh DECIMAL(12,2) NOT NULL,
 PRIMARY KEY(device_id,hour_start)
);
