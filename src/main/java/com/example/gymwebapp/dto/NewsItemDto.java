package com.example.gymwebapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewsItemDto {

    @NotBlank(message = "Tytuł wpisu jest wymagany")
    @Size(min = 3, max = 200, message = "Tytuł musi mieć od 3 do 200 znaków")
    private String title;

    @NotBlank(message = "Kategoria jest wymagana")
    @Size(max = 80, message = "Kategoria może mieć maksymalnie 80 znaków")
    private String category = "Oferta";

    @NotBlank(message = "Treść wpisu jest wymagana")
    @Size(min = 10, max = 3000, message = "Treść musi mieć od 10 do 3000 znaków")
    private String content;
}
