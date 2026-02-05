package com.jaimetorres.impuestos.dto;

import java.math.BigDecimal;

public class ConsolidadoDTO {
	private Long cantidad;
	private BigDecimal sumaTotal;

	public ConsolidadoDTO(Long cantidad, BigDecimal sumaTotal) {
		this.cantidad = cantidad;
		this.sumaTotal = sumaTotal;
	}

	public Long getCantidad() {
		return cantidad;
	}

	public void setCantidad(Long cantidad) {
		this.cantidad = cantidad;
	}

	public BigDecimal getSumaTotal() {
		return sumaTotal;
	}

	public void setSumaTotal(BigDecimal sumaTotal) {
		this.sumaTotal = sumaTotal;
	}
}
