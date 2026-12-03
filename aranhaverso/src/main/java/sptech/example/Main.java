package sptech.example;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try {
            try (var conexao = Conexao.conectar()) {
                System.out.println("Conexão com o banco Aranhaverso realizada com sucesso!");
            }
            new Menu().iniciar();
        } catch (SQLException e) {
            System.out.println("Não foi possível conectar ao MySQL.");
            System.out.println("Confira se o serviço está ativo, se o banco foi criado e se DB_USER/DB_PASSWORD estão configurados.");
            System.out.println("Detalhe: " + e.getMessage());
        }
    }
}