package com.example.gymwebapp.dto;

import com.example.gymwebapp.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminCreateUserDto {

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

    @Pattern(regexp = "^$|^[0-9+\\-\\s()]{7,25}$", message = "Podaj poprawny numer telefonu")
    private String phone;

    @NotBlank(message = "Hasło jest wymagane")
    @Size(min = 4, max = 100, message = "Hasło musi mieć co najmniej 4 znaki")
    private String password;

    @NotNull(message = "Wybierz rolę użytkownika")
    private Role role = Role.ROLE_USER;

    @Size(max = 150, message = "Specjalizacja może mieć maksymalnie 150 znaków")
    private String specialization;

    @Size(max = 2000, message = "Opis może mieć maksymalnie 2000 znaków")
    private String bio;
}
