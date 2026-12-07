package com.medilink.dao;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.Status;
import com.medilink.model.workrequest.WorkRequest;
import com.medilink.model.workrequest.WorkRequestFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

public class WorkRequestDAO extends BaseDAO<WorkRequest> {

    @Override protected String tableName() { return "work_request"; }

    @Override
    protected String baseSelect() {
        return "SELECT t.*, s.full_name AS sender_name, o.name AS receiver_org_name, "
             + "r.full_name AS resolver_name, m.name AS medicine_name "
             + "FROM work_request t "
             + "LEFT JOIN user_account s ON t.sender_id = s.id "
             + "LEFT JOIN organization o ON t.receiver_org_id = o.id "
             + "LEFT JOIN user_account r ON t.resolver_id = r.id "
             + "LEFT JOIN medicine m ON t.medicine_id = m.id";
    }

    @Override
    protected WorkRequest mapRow(ResultSet rs) throws SQLException {
        WorkRequest w = WorkRequestFactory.create(RequestType.valueOf(rs.getString("type")));
        w.setId(rs.getInt("id"));
        w.loadStatus(Status.valueOf(rs.getString("status")));
        w.setSenderId(getNullableInt(rs, "sender_id"));
        w.setReceiverOrgId(rs.getInt("receiver_org_id"));
        w.setResolverId(getNullableInt(rs, "resolver_id"));
        w.setMedicineId(rs.getInt("medicine_id"));
        w.setQuantity(rs.getInt("quantity"));
        w.setMessage(rs.getString("message"));
        w.setResolutionNote(rs.getString("resolution_note"));
        w.setParentRequestId(getNullableInt(rs, "parent_request_id"));
        w.setCreatedAt(getDateTime(rs, "created_at"));
        w.setUpdatedAt(getDateTime(rs, "updated_at"));
        String sender = rs.getString("sender_name");
        w.setSenderName(sender == null ? "(deleted user)" : sender);
        w.setReceiverOrgName(rs.getString("receiver_org_name"));
        w.setResolverName(rs.getString("resolver_name"));
        w.setMedicineName(rs.getString("medicine_name"));
        return w;
    }

    @Override
    public WorkRequest create(WorkRequest w) {
        w.setId(insert("send the request",
                "INSERT INTO work_request (type, status, sender_id, receiver_org_id, medicine_id, "
              + "quantity, message, parent_request_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                w.getType(), w.getStatus(), w.getSenderId(), w.getReceiverOrgId(), w.getMedicineId(),
                w.getQuantity(), w.getMessage(), w.getParentRequestId()));
        return w;
    }

    @Override
    public boolean update(WorkRequest w) {
        return executeUpdate("update the request",
                "UPDATE work_request SET status = ?, resolver_id = ?, resolution_note = ?, "
              + "quantity = ?, message = ? WHERE id = ?",
                w.getStatus(), w.getResolverId(), w.getResolutionNote(),
                w.getQuantity(), w.getMessage(), w.getId()) > 0;
    }

    /**
     * Validates the move using the request's own transition rules, then saves it.
     * Throws IllegalStateException for an illegal move (nothing is saved).
     */
    public boolean updateStatus(WorkRequest w, Status next, int resolverId, String note) {
        w.transitionTo(next);
        w.setResolverId(resolverId);
        w.setResolutionNote(note);
        return update(w);
    }

    /** Inbox for an organization, newest first. */
    public List<WorkRequest> findByReceiverOrg(int organizationId) {
        return queryList("load the inbox",
                baseSelect() + " WHERE t.receiver_org_id = ? ORDER BY t.created_at DESC, t.id DESC", organizationId);
    }

    /** Requests a user has sent, newest first. */
    public List<WorkRequest> findBySender(int userId) {
        return queryList("load sent requests",
                baseSelect() + " WHERE t.sender_id = ? ORDER BY t.created_at DESC, t.id DESC", userId);
    }

    /** Every request sent from, or addressed to, any department of an enterprise. */
    public List<WorkRequest> findInvolvingEnterprise(int enterpriseId) {
        return queryList("load the order tracker",
                baseSelect() + " LEFT JOIN organization so ON s.organization_id = so.id"
              + " WHERE o.enterprise_id = ? OR so.enterprise_id = ?"
              + " ORDER BY t.created_at DESC, t.id DESC", enterpriseId, enterpriseId);
    }

    public List<WorkRequest> findByParent(int parentId) {
        return queryList("load follow-up requests",
                baseSelect() + " WHERE t.parent_request_id = ? ORDER BY t.id", parentId);
    }

    /** Every step of the order that this request belongs to, oldest first. */
    public List<WorkRequest> findChain(int requestId) {
        List<WorkRequest> chain = new ArrayList<>();
        Optional<WorkRequest> start = findById(requestId);
        if (start.isEmpty()) return chain;

        // Walk up to the first step (guard against bad data loops)
        WorkRequest root = start.get();
        for (int guard = 0; root.getParentRequestId() != null && guard < 50; guard++) {
            Optional<WorkRequest> parent = findById(root.getParentRequestId());
            if (parent.isEmpty()) break;
            root = parent.get();
        }

        // Walk down through every follow-up
        Deque<WorkRequest> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty() && chain.size() < 50) {
            WorkRequest current = queue.poll();
            chain.add(current);
            queue.addAll(findByParent(current.getId()));
        }
        chain.sort(Comparator.comparing(WorkRequest::getId));
        return chain;
    }
}
