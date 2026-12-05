package com.medilink.model;

import java.time.LocalDateTime;

public final class Network implements Identifiable {
    private int id;
    private String name;
    private LocalDateTime createdAt;

    public Network() { }

    public Network(String name) { setName(name); }

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Network name is required.");
        }
        this.name = name.trim();
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() { return name; }
}
