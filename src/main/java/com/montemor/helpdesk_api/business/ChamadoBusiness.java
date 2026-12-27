package com.montemor.helpdesk_api.business;

import com.montemor.helpdesk_api.model.Chamado;
import com.montemor.helpdesk_api.model.Status;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChamadoBusiness {
    private final List<Chamado> chamados = new ArrayList<>();
    private int proximoId = 1;

    public Chamado cadastrar(Chamado chamado) {
        chamado.setId(proximoId);
        proximoId++;
        chamado.setStatus(Status.ABERTO);
        chamados.add(chamado);
        return chamado;
    }

    public boolean validarChamado(Chamado chamado) {
        if (chamado.getTitulo() == null || chamado.getTitulo().isBlank() ||
                chamado.getDescricao() == null || chamado.getDescricao().isBlank() ||
                chamado.getSolicitante() == null || chamado.getSolicitante().isBlank()) {
            return false;
        }
        return true;
    }

    public List<Chamado> listar() {
        return chamados;
    }

    public Chamado buscarPorId(int id) {
        for (Chamado chamado : chamados) {
            if (chamado.getId() == id) {
                return chamado;
            }
        }

        return null;
    }

    public Chamado finalizar(int id) {
        Chamado chamado = buscarPorId(id);

        if (chamado == null) {
            return null;
        }

        if (chamado.getStatus() == Status.FINALIZADO) {
            throw new IllegalStateException("Chamado já foi finalizado");
        }

        chamado.setStatus(Status.FINALIZADO);

        return chamado;
    }
}
