package org.example.ems.DTO;
public record AuthResponseDTO(String accessToken, String tokenType, long expiresIn, AuthUserDTO user) {}
