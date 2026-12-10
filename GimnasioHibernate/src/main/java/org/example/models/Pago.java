package org.example.models;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "pago")
public class Pago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
private Date fecha;
private String concepto;
private Double importe;
@Column(name = "socio_id")
private int socioId;

}
