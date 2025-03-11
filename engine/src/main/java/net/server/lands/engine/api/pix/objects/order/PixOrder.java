package net.server.lands.engine.api.pix.objects.order;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.util.list.StringUtil;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class PixOrder {

    private final String id = StringUtil.generateExclusiveCode(6);

    private final UUID authorId;

    private final String product;
    private final double price;

    private String transactionId;

    private final long createdAt = System.currentTimeMillis();

    protected void save(String... fields) {
        for (String field : fields) {
            Engine.getPixData().updateOrder(this, field);
        }
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
        save("transactionId");
    }

    public boolean isValid() {
        return transactionId != null && !transactionId.isEmpty();
    }
}
