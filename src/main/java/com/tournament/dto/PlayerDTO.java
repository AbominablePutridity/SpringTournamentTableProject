package com.tournament.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PlayerDTO {
    private Long id;
    @NotBlank
    private String name;
    @Email
    private String email;
    private String country;
}
