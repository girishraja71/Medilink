package com.medilink.model.workrequest;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.Status;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/** Step 4 (cross-enterprise): Warehouse ships; the Pharmacist confirms or refuses receipt. */
public class DeliveryConfirmationRequest extends WorkRequest {

    private static final Map<Status, Set<Status>> TRANSITIONS = new EnumMap<>(Status.class);
    static {
        TRANSITIONS.put(Status.PENDING, Set.of(Status.COMPLETED, Status.REJECTED));
    }

    @Override
    public RequestType getType() { return RequestType.DELIVERY_CONFIRMATION; }

    @Override
    protected Set<Status> nextStatuses(Status from) {
        return TRANSITIONS.getOrDefault(from, Set.of());
    }
}
