package net.server.lands.engine.api.store.payment.objects.state;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentState {

    PENDING("Aguardando pagamento"),
    APPROVED("Aprovado"),
    CANCELLED("Cancelado");

    private final String name;
}
