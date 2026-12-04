package com.example.gymwebapp.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDto {

    @NotNull(message = "Wybierz ocenę w skali 1–5")
    @Min(value = 1, message = "Minimalna ocena to 1 gwiazdka")
    @Max(value = 5, message = "Maksymalna ocena to 5 gwiazdek")
    private Integer rating = 5;

    @NotBlank(message = "Wpisz treść opinii")
    @Size(min = 5, max = 1500, message = "Opinia musi zawierać od 5 do 1500 znaków")
    private String content;
}
