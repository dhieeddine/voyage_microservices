package com.example.hotels;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.hotels.repository.ChambreRepository;
import com.example.hotels.repository.HotelRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class HotelsApplicationTests {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private ChambreRepository chambreRepository;

    @Test
    void demarreEtChargeLesDonneesDeDemonstration() {
        assertEquals(3, hotelRepository.count());
        assertEquals(15, chambreRepository.count());
    }
}
