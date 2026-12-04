package com.example.gymwebapp.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Role {
    ROLE_USER("Użytkownik"),
    ROLE_TRAINER("Trener personalny"),
    ROLE_ADMIN("Administrator");

    private final String displayName;
}
