package flixview.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConexaoBanco {

    private static final String HOST = System.getenv("DB_HOST");
    private static final String PORTA = System.getenv("DB_PORT");
    private static final String BANCO = System.getenv("DB_DATABASE");
    private static final String USUARIO = System.getenv("DB_USER");
    private static final String SENHA = System.getenv("DB_PASSWORD");

    public static Connection conectar() throws SQLException {

        List<String> ausentes = new ArrayList<>();

        exigirVariavel("DB_HOST", HOST, ausentes);
        exigirVariavel("DB_PORT", PORTA, ausentes);
        exigirVariavel("DB_DATABASE", BANCO, ausentes);
        exigirVariavel("DB_USER", USUARIO, ausentes);
        exigirVariavel("DB_PASSWORD", SENHA, ausentes);

        if (!ausentes.isEmpty()) {
            throw new SQLException(
                    "Variáveis de ambiente obrigatórias ausentes ou vazias: "
                            + String.join(", ", ausentes)
            );
        }

        String url = "jdbc:mysql://" + HOST + ":" + PORTA + "/" + BANCO;

        return DriverManager.getConnection(url, USUARIO, SENHA);
    }

    private static void exigirVariavel(
            String nome,
            String valor,
            List<String> ausentes
    ) {
        if (valor == null || valor.isBlank()) {
            ausentes.add(nome);
        }
    }
}
