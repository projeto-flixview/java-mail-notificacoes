
package flixview.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBanco {

    private static final String HOST = System.getenv("DB_HOST");
    private static final String PORTA = System.getenv("DB_PORT");
    private static final String BANCO = System.getenv("DB_NAME");
    private static final String USUARIO = System.getenv("DB_USER");
    private static final String SENHA = System.getenv("DB_PASSWORD");

    public static Connection conectar() throws SQLException {

        String url = "jdbc:mysql://" + HOST + ":" + PORTA + "/" + BANCO;

        return DriverManager.getConnection(url, USUARIO, SENHA);
    }
}
