package br.com.cenaflix.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Configuração externa: nenhuma senha é embutida nas classes Java. */
public final class Conexao {
    private Conexao() { }
    /**
     * Lê a configuração externa e abre uma conexão com timeout.
     * O caminho padrão é db.properties no diretório de execução; a propriedade
     * de sistema cenaflix.config permite indicar outro arquivo.
     * @return nova conexão, que deve ser fechada por quem chama
     * @throws SQLException se a configuração estiver ausente, inválida ou a conexão falhar
     */
    public static Connection abrir() throws SQLException {
        Properties p = new Properties();
        Path arquivo = Path.of(System.getProperty("cenaflix.config", "db.properties"));
        if (!Files.isRegularFile(arquivo))
            throw new SQLException("Arquivo de configuração não encontrado: " + arquivo.toAbsolutePath());
        try (InputStream entrada = Files.newInputStream(arquivo)) { p.load(entrada); }
        catch (IOException ex) { throw new SQLException("Não foi possível ler db.properties.", ex); }
        String url = p.getProperty("db.url", "");
        if (!url.startsWith("jdbc:mysql://")) throw new SQLException("Configure uma URL JDBC MySQL em db.properties.");
        Properties acesso = new Properties();
        acesso.setProperty("user", p.getProperty("db.user", "cenaflix"));
        acesso.setProperty("password", p.getProperty("db.password", ""));
        acesso.setProperty("connectTimeout", "5000");
        acesso.setProperty("socketTimeout", "10000");
        return DriverManager.getConnection(url, acesso);
    }
}
