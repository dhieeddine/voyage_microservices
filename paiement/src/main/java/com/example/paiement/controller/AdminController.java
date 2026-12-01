package com.example.paiement.controller;

import com.example.paiement.dto.PaiementResponse;
import com.example.paiement.service.PaiementService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/paiements")
public class AdminController {

    private final PaiementService paiementService;

    public AdminController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @PostMapping("/{id}/fail")
    public PaiementResponse forcerEchec(@PathVariable Long id) {
        return paiementService.forcerEchec(id);
    }
}
