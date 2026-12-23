package com.projetolpoo.database;

import com.projetolpoo.entities.Meta;
import com.projetolpoo.entities.Transacao;
import com.projetolpoo.exception.SystemException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;

public class AccountRepository extends DataBaseConnection {
    public void inserirMeta(Meta meta, String email) {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO meta(nome,valor_alvo,fk_user_email) VALUES (?,?,?)")) {
            stmt.setString(1, meta.getNome()); stmt.setInt(2, meta.getValorAlvo()); stmt.setString(3, email);
            stmt.executeUpdate();
        } catch (Exception e) { throw new SystemException("Erro no sistema", e); }
    }
    public void deletarMeta(Meta meta, String email) {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM meta WHERE nome=? AND fk_user_email=?")) {
            stmt.setString(1, meta.getNome()); stmt.setString(2, email); stmt.executeUpdate();
        } catch (Exception e) { throw new SystemException("Erro no sistema", e); }
    }
    public ResultSet selecionarMeta(String email) { return select("SELECT * FROM meta WHERE fk_user_email=?", email); }
    public int contaMeta(String email) {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM meta WHERE fk_user_email=?")) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        } catch (Exception e) { throw new SystemException("Erro no sistema", e); }
    }
    public void inserirTransacao(Transacao transacao, String data, String email) {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO transacao(descricao,valor,data,eh_fixo,fk_user_email) VALUES (?,?,?,?,?)")) {
            stmt.setString(1, transacao.getDescricao()); stmt.setInt(2, transacao.getValor()); stmt.setString(3, data);
            stmt.setBoolean(4, transacao.isFixo()); stmt.setString(5, email); stmt.executeUpdate();
        } catch (Exception e) { throw new SystemException("Erro no sistema", e); }
    }
    public ResultSet selecionarTransacao(String email) { return select("SELECT * FROM transacao WHERE fk_user_email=?", email); }
    private ResultSet select(String sql, String email) {
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                CachedRowSet rows = RowSetProvider.newFactory().createCachedRowSet();
                rows.populate(rs);
                return rows;
            }
        } catch (Exception e) { throw new SystemException("Erro no sistema", e); }
    }
}
