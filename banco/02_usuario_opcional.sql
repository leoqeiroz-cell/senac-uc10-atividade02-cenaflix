-- Opcional: executar como administrador, substituindo a senha de exemplo.
CREATE USER IF NOT EXISTS 'cenaflix'@'localhost' IDENTIFIED BY 'DEFINA_UMA_SENHA_LOCAL';
GRANT SELECT, INSERT, UPDATE, DELETE ON ATIVIDADE1.* TO 'cenaflix'@'localhost';
-- Informe a mesma senha no arquivo Cenaflix/db.properties.
