package com.example.test_student_management.model;

import java.time.LocalDateTime;

public class LostFoundItem {

    private int           id;
    private String        itemName;
    private String        description;
    private String        category;
    private String        status;          // lost | found | claimed
    private String        location;
    private String        reportedBy;      // student_number
    private LocalDateTime reportedAt;
    private String        claimedBy;       // student_number (nullable)
    private LocalDateTime claimedAt;       // nullable
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public LostFoundItem() {}

    public LostFoundItem(int id, String itemName, String description, String category,
                         String status, String location, String reportedBy,
                         LocalDateTime reportedAt, String claimedBy,
                         LocalDateTime claimedAt, LocalDateTime createdAt,
                         LocalDateTime updatedAt) {
        this.id          = id;
        this.itemName    = itemName;
        this.description = description;
        this.category    = category;
        this.status      = status;
        this.location    = location;
        this.reportedBy  = reportedBy;
        this.reportedAt  = reportedAt;
        this.claimedBy   = claimedBy;
        this.claimedAt   = claimedAt;
        this.createdAt   = createdAt;
        this.updatedAt   = updatedAt;
    }

    // ── Getters ──────────────────────────────────────────────
    public int           getId()          { return id; }
    public String        getItemName()    { return itemName; }
    public String        getDescription() { return description; }
    public String        getCategory()    { return category; }
    public String        getStatus()      { return status; }
    public String        getLocation()    { return location; }
    public String        getReportedBy()  { return reportedBy; }
    public LocalDateTime getReportedAt()  { return reportedAt; }
    public String        getClaimedBy()   { return claimedBy; }
    public LocalDateTime getClaimedAt()   { return claimedAt; }
    public LocalDateTime getCreatedAt()   { return createdAt; }
    public LocalDateTime getUpdatedAt()   { return updatedAt; }

    // ── Setters ──────────────────────────────────────────────
    public void setId(int id)                            { this.id = id; }
    public void setItemName(String itemName)             { this.itemName = itemName; }
    public void setDescription(String description)       { this.description = description; }
    public void setCategory(String category)             { this.category = category; }
    public void setStatus(String status)                 { this.status = status; }
    public void setLocation(String location)             { this.location = location; }
    public void setReportedBy(String reportedBy)         { this.reportedBy = reportedBy; }
    public void setReportedAt(LocalDateTime reportedAt)  { this.reportedAt = reportedAt; }
    public void setClaimedBy(String claimedBy)           { this.claimedBy = claimedBy; }
    public void setClaimedAt(LocalDateTime claimedAt)    { this.claimedAt = claimedAt; }
    public void setCreatedAt(LocalDateTime createdAt)    { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)    { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "[" + status.toUpperCase() + "] " + itemName + " (" + category + ")";
    }
}
