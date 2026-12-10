package org.example.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "PAGO")
public class Pago {
    @Id
    private Long id;
private Date fecha;
private String concepto;
private int socioId;

}
