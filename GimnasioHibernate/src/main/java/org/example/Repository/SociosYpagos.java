package org.example.Repository;

import org.example.models.Pago;
import org.example.models.Socio;

import java.util.List;

public record SociosYpagos(List<Socio> socios, List<Pago> pagos) {
}
