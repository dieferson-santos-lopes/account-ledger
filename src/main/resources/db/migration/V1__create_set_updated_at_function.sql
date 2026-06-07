CREATE FUNCTION set_updated_at()
    RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION set_updated_at() IS 'Atualiza a coluna updated_at para now() em triggers BEFORE UPDATE; compartilhada por todas as tabelas com updated_at';
