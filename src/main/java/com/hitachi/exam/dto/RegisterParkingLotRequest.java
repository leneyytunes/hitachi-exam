package com.hitachi.exam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RegisterParkingLotRequest(
        @NotBlank
        @Size(max = 50)
        String lotId,

        @NotBlank
        String location,

        @Positive
        int capacity
) {
}
