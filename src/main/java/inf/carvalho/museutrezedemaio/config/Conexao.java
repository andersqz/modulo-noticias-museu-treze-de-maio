package inf.carvalho.museutrezedemaio.config;

import com.sun.scenario.effect.impl.sw.sse.SSEBlend_SRC_OUTPeer;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexao {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = Conexao.class.getClassLoader().getResourceAsStream("db.properties")) {

            if (input == null) {
                throw new RuntimeException("Arquivo db.properties não encontrado!");
            }

            properties.load(input);

        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar as configurações.", e);
        }
    }

    public Connection getConexao() {

        try {
            String URL = properties.getProperty("db.url");
            String USER = properties.getProperty("db.user");
            String SENHA = properties.getProperty("db.password");
            System.out.println("Conexão realizada com sucesso!");
            return DriverManager.getConnection(URL, USER, SENHA);

        } catch (SQLException e) {
            System.out.println("Conexão falhou! " + e.getMessage());
            return null;
        }

    }
}
