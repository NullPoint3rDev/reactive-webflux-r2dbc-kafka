package io.github.stanislavkrasilnikov.reactive.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table(name = "orders")
@Data
public class Order implements Persistable<String> {

    @Id
    private String orderId;

    @Column("amount")
    private Integer amount;

    @Column("created_at")
    private Instant createdAt;

    @Column("updated_at")
    private Instant updatedAt;

    /** Not persisted; set to true in service when creating so save() does INSERT. */
    @Transient
    @JsonIgnore
    private boolean newEntity = false;

    @Override
    @JsonIgnore
    public String getId() {
        return orderId;
    }

    @Override
    @JsonIgnore
    public boolean isNew() {
        return newEntity;
    }
}
