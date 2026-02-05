package com.jaimetorres.impuestos.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "impuestos")
public class Impuesto {

	@Id
	@Column(name = "sticker")
	private Long sticker;

	@Column(name = "fecha_movimiento", nullable = false)
	private LocalDate fechaMovimiento;

	@Column(name = "fecha_recaudo", nullable = false)
	private LocalDate fechaRecaudo;

	@Column(name = "tipo_horario", length = 1)
	private String tipoHorario;

	@Column(name = "nro_id")
	private Long nroId;

	@Column(name = "nro_form")
	private Long nroForm;

	@Column(name = "valor", precision = 15)
	private BigDecimal valor;

	public Impuesto() {
	}

	public Long getSticker() {
		return sticker;
	}

	public void setSticker(Long sticker) {
		this.sticker = sticker;
	}

	public LocalDate getFechaMovimiento() {
		return fechaMovimiento;
	}

	public void setFechaMovimiento(LocalDate fechaMovimiento) {
		this.fechaMovimiento = fechaMovimiento;
	}

	public LocalDate getFechaRecaudo() {
		return fechaRecaudo;
	}

	public void setFechaRecaudo(LocalDate fechaRecaudo) {
		this.fechaRecaudo = fechaRecaudo;
	}

	public String getTipoHorario() {
		return tipoHorario;
	}

	public void setTipoHorario(String tipoHorario) {
		this.tipoHorario = tipoHorario;
	}

	public Long getNroId() {
		return nroId;
	}

	public void setNroId(Long nroId) {
		this.nroId = nroId;
	}

	public Long getNroForm() {
		return nroForm;
	}

	public void setNroForm(Long nroForm) {
		this.nroForm = nroForm;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public void setValor(BigDecimal valor) {
		this.valor = valor;
	}
}
