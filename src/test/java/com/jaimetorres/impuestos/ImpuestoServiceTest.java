package com.jaimetorres.impuestos;

import com.jaimetorres.impuestos.dto.ConsolidadoDTO;
import com.jaimetorres.impuestos.model.Impuesto;
import com.jaimetorres.impuestos.repository.ImpuestoRepository;
import com.jaimetorres.impuestos.service.ImpuestoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ImpuestoServiceTest {

	@Mock
	private ImpuestoRepository repository;

	@InjectMocks
	private ImpuestoService service;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void testConsultarPorFecha() {
		LocalDate fecha = LocalDate.of(2023, 5, 12);
		Impuesto imp1 = new Impuesto();
		imp1.setSticker(1001L);
		imp1.setFechaMovimiento(fecha);
		imp1.setFechaRecaudo(fecha.plusDays(1));
		imp1.setTipoHorario("A");
		imp1.setNroId(123456789L);
		imp1.setNroForm(100001L);
		imp1.setValor(new BigDecimal("50000"));

		Impuesto imp2 = new Impuesto();
		imp2.setSticker(1002L);
		imp2.setFechaMovimiento(fecha);
		imp2.setFechaRecaudo(fecha.plusDays(1));
		imp2.setTipoHorario("N");
		imp2.setNroId(987654321L);
		imp2.setNroForm(100002L);
		imp2.setValor(new BigDecimal("75000"));

		when(repository.findByFechaMovimiento(fecha)).thenReturn(Arrays.asList(imp1, imp2));

		List<Impuesto> resultado = service.consultarPorFecha(fecha);

		assertEquals(2, resultado.size());
		verify(repository, times(1)).findByFechaMovimiento(fecha);
	}

	@Test
	void testConsolidadoPorHorario() {
		List<Object[]> mockList = new ArrayList<>();
		mockList.add(new Object[] { 3L, new BigDecimal("165000") });
		when(repository.consolidadoPorTipo("A")).thenReturn(mockList);

		ConsolidadoDTO resultado = service.consolidadoPorHorario("A");

		assertEquals(3L, resultado.getCantidad());
		assertEquals(new BigDecimal("165000"), resultado.getSumaTotal());
		verify(repository, times(1)).consolidadoPorTipo("A");
	}

	@Test
	void testConsultarPorSticker() {
		Impuesto impuesto = new Impuesto();
		impuesto.setSticker(1001L);
		impuesto.setFechaMovimiento(LocalDate.now());
		impuesto.setFechaRecaudo(LocalDate.now());
		impuesto.setTipoHorario("A");
		impuesto.setNroId(123456789L);
		impuesto.setNroForm(100001L);
		impuesto.setValor(new BigDecimal("50000"));

		when(repository.findById(1001L)).thenReturn(Optional.of(impuesto));

		Impuesto resultado = service.consultarPorSticker(1001L);

		assertNotNull(resultado);
		assertEquals(1001L, resultado.getSticker());
		verify(repository, times(1)).findById(1001L);
	}

	@Test
	void testConsultarPorStickerNoExiste() {
		when(repository.findById(9999L)).thenReturn(Optional.empty());

		Impuesto resultado = service.consultarPorSticker(9999L);

		assertNull(resultado);
		verify(repository, times(1)).findById(9999L);
	}
}
