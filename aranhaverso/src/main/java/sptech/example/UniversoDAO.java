package sptech.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UniversoDAO {

    public void cadastrar(Universo universo) throws SQLException {
        String sql = "INSERT INTO universo (nome, codigo, descricao) VALUES (?, ?, ?)";
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, universo.getNome());
            comando.setString(2, universo.getCodigo());
            comando.setString(3, universo.getDescricao());
            comando.executeUpdate();
            try (ResultSet resultado = comando.getGeneratedKeys()) {
                if (resultado.next()) universo.setId(resultado.getInt(1));
            }
        }
    }

    public List<Universo> listarTodos() throws SQLException {
        List<Universo> universos = new ArrayList<>();
        String sql = "SELECT id, nome, codigo, descricao FROM universo ORDER BY id";
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql); ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) universos.add(mapearUniverso(resultado));
        }
        return universos;
    }

    public Universo buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nome, codigo, descricao FROM universo WHERE id = ?";
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) return mapearUniverso(resultado);
            }
        }
        return null;
    }

    public void atualizar(Universo universo) throws SQLException {
        String sql = "UPDATE universo SET nome = ?, codigo = ?, descricao = ? WHERE id = ?";
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, universo.getNome());
            comando.setString(2, universo.getCodigo());
            comando.setString(3, universo.getDescricao());
            comando.setInt(4, universo.getId());
            if (comando.executeUpdate() == 0) throw new SQLException("Universo não encontrado.");
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM universo WHERE id = ?";
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            if (comando.executeUpdate() == 0) throw new SQLException("Universo não encontrado.");
        }
    }

    public boolean possuiPersonagens(int universoId) throws SQLException {
        String sql = "SELECT 1 FROM personagem WHERE universo_id = ? LIMIT 1";
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, universoId);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        }
    }

    private Universo mapearUniverso(ResultSet resultado) throws SQLException {
        return new Universo(resultado.getInt("id"), resultado.getString("nome"), resultado.getString("codigo"), resultado.getString("descricao"));
    }
}