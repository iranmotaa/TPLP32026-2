package org.iran;

import org.iran.controller.EventoController;
import org.iran.controller.LocalController;
import org.iran.controller.ParticipanteController;
import org.iran.dto.evento.EventoDTO;
import org.iran.dto.evento.EventoResponseDTO;
import org.iran.dto.local.LocalDTO;
import org.iran.dto.local.LocalResponseDTO;
import org.iran.dto.participante.ParticipanteDTO;
import org.iran.dto.participante.ParticipanteResponseDTO;
import org.iran.util.JPAUtil;

public class Main {
    public static void main(String[] args) {
        try {
            LocalController lc = new LocalController();
            EventoController ec = new EventoController();
            ParticipanteController pc = new ParticipanteController();

            LocalDTO local = new LocalDTO();
            local.setNome("Auditório Central");
            local.setCapacidade(200);
            local.setEndereco("Rua das Flores, 100");
            LocalResponseDTO lrdto = lc.add(local);
            System.out.println(lrdto.getId() + " - " + lrdto.getMensagem());

            EventoDTO evento = new EventoDTO();
            evento.setNome("Rock In Rio");
            evento.setData("14/09/2027");
            evento.setDescricao("Evento de Música");
            evento.setLocalId(lrdto.getId());
            EventoResponseDTO erdto = ec.add(evento);
            System.out.println(erdto.getId() + " - " + erdto.getMensagem());

            ParticipanteDTO participante = new ParticipanteDTO();
            participante.setNome("Maria Silva");
            participante.setEmail("maria@email.com");
            participante.setTelefone("67999990000");
            participante.setCredencialCodigo("CRED-" + System.currentTimeMillis());
            participante.setCredencialTipo("PARTICIPANTE");
            ParticipanteResponseDTO prdto = pc.add(participante);
            System.out.println(prdto.getId() + " - " + prdto.getMensagem());

            lc.findAll().forEach(l -> System.out.println("Local: " + l.getId() + " | " + l.getNome()));
            ec.findAll().forEach(e -> System.out.println(
                    "Evento: " + e.getId() + " | " + e.getNome() + " | " + e.getData() + " | " + e.getLocalNome()));
            pc.findAll().forEach(p -> System.out.println(
                    "Participante: " + p.getId() + " | " + p.getNome() + " | " + p.getCredencialCodigo()));
        } finally {
            JPAUtil.close();
        }
    }
}
