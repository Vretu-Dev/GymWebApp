package com.example.gymwebapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrainerProfileDto {

    @NotBlank(message = "Specjalizacja jest wymagana")
    @Size(min = 3, max = 150, message = "Specjalizacja musi mieć od 3 do 150 znaków")
    private String specialization;

    @NotBlank(message = "Opis trenera jest wymagany")
    @Size(min = 10, max = 2000, message = "Opis musi mieć od 10 do 2000 znaków")
    private String bio;
}
