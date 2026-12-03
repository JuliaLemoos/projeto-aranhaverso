package sptech.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
    private static final String URL_PADRAO = "jdbc:mysql://localhost:3306/aranhaverso?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    public static Connection conectar() throws SQLException {
        String url = valorOuPadrao("DB_URL", URL_PADRAO);
        String usuario = valorOuPadrao("DB_USER", "root");
        String senha = System.getenv("DB_PASSWORD");
        if (senha == null) senha = "";
        return DriverManager.getConnection(url, usuario, senha);
    }

    private static String valorOuPadrao(String variavel, String padrao) {
        String valor = System.getenv(variavel);
        return valor == null || valor.isBlank() ? padrao : valor;
    }
}