package com.montemor.helpdesk_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController

public class ChamadoController {

    @GetMapping
    public String estaNoAr(){
        return "HelpDesk API está funcionando!";
    }
}
