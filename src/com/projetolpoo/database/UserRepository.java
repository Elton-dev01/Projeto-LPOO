package com.projetolpoo.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;
import com.projetolpoo.entities.User;
import com.projetolpoo.exception.SystemException;
import com.projetolpoo.security.PasswordHasher;

public class UserRepository extends DataBaseConnection {
    public void insert(User user) {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO user(nome,email,senha,saldo) VALUES (?,?,?,0)")) {
            stmt.setString(1, user.getNome());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, PasswordHasher.hash(user.getSenha()));
            stmt.executeUpdate();
        } catch (Exception e) { throw new SystemException("Erro no sistema", e); }
    }

    public boolean confirm(String email) {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("SELECT 1 FROM user WHERE email=?")) {
            stmt.setString(1, email);
            try (ResultSet result = stmt.executeQuery()) { return result.next(); }
        } catch (Exception e) { throw new SystemException("Erro no sistema", e); }
    }

    /** Never returns the stored password/hash to the session. Legacy plaintext rows are rejected. */
    public User authenticate(String email, String password) {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("SELECT nome,email,senha FROM user WHERE email=?")) {
            stmt.setString(1, email);
            try (ResultSet result = stmt.executeQuery()) {
                if (!result.next() || !PasswordHasher.verify(password, result.getString("senha"))) return null;
                return new User(result.getString("nome"), result.getString("email"), null);
            }
        } catch (Exception e) { throw new SystemException("Erro no sistema", e); }
    }

    public void trocaSenhaRepository(String email, String novaSenha) {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("UPDATE user SET senha=? WHERE email=?")) {
            stmt.setString(1, PasswordHasher.hash(novaSenha));
            stmt.setString(2, email);
            if (stmt.executeUpdate() != 1) throw new IllegalStateException("Conta não encontrada");
        } catch (Exception e) { throw new SystemException("Erro no sistema", e); }
    }

    public void insereImagem(byte[] imagemBytes, String email) {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("UPDATE user SET imagem=? WHERE email=?")) {
            stmt.setBytes(1, imagemBytes);
            stmt.setString(2, email);
            stmt.executeUpdate();
        } catch (Exception e) { throw new SystemException("Erro no sistema", e); }
    }

    public byte[] selecionaImagemRepository(User user) {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("SELECT imagem FROM user WHERE email=?")) {
            stmt.setString(1, user.getEmail());
            try (ResultSet result = stmt.executeQuery()) { return result.next() ? result.getBytes("imagem") : null; }
        } catch (Exception e) { throw new SystemException("Erro ao selecionar imagem", e); }
    }

    public ResultSet selecionarSaldo(String email) {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("SELECT saldo FROM user WHERE email=?")) {
            stmt.setString(1, email);
            try (ResultSet result = stmt.executeQuery()) {
                CachedRowSet rows = RowSetProvider.newFactory().createCachedRowSet();
                rows.populate(result);
                return rows;
            }
        } catch (Exception e) { throw new SystemException("Erro no sistema", e); }
    }
}
