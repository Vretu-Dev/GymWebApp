package com.example.gymwebapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PasswordChangeDto {

    @NotBlank(message = "Podaj obecne hasło")
    private String currentPassword;

    @NotBlank(message = "Podaj nowe hasło")
    @Size(min = 5, max = 100, message = "Nowe hasło musi mieć co najmniej 5 znaków")
    private String newPassword;

    @NotBlank(message = "Potwierdź nowe hasło")
    private String confirmNewPassword;
}
