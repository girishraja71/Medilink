package com.medilink.model.workrequest;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.Status;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/** Step 2 (cross-enterprise): Pharmacy Admin sends an approved order to the supplier. */
public class RestockOrderRequest extends WorkRequest {

    private static final Map<Status, Set<Status>> TRANSITIONS = new EnumMap<>(Status.class);
    static {
        TRANSITIONS.put(Status.PENDING, Set.of(Status.APPROVED, Status.REJECTED));
        TRANSITIONS.put(Status.APPROVED, Set.of(Status.COMPLETED));
    }

    @Override
    public RequestType getType() { return RequestType.RESTOCK_ORDER; }

    @Override
    protected Set<Status> nextStatuses(Status from) {
        return TRANSITIONS.getOrDefault(from, Set.of());
    }
}
