package com.montemor.helpdesk_api.controller;

import com.montemor.helpdesk_api.business.ChamadoBusiness;
import com.montemor.helpdesk_api.model.Chamado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController

public class ChamadoController {

    @Autowired
    private ChamadoBusiness chamadoBusiness;

    @GetMapping("/chamados")
    public List<Chamado> listar() {
        return chamadoBusiness.listar();
    }

    @PostMapping("/chamados")
    public Chamado cadastrar(@RequestBody Chamado chamado) {
        return chamadoBusiness.cadastrar(chamado);
    }


}
