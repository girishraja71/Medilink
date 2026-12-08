package com.medilink.model.workrequest;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.Status;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * Step 3 (internal): Supplier Admin assigns an accepted order to the warehouse.
 * Pending -> In Progress (packing) -> Shipped -> Completed (pharmacy confirmed).
 * It can be rejected while packing (no stock) or after shipping (delivery refused).
 */
public class FulfillmentRequest extends WorkRequest {

    private static final Map<Status, Set<Status>> TRANSITIONS = new EnumMap<>(Status.class);
    static {
        TRANSITIONS.put(Status.PENDING, Set.of(Status.IN_PROGRESS, Status.REJECTED));
        TRANSITIONS.put(Status.IN_PROGRESS, Set.of(Status.SHIPPED, Status.REJECTED));
        TRANSITIONS.put(Status.SHIPPED, Set.of(Status.COMPLETED, Status.REJECTED));
    }

    @Override
    public RequestType getType() { return RequestType.FULFILLMENT; }

    @Override
    protected Set<Status> nextStatuses(Status from) {
        return TRANSITIONS.getOrDefault(from, Set.of());
    }
}
