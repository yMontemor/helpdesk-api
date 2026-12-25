package com.montemor.helpdesk_api.controller;

import com.montemor.helpdesk_api.business.ChamadoBusiness;
import com.montemor.helpdesk_api.model.Chamado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<Chamado> cadastrar(@RequestBody Chamado chamado) {
        if (!chamadoBusiness.validarChamado(chamado)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.status(201).body(chamadoBusiness.cadastrar(chamado));
    }

    @GetMapping("/chamados/{id}")
    public ResponseEntity<Chamado> buscarPorId(@PathVariable int id) {
        Chamado chamado = chamadoBusiness.buscarPorId(id);

        if (chamado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(chamado);
    }

    @PatchMapping("/chamados/{id}/finalizar")
    public ResponseEntity<Chamado> finalizar(@PathVariable int id) {

        try {
            Chamado chamado = chamadoBusiness.finalizar(id);
            if (chamado == null){
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(chamado);

        } catch (IllegalStateException e) {

            return ResponseEntity.status(409).build();
        }
    }

}
