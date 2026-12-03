package br.unitins.tp1.dto;

public record LoginResponseDTO(String token, String tipo, long expiresIn) {
}
