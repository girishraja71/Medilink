package com.medilink.model.workrequest;

import com.medilink.model.enums.RequestType;

/** Factory pattern: builds the right WorkRequest subclass from its type. */
public final class WorkRequestFactory {
    private WorkRequestFactory() { }

    public static WorkRequest create(RequestType type) {
        return switch (type) {
            case PURCHASE_APPROVAL     -> new PurchaseApprovalRequest();
            case RESTOCK_ORDER         -> new RestockOrderRequest();
            case FULFILLMENT           -> new FulfillmentRequest();
            case DELIVERY_CONFIRMATION -> new DeliveryConfirmationRequest();
        };
    }
}
