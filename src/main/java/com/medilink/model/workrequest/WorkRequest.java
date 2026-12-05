package com.medilink.model.workrequest;

import com.medilink.model.Identifiable;
import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.Status;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Base class for every message that moves work between organizations.
 * Each subclass defines its own allowed status transitions, so an
 * illegal move (for example REJECTED -> SHIPPED) is impossible.
 */
public abstract class WorkRequest implements Identifiable {
    private int id;
    private Status status = Status.PENDING;
    private Integer senderId;
    private int receiverOrgId;
    private Integer resolverId;
    private int medicineId;
    private int quantity;
    private String message;
    private String resolutionNote;
    private Integer parentRequestId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Display fields filled by joins in WorkRequestDAO
    private String senderName;
    private String receiverOrgName;
    private String resolverName;
    private String medicineName;

    protected WorkRequest() { }

    public abstract RequestType getType();

    /** Statuses this request may move to from the given status. */
    protected abstract Set<Status> nextStatuses(Status from);

    public boolean canTransitionTo(Status next) {
        return nextStatuses(status).contains(next);
    }

    /** Moves the request forward, refusing illegal transitions. */
    public void transitionTo(Status next) {
        if (!canTransitionTo(next)) {
            throw new IllegalStateException("A " + getType().getDisplayName()
                    + " request cannot move from " + status.getDisplayName()
                    + " to " + next.getDisplayName() + ".");
        }
        this.status = next;
    }

    /** Statuses the UI can offer as buttons right now. */
    public Set<Status> getAvailableActions() { return nextStatuses(status); }

    /** False once the request has reached a final status. */
    public boolean isOpen() { return !nextStatuses(status).isEmpty(); }

    public boolean isCrossEnterprise() { return getType().isCrossEnterprise(); }

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }

    public Status getStatus() { return status; }

    /** For WorkRequestDAO only: restores the saved status without validation. */
    public void loadStatus(Status status) { this.status = status; }

    public Integer getSenderId() { return senderId; }
    public void setSenderId(Integer senderId) { this.senderId = senderId; }

    public int getReceiverOrgId() { return receiverOrgId; }
    public void setReceiverOrgId(int receiverOrgId) { this.receiverOrgId = receiverOrgId; }

    public Integer getResolverId() { return resolverId; }
    public void setResolverId(Integer resolverId) { this.resolverId = resolverId; }

    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");
        this.quantity = quantity;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; }

    public Integer getParentRequestId() { return parentRequestId; }
    public void setParentRequestId(Integer parentRequestId) { this.parentRequestId = parentRequestId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getReceiverOrgName() { return receiverOrgName; }
    public void setReceiverOrgName(String receiverOrgName) { this.receiverOrgName = receiverOrgName; }

    public String getResolverName() { return resolverName; }
    public void setResolverName(String resolverName) { this.resolverName = resolverName; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    @Override
    public String toString() {
        return "#" + id + " " + getType().getDisplayName() + " - " + medicineName
                + " x" + quantity + " [" + status.getDisplayName() + "]";
    }
}
