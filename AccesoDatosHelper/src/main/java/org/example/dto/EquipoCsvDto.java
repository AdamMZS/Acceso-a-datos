package org.example.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"id","nombre","categoria","disponible"})
public class EquipoCsvDto {
    private Long id;
    private String nombre;
    private String categoria;
    private Boolean disponible;
}
