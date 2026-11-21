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
    private static final String ARQUIVO_CONFIG = "db.properties";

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

    private static Map<String, Object> carregarCredenciais() {
        Properties arquivo = lerArquivo();

        String url = valor("DB_URL", arquivo, "db.url");
        String usuario = valor("DB_USER", arquivo, "db.user");
        String senha = valor("DB_PASSWORD", arquivo, "db.password");

        if (usuario == null || senha == null) {
            throw new IllegalStateException(
                    "Credenciais do banco não encontradas. Copie db.properties.example para "
                            + "db.properties e preencha usuário e senha (ou defina DB_USER e DB_PASSWORD).\n"
                            + "Procurado em: " + Path.of("").toAbsolutePath() + " e nas pastas acima dela.");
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
        Path pasta = Path.of("").toAbsolutePath();
        while (pasta != null) {
            Path arquivo = pasta.resolve(ARQUIVO_CONFIG);
            if (Files.exists(arquivo)) {
                try (InputStream in = Files.newInputStream(arquivo)) {
                    props.load(in);
                } catch (IOException e) {
                    throw new IllegalStateException("Erro ao ler " + arquivo + ": " + e.getMessage(), e);
                }
                return props;
            }
            pasta = pasta.getParent();
        }
        return props;
    }

    private static String valor(String variavelAmbiente, Properties arquivo, String chave) {
        String env = System.getenv(variavelAmbiente);
        return env != null ? env : arquivo.getProperty(chave);
    }
}
