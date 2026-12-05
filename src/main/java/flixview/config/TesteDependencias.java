package flixview.config;

import java.sql.Connection;
import java.sql.SQLException;

public class TesteDependencias {

    public static void main(String[] args) {

        try {
            Connection conexao = ConexaoBanco.conectar();

            System.out.println("Conexão com MySQL realizada com sucesso!");

            conexao.close();

        } catch (SQLException e) {
            System.out.println("Erro ao conectar com o banco: " + e.getMessage());
        }
    }
}