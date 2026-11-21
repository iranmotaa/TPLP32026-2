package org.iran.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
                            + "Procurado a partir de: " + pontosDePartida() + " (e nas pastas acima de cada uma).");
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
        Path arquivo = procurarArquivo();
        if (arquivo != null) {
            try (InputStream in = Files.newInputStream(arquivo)) {
                props.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Erro ao ler " + arquivo + ": " + e.getMessage(), e);
            }
        }
        return props;
    }

    private static Path procurarArquivo() {
        for (Path inicio : pontosDePartida()) {
            for (Path pasta = inicio; pasta != null; pasta = pasta.getParent()) {
                Path arquivo = pasta.resolve(ARQUIVO_CONFIG);
                if (Files.exists(arquivo)) {
                    return arquivo;
                }
            }
        }
        return null;
    }

    private static List<Path> pontosDePartida() {
        List<Path> pontos = new ArrayList<>();
        pontos.add(Path.of("").toAbsolutePath());
        try {
            pontos.add(Path.of(JPAUtil.class.getProtectionDomain().getCodeSource().getLocation().toURI()));
        } catch (URISyntaxException | RuntimeException e) {
        }
        return pontos;
    }

    private static String valor(String variavelAmbiente, Properties arquivo, String chave) {
        String env = System.getenv(variavelAmbiente);
        return env != null ? env : arquivo.getProperty(chave);
    }
}
