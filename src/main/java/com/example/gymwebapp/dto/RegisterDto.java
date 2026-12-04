package com.example.gymwebapp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterDto {

    @NotBlank(message = "Imię jest wymagane")
    @Size(min = 2, max = 60, message = "Imię musi mieć od 2 do 60 znaków")
    private String firstName;

    @NotBlank(message = "Nazwisko jest wymagane")
    @Size(min = 2, max = 60, message = "Nazwisko musi mieć od 2 do 60 znaków")
    private String lastName;

    @NotBlank(message = "Adres e-mail jest wymagany")
    @Email(message = "Podaj poprawny format adresu e-mail")
    @Size(max = 120, message = "Adres e-mail jest zbyt długi")
    private String email;

    @Pattern(regexp = "^$|^[0-9+\\-\\s()]{7,25}$", message = "Podaj poprawny numer telefonu (7–25 znaków)")
    private String phone;

    @NotBlank(message = "Hasło jest wymagane")
    @Size(min = 5, max = 100, message = "Hasło musi mieć co najmniej 5 znaków")
    private String password;

    @NotBlank(message = "Potwierdzenie hasła jest wymagane")
    private String confirmPassword;
}
