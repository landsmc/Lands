package br.lands.dev.engine.api.store.payment;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.store.payment.objects.product.PaymentProduct;
import br.lands.dev.engine.api.store.payment.objects.state.PaymentState;
import br.lands.dev.engine.backend.database.type.redis.message.list.payment.PaymentCancelledMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.payment.PaymentReceivedMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.command.AccountCommandProcessMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.server.ServerCommandMessage;
import br.lands.dev.engine.util.list.StringUtil;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@Setter
@Builder
public class Payment {

    @Builder.Default
    private final String id = StringUtil.generateExclusiveCode(6);

    private final UUID payerId;
    private final String productId;

    private String url, qrCode;

    private final double paidValue;

    @Builder.Default
    private String transactionId = "";

    @Builder.Default
    private PaymentState state = PaymentState.PENDING;

    @Builder.Default
    private final long createdAt = System.currentTimeMillis();

    @Builder.Default
    private long expiresAt = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(1);

    protected void save(String... fields) {
        for (String field : fields) {
            Engine.getPaymentData().update(this, field);
        }
    }

    public PaymentProduct getProduct() {
        return PaymentStore.getProduct(this.productId);
    }

    public void paid(String transactionId) {
        this.transactionId = transactionId;

        this.state = PaymentState.APPROVED;
        this.expiresAt = -1L;

        System.out.println("Pagamento aprovado : " + transactionId);
        System.out.println("Pagamento aprovado : " + this.payerId);

        // Enviar produto para jogador
        PaymentProduct product = getProduct();

        Account account = Engine.getAccountData().of(this.payerId);

        if (product != null && account != null)
            product.getCommands().forEach(command -> {
                command = command.replace("{player}", account.getName());

                new ServerCommandMessage(command, AccountCommandProcessMessage.CommandServerType.PROXY).submit();
            });

        new PaymentReceivedMessage(this).submit();

        save("transactionId", "state", "expiresAt");
    }

    public void cancel() {
        this.state = PaymentState.CANCELLED;
        this.expiresAt = -1L;

        new PaymentCancelledMessage(this).submit();

        save("state", "expiresAt");
    }

    public boolean hasExpired() {
        return expiresAt > -1L && expiresAt <= System.currentTimeMillis();
    }

    public void setState(PaymentState state) {
        this.state = state;
        save("state");
    }

    public boolean isState(PaymentState state) {
        return this.state.equals(state);
    }
}
