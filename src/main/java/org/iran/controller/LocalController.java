package org.iran.controller;

import org.iran.dao.local.JpaLocalDAO;
import org.iran.dao.local.LocalDAO;
import org.iran.dto.local.LocalDTO;
import org.iran.dto.local.LocalResponseDTO;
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
            return resposta(null, "Falha na Inserção: " + erro);
        }

        Local local = mapper.dtoToEntity(dto);
        try {
            dao.inserir(local);
            return resposta(local, "Inserção Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, "Falha na Inserção: " + e.getMessage());
        }
    }

    public LocalResponseDTO update(LocalDTO dto) {
        if (dto.getId() == null) {
            return resposta(null, "Falha na Alteração: id é obrigatório");
        }
        String erro = validar(dto);
        if (erro != null) {
            return resposta(null, "Falha na Alteração: " + erro);
        }

        try {
            if (dao.buscarPorId(dto.getId()) == null) {
                return resposta(null, "Falha na Alteração: local não encontrado");
            }
            Local local = mapper.dtoToEntity(dto);
            dao.alterar(local);
            return resposta(local, "Alteração Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, "Falha na Alteração: " + e.getMessage());
        }
    }

    public LocalResponseDTO delete(Long id) {
        try {
            if (id == null || dao.buscarPorId(id) == null) {
                return resposta(null, "Falha na Exclusão: local não encontrado");
            }
            if (dao.possuiEventos(id)) {
                return resposta(null, "Falha na Exclusão: local possui eventos vinculados");
            }
            dao.excluir(id);
            LocalResponseDTO rdto = new LocalResponseDTO();
            rdto.setId(id);
            rdto.setMensagem("Exclusão Realizada com Sucesso!");
            return rdto;
        } catch (RuntimeException e) {
            return resposta(null, "Falha na Exclusão: " + e.getMessage());
        }
    }

    public LocalDTO findById(Long id) {
        Local local = dao.buscarPorId(id);
        return local == null ? null : mapper.entityToDto(local);
    }

    public List<LocalDTO> findAll() {
        List<LocalDTO> dtos = new ArrayList<>();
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

    private LocalResponseDTO resposta(Local local, String mensagem) {
        LocalResponseDTO rdto = local == null ? new LocalResponseDTO() : mapper.entityToResponseDto(local);
        rdto.setMensagem(mensagem);
        return rdto;
    }
}
