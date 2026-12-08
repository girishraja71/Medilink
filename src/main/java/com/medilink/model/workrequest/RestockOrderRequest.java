package com.medilink.model.workrequest;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.Status;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * Step 2 (cross-enterprise): Pharmacy Admin sends an approved order to the supplier.
 * It completes when the pharmacy receives the goods, or is rejected if the
 * supplier, the warehouse or the pharmacy stops it.
 */
public class RestockOrderRequest extends WorkRequest {

    private static final Map<Status, Set<Status>> TRANSITIONS = new EnumMap<>(Status.class);
    static {
        TRANSITIONS.put(Status.PENDING, Set.of(Status.APPROVED, Status.REJECTED));
        TRANSITIONS.put(Status.APPROVED, Set.of(Status.COMPLETED, Status.REJECTED));
    }

    @Override
    public RequestType getType() { return RequestType.RESTOCK_ORDER; }

    @Override
    protected Set<Status> nextStatuses(Status from) {
        return TRANSITIONS.getOrDefault(from, Set.of());
    }
}
