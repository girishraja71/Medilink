package com.medilink.model.workrequest;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.Status;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/** Step 1 (internal): Pharmacist asks the Pharmacy Admin to approve a purchase. */
public class PurchaseApprovalRequest extends WorkRequest {

    private static final Map<Status, Set<Status>> TRANSITIONS = new EnumMap<>(Status.class);
    static {
        TRANSITIONS.put(Status.PENDING, Set.of(Status.APPROVED, Status.REJECTED));
    }

    @Override
    public RequestType getType() { return RequestType.PURCHASE_APPROVAL; }

    @Override
    protected Set<Status> nextStatuses(Status from) {
        return TRANSITIONS.getOrDefault(from, Set.of());
    }
}
