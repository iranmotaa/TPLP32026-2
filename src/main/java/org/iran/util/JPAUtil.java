package org.iran.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public final class JPAUtil {

    private static final String PERSISTENCE_UNIT = "SGE-PU";
    private static final Path ARQUIVO_CONFIG = Path.of("db.properties");

    private static final EntityManagerFactory FACTORY =
            Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, carregarCredenciais());

    private JPAUtil() {}

    public static EntityManager getEntityManager() {
        return FACTORY.createEntityManager();
    }

    public static void close() {
        if (FACTORY.isOpen()) {
            FACTORY.close();
        }
    }

    /**
     * Lê as credenciais do banco sem deixá-las no código-fonte.
     * Ordem de prioridade: variáveis de ambiente (DB_URL, DB_USER, DB_PASSWORD)
     * e, se não existirem, o arquivo db.properties (ignorado pelo Git).
     */
    private static Map<String, Object> carregarCredenciais() {
        Properties arquivo = lerArquivo();

        String url = valor("DB_URL", arquivo, "db.url");
        String usuario = valor("DB_USER", arquivo, "db.user");
        String senha = valor("DB_PASSWORD", arquivo, "db.password");

        if (usuario == null || senha == null) {
            throw new IllegalStateException(
                    "Credenciais do banco não encontradas. Copie db.properties.example para "
                            + "db.properties e preencha usuário e senha (ou defina DB_USER e DB_PASSWORD).");
        }

        Map<String, Object> props = new HashMap<>();
        props.put("jakarta.persistence.jdbc.user", usuario);
        props.put("jakarta.persistence.jdbc.password", senha);
        if (url != null && !url.isBlank()) {
            props.put("jakarta.persistence.jdbc.url", url);
        }
        return props;
    }

    private static Properties lerArquivo() {
        Properties props = new Properties();
        if (Files.exists(ARQUIVO_CONFIG)) {
            try (InputStream in = Files.newInputStream(ARQUIVO_CONFIG)) {
                props.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Erro ao ler db.properties: " + e.getMessage(), e);
            }
        }
        return props;
    }

    private static String valor(String variavelAmbiente, Properties arquivo, String chave) {
        String env = System.getenv(variavelAmbiente);
        return env != null ? env : arquivo.getProperty(chave);
    }
}
