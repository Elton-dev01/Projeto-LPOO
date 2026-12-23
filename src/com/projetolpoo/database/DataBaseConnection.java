package com.projetolpoo.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DataBaseConnection {
    public Connection connect() throws ClassNotFoundException, SQLException {
        Class.forName("org.sqlite.JDBC");
        String configured = System.getProperty("julius.db.path");
        if (configured == null || configured.isBlank())
            configured = System.getenv().getOrDefault("JULIUS_DB_PATH", "data/julius.db");
        Path path = Path.of(configured).toAbsolutePath().normalize();
        try {
            Files.createDirectories(path.getParent());
        } catch (IOException e) {
            throw new SQLException("Não foi possível preparar o diretório do banco", e);
        }
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + path);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys=ON");
            stmt.execute("PRAGMA busy_timeout=5000");
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS user (
                  id_user INTEGER PRIMARY KEY AUTOINCREMENT,
                  nome TEXT NOT NULL,
                  email TEXT NOT NULL UNIQUE,
                  senha TEXT NOT NULL,
                  saldo INTEGER DEFAULT 0,
                  imagem BLOB
                )
                """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS meta (
                  id_meta INTEGER PRIMARY KEY AUTOINCREMENT,
                  nome TEXT NOT NULL,
                  valor_alvo INTEGER NOT NULL,
                  fk_user_email TEXT NOT NULL REFERENCES user(email)
                )
                """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS transacao (
                  id_transacao INTEGER PRIMARY KEY AUTOINCREMENT,
                  descricao TEXT NOT NULL,
                  valor INTEGER NOT NULL,
                  data TEXT NOT NULL,
                  eh_fixo BOOLEAN NOT NULL,
                  fk_user_email TEXT NOT NULL REFERENCES user(email)
                )
                """);
            return conn;
        } catch (SQLException ex) {
            conn.close();
            throw ex;
        }
    }
}
