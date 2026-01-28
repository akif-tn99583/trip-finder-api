package com.technonext.tripfinder.model.entity.base;

import com.technonext.tripfinder.utils.TsidGenerator;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@MappedSuperclass
public abstract class PublicIdEntity extends AuditableEntity {

    @Column(unique = true)
    private String pid;

    @PrePersist
    public void assignPublicId() {
        if (this.pid == null) {
            this.pid = TsidGenerator.getInstance().generate();
        }
    }
}