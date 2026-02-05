package com.jaimetorres.impuestos;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.jaimetorres.impuestos.controller.ImpuestoController;
import com.jaimetorres.impuestos.dto.ConsolidadoDTO;
import com.jaimetorres.impuestos.model.Impuesto;
import com.jaimetorres.impuestos.service.ImpuestoService;

@WebMvcTest(ImpuestoController.class)
class ImpuestoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private ImpuestoService service;

	@Test
	void testConsultarPorFecha() throws Exception {
		LocalDate fecha = LocalDate.of(2023, 5, 12);
		Impuesto imp = new Impuesto();
		imp.setSticker(1001L);
		imp.setFechaMovimiento(fecha);
		imp.setFechaRecaudo(fecha.plusDays(1));
		imp.setTipoHorario("A");
		imp.setNroId(123456789L);
		imp.setNroForm(100001L);
		imp.setValor(new BigDecimal("50000"));

		when(service.consultarPorFecha(any())).thenReturn(Arrays.asList(imp));

		mockMvc.perform(get("/api/impuestos/fecha/2023-05-12")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].sticker").value(1001));
	}

	@Test
	void testConsolidado() throws Exception {
		ConsolidadoDTO dto = new ConsolidadoDTO(3L, new BigDecimal("165000"));
		when(service.consolidadoPorHorario("A")).thenReturn(dto);

		mockMvc.perform(get("/api/impuestos/consolidado/A")).andExpect(status().isOk())
				.andExpect(jsonPath("$.cantidad").value(3)).andExpect(jsonPath("$.sumaTotal").value(165000));
	}

	@Test
	void testConsultarPorSticker() throws Exception {
		Impuesto imp = new Impuesto();
		imp.setSticker(1001L);
		imp.setFechaMovimiento(LocalDate.now());
		imp.setFechaRecaudo(LocalDate.now());
		imp.setTipoHorario("A");
		imp.setNroId(123456789L);
		imp.setNroForm(100001L);
		imp.setValor(new BigDecimal("50000"));

		when(service.consultarPorSticker(1001L)).thenReturn(imp);

		mockMvc.perform(get("/api/impuestos/sticker/1001")).andExpect(status().isOk())
				.andExpect(jsonPath("$.sticker").value(1001));
	}

	@Test
	void testConsultarPorStickerNoExiste() throws Exception {
		when(service.consultarPorSticker(9999L)).thenReturn(null);

		mockMvc.perform(get("/api/impuestos/sticker/9999")).andExpect(status().isNotFound());
	}
}
