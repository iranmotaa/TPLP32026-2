package org.iran.dao;

import org.iran.model.Evento;
import org.iran.util.Conexao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JpaEventoDAO implements EventoDAO {

    @Override
    public void inserir(Evento evento){
        String sql = "INSERT INTO eventos (nome, data, descricao) VALUES (?, ?, ?)";

        try (Connection conexao = Conexao.conectar(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1,evento.getNome());
            stmt.setObject(2, evento.getData());
            stmt.setString(3, evento.getDescricao());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir evento: ", e);
        }

    }

    @Override
    public List<Evento> listarTodos() {
        String sql = "SELECT * from eventos";
        List<Evento> lista = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Evento evento = new Evento();
                evento.setId(rs.getLong("id"));
                evento.setNome(rs.getString("nome"));
                evento.setData(rs.getObject("data", LocalDate.class));
                evento.setDescricao(rs.getString("descricao"));

                lista.add(evento);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar eventos: ", e);
        }

        return lista;
    }

    @Override
    public Evento buscarPorId(Long id) {
        String sql = "SELECT * FROM eventos "+
                     "WHERE id = ?";
        Evento evento = null;

        try (Connection conexao = Conexao.conectar(); PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    evento = new Evento();
                    evento.setId(rs.getLong("id"));
                    evento.setNome(rs.getString("nome"));
                    evento.setData(rs.getObject("data", LocalDate.class));
                    evento.setDescricao(rs.getString("descricao"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar evento: ", e);
        }

        return evento;
    }

    @Override
    public void alterar(Evento evento) {
        String sql = "UPDATE eventos SET nome = ?, data = ?, descricao = ? " +
                     "WHERE id = ?";

        try (Connection conexao = Conexao.conectar(); PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, evento.getNome());
            stmt.setObject(2, evento.getData());
            stmt.setString(3, evento.getDescricao());
            stmt.setLong(4, evento.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar evento: ", e);
        }
    }

    @Override
    public void excluir(Long id) {
        String sql = "DELETE FROM eventos "+
                     "WHERE id = ?";
        try (Connection conexao = Conexao.conectar(); PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir evento: ", e);
        }
    }
}
