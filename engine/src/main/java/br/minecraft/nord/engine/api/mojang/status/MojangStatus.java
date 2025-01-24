package br.minecraft.nord.engine.api.mojang.status;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MojangStatus {

    FAILED("Falha na verificação"),
    OK("Verificação concluída"),
    UNKNOWN("Causa desconhecida");

    private final String message;
}
