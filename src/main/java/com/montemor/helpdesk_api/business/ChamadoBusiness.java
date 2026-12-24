package com.montemor.helpdesk_api.business;

import com.montemor.helpdesk_api.model.Chamado;
import com.montemor.helpdesk_api.model.Status;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service

public class ChamadoBusiness {
        private List<Chamado> chamados = new ArrayList<>();
        private int proximoId = 1;

        public Chamado cadastrar(Chamado chamado){
            // 1. Atribuir o proximoId ao chamado
            chamado.setId(proximoId);
            // 2. Incrementar o proximoId
            proximoId++;
            // 3. Definir o status inicial como ABERTO
            chamado.setStatus(Status.ABERTO);
            // 4. Adicionar o chamado à lista de chamados
            chamados.add(chamado);
            // 5. Retornar o chamado cadastrado
            return chamado;
        }

        public List<Chamado> listar(){
            return chamados;
        }

        public Chamado buscarPorId(int id){
            for (Chamado chamado : chamados) {
                if (chamado.getId() == id){
                    return chamado;
                }
            }

            return null;
        }

        public int finalizar(int id){
            return id;
        }
}
