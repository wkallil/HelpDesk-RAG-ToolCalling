package wkalil.backend.model;

import jakarta.persistence.*;
import wkalil.backend.model.enums.TicketStatus;
import wkalil.backend.model.enums.UrgencyLevel;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "tickets_open")
public class TicketOpen {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String suporteAgent;

    @Column(nullable = false)
    private String suporteAgentEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UrgencyLevel urgency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public TicketOpen() {
    }

    public TicketOpen(UUID id, String username, String email, String description, String suporteAgent, String suporteAgentEmail, UrgencyLevel urgency, TicketStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.description = description;
        this.suporteAgent = suporteAgent;
        this.suporteAgentEmail = suporteAgentEmail;
        this.urgency = urgency;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSuporteAgent() {
        return suporteAgent;
    }

    public void setSuporteAgent(String suporteAgent) {
        this.suporteAgent = suporteAgent;
    }

    public String getSuporteAgentEmail() {
        return suporteAgentEmail;
    }

    public void setSuporteAgentEmail(String suporteAgentEmail) {
        this.suporteAgentEmail = suporteAgentEmail;
    }

    public UrgencyLevel getUrgency() {
        return urgency;
    }

    public void setUrgency(UrgencyLevel urgency) {
        this.urgency = urgency;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TicketOpen that = (TicketOpen) o;
        return Objects.equals(getId(), that.getId()) && Objects.equals(getUsername(), that.getUsername()) && Objects.equals(getEmail(), that.getEmail()) && Objects.equals(getDescription(), that.getDescription()) && Objects.equals(getSuporteAgent(), that.getSuporteAgent()) && Objects.equals(getSuporteAgentEmail(), that.getSuporteAgentEmail()) && getUrgency() == that.getUrgency() && getStatus() == that.getStatus() && Objects.equals(getCreatedAt(), that.getCreatedAt()) && Objects.equals(getUpdatedAt(), that.getUpdatedAt());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getUsername(), getEmail(), getDescription(), getSuporteAgent(), getSuporteAgentEmail(), getUrgency(), getStatus(), getCreatedAt(), getUpdatedAt());
    }
}
