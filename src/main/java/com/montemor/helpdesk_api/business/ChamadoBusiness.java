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

        public boolean validarChamado(Chamado chamado) {
            if (chamado.getTitulo() == null || chamado.getTitulo().isBlank() ||
                        chamado.getDescricao() == null || chamado.getDescricao().isBlank() ||
                        chamado.getSolicitante() == null || chamado.getSolicitante().isBlank()){
                return false;
            }
            return true;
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

        public Chamado finalizar(int id){

            Chamado chamado = buscarPorId(id);

            // Verificar se o chamado não foi encontrado
            if (chamado == null){
                return null;
            }

            if(chamado.getStatus() ==  Status.FINALIZADO){
                throw new IllegalStateException("Chamado já foi finalizado");
            }

            // Finalizar o chamado caso esteja aberto
            if(chamado.getStatus() == Status.ABERTO){
                chamado.setStatus(Status.FINALIZADO);
            }

            // Retornar o objeto atualizado
            return chamado;
        }
}
