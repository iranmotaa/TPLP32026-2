package org.iran.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.iran.util.JPAUtil;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Implementação JPA do CRUD genérico. Os DAOs específicos herdam desta classe
 * e só escrevem o que for particular da entidade (ex.: consultas com JOIN FETCH).
 *
 * @param <T>  tipo da entidade
 * @param <ID> tipo da chave primária
 */
public abstract class JpaGenericDAO<T, ID> implements GenericDAO<T, ID> {

    private final Class<T> classe;

    protected JpaGenericDAO(Class<T> classe) {
        this.classe = classe;
    }

    @Override
    public void inserir(T entidade) {
        transacao("inserir", em -> em.persist(entidade));
    }

    @Override
    public List<T> listarTodos() {
        return consulta("listar", em -> {
            String nome = em.getMetamodel().entity(classe).getName();
            return em.createQuery("SELECT e FROM " + nome + " e", classe).getResultList();
        });
    }

    @Override
    public T buscarPorId(ID id) {
        return consulta("buscar", em -> em.find(classe, id));
    }

    @Override
    public void alterar(T entidade) {
        transacao("alterar", em -> em.merge(entidade));
    }

    @Override
    public void excluir(ID id) {
        transacao("excluir", em -> {
            T entidade = em.find(classe, id);
            if (entidade != null) {
                em.remove(entidade);
            }
        });
    }

    /** Executa uma operação de escrita em uma transação, com rollback em caso de erro. */
    protected void transacao(String operacao, Consumer<EntityManager> acao) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            acao.accept(em);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw erro(operacao, e);
        } finally {
            em.close();
        }
    }

    /** Executa uma consulta (somente leitura) e fecha o EntityManager ao final. */
    protected <R> R consulta(String operacao, Function<EntityManager, R> acao) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return acao.apply(em);
        } catch (RuntimeException e) {
            throw erro(operacao, e);
        } finally {
            em.close();
        }
    }

    private RuntimeException erro(String operacao, RuntimeException causa) {
        return new RuntimeException(
                "Erro ao " + operacao + " " + classe.getSimpleName().toLowerCase() + ": " + causa.getMessage(),
                causa);
    }
}
