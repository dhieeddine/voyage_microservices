package com.enit.vols.controller;

import com.enit.vols.dto.VolRequest;
import com.enit.vols.dto.VolResponse;
import com.enit.vols.service.VolService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/vols")
public class VolController {

    private final VolService volService;

    public VolController(VolService volService) {
        this.volService = volService;
    }

    @GetMapping
    public List<VolResponse> rechercher(
            @RequestParam(required = false) String depart,
            @RequestParam(required = false) String destination) {
        return volService.rechercher(depart, destination);
    }

    @GetMapping("/{id}")
    public VolResponse obtenirParId(@PathVariable Long id) {
        return volService.obtenirParId(id);
    }

    @PostMapping
    public ResponseEntity<VolResponse> creer(@Valid @RequestBody VolRequest request) {
        VolResponse response = volService.creer(request);
        return ResponseEntity.created(URI.create("/api/v1/vols/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public VolResponse modifier(@PathVariable Long id, @Valid @RequestBody VolRequest request) {
        return volService.modifier(id, request);
    }
}
