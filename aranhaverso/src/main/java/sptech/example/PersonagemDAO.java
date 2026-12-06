package sptech.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonagemDAO {
    private final UniversoDAO universoDAO = new UniversoDAO();

    public void cadastrar(Personagem personagem) throws SQLException {
        validarVilao(personagem);

        String sql = "INSERT INTO personagem (nome, codinome, idade, habilidade_especial, tipo, equipe, nivel_ameaca, objetivo, universo_id, heroi_rival_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherComando(comando, personagem);
            comando.executeUpdate();

            try (ResultSet resultado = comando.getGeneratedKeys()) {
                if (resultado.next()) {
                    personagem.setId(resultado.getInt(1));
                }
            }
        }
    }

    public List<Personagem> listarTodos() throws SQLException {
        return consultar("SELECT * FROM personagem ORDER BY id", null);
    }

    public List<Personagem> buscarPorNome(String nome) throws SQLException {
        return consultar("SELECT * FROM personagem WHERE nome LIKE ? ORDER BY nome", "%" + nome + "%");
    }

    public Personagem buscarPorId(int id) throws SQLException {
        List<Personagem> encontrados = consultar("SELECT * FROM personagem WHERE id = ?", id);
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    public List<Personagem> listarPorUniverso(int universoId) throws SQLException {
        return consultar("SELECT * FROM personagem WHERE universo_id = ? ORDER BY id", universoId);
    }

    public List<Personagem> listarHerois() throws SQLException {
        return consultar("SELECT * FROM personagem WHERE tipo = 'HEROI' ORDER BY nome", null);
    }

    public List<Personagem> listarViloesPorHeroi(int heroiId) throws SQLException {
        return consultar("SELECT * FROM personagem WHERE tipo = 'VILAO' AND heroi_rival_id = ? ORDER BY nome", heroiId);
    }

    public void atualizar(Personagem personagem) throws SQLException {
        validarVilao(personagem);

        String sql = "UPDATE personagem SET nome = ?, codinome = ?, idade = ?, habilidade_especial = ?, tipo = ?, equipe = ?, nivel_ameaca = ?, objetivo = ?, universo_id = ? WHERE id = ?";
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherComando(comando, personagem);
            comando.setInt(10, personagem.getId());

            if (comando.executeUpdate() == 0) {
                throw new SQLException("Personagem não encontrado.");
            }
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM personagem WHERE id = ?";
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            if (comando.executeUpdate() == 0) {
                throw new SQLException("Personagem não encontrado.");
            }
        }
    }

    private void validarVilao(Personagem personagem) throws SQLException {
        if (personagem instanceof Vilao vilao) {
            HeroiAranha heroi = vilao.getHeroiRival();

            if (heroi == null || heroi.getId() == null) {
                throw new SQLException("Todo vilão precisa ter um herói rival cadastrado.");
            }

            if (!heroi.getUniverso().getId().equals(personagem.getUniverso().getId())) {
                throw new SQLException("O herói rival e o vilão devem pertencer ao mesmo universo.");
            }

            Personagem heroiCadastrado = buscarPorId(heroi.getId());

            if (!(heroiCadastrado instanceof HeroiAranha)) {
                throw new SQLException("O herói rival selecionado não é válido.");
            }
        }
    }

    private void preencherComando(PreparedStatement comando, Personagem personagem) throws SQLException {
        comando.setString(1, personagem.getNome());
        comando.setString(2, personagem.getCodinome());
        comando.setInt(3, personagem.getIdade());
        comando.setString(4, personagem.getHabilidadeEspecial());
        comando.setString(5, personagem.getTipo().name());

        if (personagem instanceof HeroiAranha heroi) {
            comando.setString(6, heroi.getEquipe());
            comando.setNull(7, Types.VARCHAR);
            comando.setNull(8, Types.VARCHAR);
            comando.setNull(10, Types.INTEGER);
        } else if (personagem instanceof Vilao vilao) {
            comando.setNull(6, Types.VARCHAR);
            comando.setString(7, vilao.getNivelAmeaca().name());
            comando.setString(8, vilao.getObjetivo());
            comando.setInt(10, vilao.getHeroiRival().getId());
        } else {
            throw new SQLException("Tipo de personagem não reconhecido.");
        }
        comando.setInt(9, personagem.getUniverso().getId());
    }

    private List<Personagem> consultar(String sql, Object parametro) throws SQLException {
        List<Personagem> personagens = new ArrayList<>();
        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            if (parametro instanceof String texto) {
                comando.setString(1, texto);
            } else if (parametro instanceof Integer numero) {
                comando.setInt(1, numero);
            }

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    personagens.add(mapearPersonagem(resultado));
                }
            }
        }
        return personagens;
    }

    private Personagem mapearPersonagem(ResultSet resultado) throws SQLException {
        Integer universoId = resultado.getInt("universo_id");
        Universo universo = universoDAO.buscarPorId(universoId);
        if (universo == null) {
            throw new SQLException("O universo do personagem não foi encontrado.");
        }

        Integer id = resultado.getInt("id");
        String nome = resultado.getString("nome");
        String codinome = resultado.getString("codinome");
        Integer idade = resultado.getInt("idade");
        String habilidade = resultado.getString("habilidade_especial");

        TipoPersonagem tipo = TipoPersonagem.valueOf(resultado.getString("tipo"));

        if (tipo == TipoPersonagem.HEROI) {
            return new HeroiAranha(id, nome, codinome, idade, habilidade, universo, resultado.getString("equipe"));
        }

        NivelAmeaca nivel = NivelAmeaca.valueOf(resultado.getString("nivel_ameaca"));

        int heroiRivalId = resultado.getInt("heroi_rival_id");
        HeroiAranha heroiRival = null;

        if (!resultado.wasNull()) {
            Personagem rival = buscarHeroiSemRelacionamento(heroiRivalId);

            if (rival instanceof HeroiAranha heroi) {
                heroiRival = heroi;
            }
        }

        return new Vilao(id, nome, codinome, idade, habilidade, universo, nivel, resultado.getString("objetivo"), heroiRival);
    }

    private Personagem buscarHeroiSemRelacionamento(int id) throws SQLException {
        String sql = "SELECT * FROM personagem WHERE id = ? AND tipo = 'HEROI'";

        try (Connection conexao = Conexao.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }

                Universo universo = universoDAO.buscarPorId(resultado.getInt("universo_id"));

                return new HeroiAranha(resultado.getInt("id"), resultado.getString("nome"), resultado.getString("codinome"), resultado.getInt("idade"), resultado.getString("habilidade_especial"), universo, resultado.getString("equipe"));
            }
        }
    }
}