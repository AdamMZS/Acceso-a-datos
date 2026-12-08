package org.example.dto;


import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"id", "fecha", "responsable", "cantidad", "equipoId", "equipoNombre"})
public class ComprasCsvDto {
    private Long id;
    private LocalDate fecha;
    private String responsable;
    private Integer cantidad;
    private Long equipoId;
    private String equipoNombre;
}
