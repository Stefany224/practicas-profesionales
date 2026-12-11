DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'practicas') THEN
        CREATE USER practicas WITH PASSWORD 'practicas';
    ELSE
        ALTER USER practicas WITH PASSWORD 'practicas';
    END IF;
END
$$;

ALTER DATABASE practicas_db OWNER TO practicas;
GRANT ALL PRIVILEGES ON DATABASE practicas_db TO practicas;
GRANT ALL ON SCHEMA public TO practicas;
