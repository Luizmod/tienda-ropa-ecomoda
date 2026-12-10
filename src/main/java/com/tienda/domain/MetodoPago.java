package com.tienda.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "metodo_pago")
@Getter
@Setter
@NoArgsConstructor
public class MetodoPago {
    public enum Tipo {
        TARJETA, SINPE_MOVIL, CONTRA_ENTREGA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_metodo_pago")
    private Long idMetodoPago;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Tipo tipo;

    @Column(length = 120)
    private String titular;

    @Column(name = "ultimos_cuatro", length = 4)
    private String ultimosCuatro;

    @Column(name = "telefono_sinpe", length = 20)
    private String telefonoSinpe;

    public MetodoPago(Usuario usuario) {
        this.usuario = usuario;
    }

    public void actualizar(Tipo tipo, String titular, String ultimosCuatro, String telefonoSinpe) {
        this.tipo = tipo;
        this.titular = tipo == Tipo.TARJETA ? titular : null;
        this.ultimosCuatro = tipo == Tipo.TARJETA ? ultimosCuatro : null;
        this.telefonoSinpe = tipo == Tipo.SINPE_MOVIL ? telefonoSinpe : null;
    }
}
