package com.example.orchestrateur;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.orchestrateur.repository.VoyageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrchestrateurApplicationTests {

    @Autowired
    private VoyageRepository voyageRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void demarreEtChargeLeVoyageDeDemonstration() {
        assertEquals(1, voyageRepository.count());
    }

    @Test
    void genereEtRetourneLeCorrelationIdQuandLeHeaderNestPasFourni() throws Exception {
        mockMvc.perform(get("/api/v1/voyages"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Correlation-ID"));
    }
}
