package com.jaimetorres.impuestos.controller;

import com.jaimetorres.impuestos.dto.ConsolidadoDTO;
import com.jaimetorres.impuestos.model.Impuesto;
import com.jaimetorres.impuestos.service.ImpuestoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/impuestos")
@Tag(name = "Impuestos", description = "API para gestión de impuestos")
public class ImpuestoController {

	@Autowired
	private ImpuestoService service;

	@PostMapping("/cargar")
	@Operation(summary = "Cargar archivo CSV")
	public ResponseEntity<String> cargarCSV(@RequestParam("file") MultipartFile file) {
		if (file == null || file.isEmpty()) {
			return ResponseEntity.badRequest().body("Error: Debe seleccionar un archivo");
		}
		try {
			service.cargarCSV(file);
			return ResponseEntity.ok("Archivo cargado exitosamente");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Error de validación: " + e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Error al procesar el archivo: " + e.getMessage());
		}
	}

	@GetMapping("/fecha/{fecha}")
	@Operation(summary = "Consultar por fecha")
	public ResponseEntity<?> consultarPorFecha(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fecha) {
		try {
			List<Impuesto> resultado = service.consultarPorFecha(fecha);
			if (resultado.isEmpty()) {
				return ResponseEntity.ok("No se encontraron registros para la fecha: " + fecha);
			}
			return ResponseEntity.ok(resultado);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	@GetMapping("/consolidado/{tipo}")
	@Operation(summary = "Consolidado por tipo de horario (A o N)")
	public ResponseEntity<?> consolidado(@PathVariable String tipo) {
		try {
			ConsolidadoDTO resultado = service.consolidadoPorHorario(tipo);
			return ResponseEntity.ok(resultado);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	@GetMapping("/sticker/{sticker}")
	@Operation(summary = "Consultar por sticker")
	public ResponseEntity<?> consultarPorSticker(@PathVariable Long sticker) {
		try {
			Impuesto impuesto = service.consultarPorSticker(sticker);
			if (impuesto == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body("No se encontró registro con sticker: " + sticker);
			}
			return ResponseEntity.ok(impuesto);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	@GetMapping("/exportar/{fecha}")
	@Operation(summary = "Exportar a Excel")
	public ResponseEntity<?> exportarExcel(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fecha) {
		try {
			byte[] excel = service.exportarExcel(fecha).toByteArray();
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
			headers.setContentDisposition(
					ContentDisposition.attachment().filename("impuestos_" + fecha + ".xlsx").build());
			return new ResponseEntity<>(excel, headers, HttpStatus.OK);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Error al generar el archivo Excel: " + e.getMessage());
		}
	}
}
