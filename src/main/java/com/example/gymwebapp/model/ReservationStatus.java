package com.example.gymwebapp.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReservationStatus {
    OCZEKUJACA("OCZEKUJĄCA", "warning"),
    ZAAKCEPTOWANA("ZAAKCEPTOWANA", "success"),
    ODRZUCONA("ODRZUCONA", "danger");

    private final String displayName;
    private final String badgeColor;
}
