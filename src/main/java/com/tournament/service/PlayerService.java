package com.tournament.service;

import com.tournament.dto.*;
import com.tournament.entity.*;
import com.tournament.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlayerService {
    private final PlayerRepository playerRepository;

    public List<Player> findAll() {
        return playerRepository.findAll();
    }

    public Player findById(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Player not found"));
    }

    public Player create(PlayerDTO dto) {
        if (playerRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        Player player = Player.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .country(dto.getCountry())
                .build();
        return playerRepository.save(player);
    }

    public Player update(Long id, PlayerDTO dto) {
        Player player = findById(id);
        player.setName(dto.getName());
        player.setEmail(dto.getEmail());
        player.setCountry(dto.getCountry());
        return playerRepository.save(player);
    }

    public void delete(Long id) {
        playerRepository.deleteById(id);
    }
}
