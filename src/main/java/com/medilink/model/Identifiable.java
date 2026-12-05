package com.medilink.model;

/** Anything stored in the database with an auto-generated integer id. */
public interface Identifiable {
    int getId();
    void setId(int id);
}
