package org.iran.controller;

import org.iran.dao.local.JpaLocalDAO;
import org.iran.dao.local.LocalDAO;
import org.iran.dto.LocalDTO;
import org.iran.dto.LocalResponseDTO;
import org.iran.mapper.LocalMapper;
import org.iran.model.Local;

import java.util.ArrayList;
import java.util.List;

public class LocalController {

    private final LocalMapper mapper = new LocalMapper();
    private final LocalDAO dao = new JpaLocalDAO();

    public LocalResponseDTO add(LocalDTO dto) {
        String erro = validar(dto);
        if (erro != null) {
            return resposta(null, false, "Falha na Inserção: " + erro);
        }

        Local local = mapper.dtoToEntity(dto);
        try {
            dao.inserir(local);
            return resposta(local, true, "Inserção Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, false, "Falha na Inserção: " + e.getMessage());
        }
    }

    public LocalResponseDTO update(LocalDTO dto) {
        if (dto.getId() == null) {
            return resposta(null, false, "Falha na Alteração: id é obrigatório");
        }
        String erro = validar(dto);
        if (erro != null) {
            return resposta(null, false, "Falha na Alteração: " + erro);
        }

        try {
            if (dao.buscarPorId(dto.getId()) == null) {
                return resposta(null, false, "Falha na Alteração: local não encontrado");
            }
            Local local = mapper.dtoToEntity(dto);
            dao.alterar(local);
            return resposta(local, true, "Alteração Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, false, "Falha na Alteração: " + e.getMessage());
        }
    }

    public LocalResponseDTO remove(long id) {
        try {
            if (dao.buscarPorId(id) == null) {
                return resposta(null, false, "Falha na Exclusão: local não encontrado");
            }
            if (dao.possuiEventos(id)) {
                return resposta(null, false, "Falha na Exclusão: local possui eventos vinculados");
            }
            dao.excluir(id);
            LocalResponseDTO rdto = resposta(null, true, "Exclusão Realizada com Sucesso!");
            rdto.setId(id);
            return rdto;
        } catch (RuntimeException e) {
            return resposta(null, false, "Falha na Exclusão: " + e.getMessage());
        }
    }

    public LocalResponseDTO getById(long id) {
        Local local = dao.buscarPorId(id);
        return local == null ? null : mapper.entityToDto(local);
    }

    public List<LocalResponseDTO> getAll() {
        List<LocalResponseDTO> dtos = new ArrayList<>();
        for (Local local : dao.listarTodos()) {
            dtos.add(mapper.entityToDto(local));
        }
        return dtos;
    }

    private String validar(LocalDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            return "nome é obrigatório";
        }
        if (dto.getCapacidade() == null || dto.getCapacidade() <= 0) {
            return "capacidade deve ser maior que zero";
        }
        return null;
    }

    private LocalResponseDTO resposta(Local local, boolean sucesso, String mensagem) {
        LocalResponseDTO rdto = local == null ? new LocalResponseDTO() : mapper.entityToDto(local);
        rdto.setSucesso(sucesso);
        rdto.setMensagem(mensagem);
        return rdto;
    }
}
