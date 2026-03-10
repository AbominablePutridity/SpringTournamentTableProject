package com.tournament.service;

import com.tournament.dto.*;
import com.tournament.entity.*;
import com.tournament.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JudgeService {
    private final JudgeRepository judgeRepository;

    public List<Judge> findAll() {
        return judgeRepository.findAll();
    }

    public Judge findById(Long id) {
        return judgeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Judge not found"));
    }

    public Judge create(JudgeDTO dto) {
        if (judgeRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        if (dto.getLicenseNumber() != null && judgeRepository.existsByLicenseNumber(dto.getLicenseNumber())) {
            throw new RuntimeException("License number already exists");
        }

        Judge judge = Judge.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .licenseNumber(dto.getLicenseNumber())
                .build();
        return judgeRepository.save(judge);
    }

    public Judge update(Long id, JudgeDTO dto) {
        Judge judge = findById(id);
        judge.setName(dto.getName());
        judge.setEmail(dto.getEmail());
        judge.setLicenseNumber(dto.getLicenseNumber());
        return judgeRepository.save(judge);
    }

    public void delete(Long id) {
        judgeRepository.deleteById(id);
    }
}
