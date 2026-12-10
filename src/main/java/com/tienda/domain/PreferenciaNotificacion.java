package com.tienda.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.Data;

@Data
@Entity
@Table(name = "preferencia_notificacion")
public class PreferenciaNotificacion implements Serializable {

    private static final long serialVersionUID = 1L;

    @EmbeddedId
    private PreferenciaNotificacionId id;

    @Column(name = "activa", nullable = false)
    private boolean activa = true;
}
