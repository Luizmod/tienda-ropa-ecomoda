package com.tienda.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "seguimiento_pedido")
public class SeguimientoPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_seguimiento")
    private Long idSeguimiento;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "id_pedido",
            nullable = false
    )
    private Pedido pedido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Pedido.Estado estado;

    @Column(length = 500)
    private String detalle;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @PrePersist
    public void inicializar() {

        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }

    public Long getIdSeguimiento() {
        return idSeguimiento;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public Pedido.Estado getEstado() {
        return estado;
    }

    public void setEstado(Pedido.Estado estado) {
        this.estado = estado;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
