package com.example.gymwebapp.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MembershipStatus {
    AKTYWNY("AKTYWNY", "success"),
    WYGASLY("WYGASŁY", "danger"),
    BRAK("BRAK", "secondary");

    private final String displayName;
    private final String badgeColor;
}
