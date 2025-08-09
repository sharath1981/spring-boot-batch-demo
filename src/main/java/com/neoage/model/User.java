package com.neoage.model;

import lombok.Builder;

@Builder
public record User(
        Long id,
        String name,
        String email
) {
}
