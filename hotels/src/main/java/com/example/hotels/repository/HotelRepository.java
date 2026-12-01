package com.example.hotels.repository;

import com.example.hotels.domain.Hotel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findByVilleIgnoreCase(String ville);
}
