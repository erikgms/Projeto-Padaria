package Model;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexao {

    // Lê as configurações do arquivo config.properties (na raiz do projeto).
    // Se o arquivo não existir, usa os valores padrão abaixo.
    private static Properties carregarConfig() {
        Properties config = new Properties();
        try (FileInputStream entrada = new FileInputStream("config.properties")) {
            config.load(entrada);
        } catch (Exception e) {
            System.out.println("config.properties não encontrado. Usando valores padrão.");
        }
        return config;
    }

    public static Connection conectar() throws SQLException {
        Properties config = carregarConfig();

        String host = config.getProperty("db.host", "localhost");
        String porta = config.getProperty("db.port", "1433");
        String banco = config.getProperty("db.name", "PadariaLID");
        String usuario = config.getProperty("db.user", "sa");
        String senha = config.getProperty("db.password", "");

        String url = "jdbc:sqlserver://" + host + ":" + porta + ";"
                + "databaseName=" + banco + ";"
                + "encrypt=true;"
                + "trustServerCertificate=true;";

        return DriverManager.getConnection(url, usuario, senha);
    }
}
