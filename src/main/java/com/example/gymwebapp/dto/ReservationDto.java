package com.example.gymwebapp.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationDto {

    @NotNull(message = "Wybierz trenera personalnego")
    private Long trainerId;

    @NotNull(message = "Wybierz datę treningu")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate trainingDate;

    @NotNull(message = "Wybierz godzinę treningu")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime trainingTime;

    @Size(max = 1000, message = "Notatka może zawierać maksymalnie 1000 znaków")
    private String clientNote;
}
