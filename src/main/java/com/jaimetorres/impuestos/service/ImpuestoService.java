package com.jaimetorres.impuestos.service;

import com.jaimetorres.impuestos.dto.ConsolidadoDTO;
import com.jaimetorres.impuestos.model.Impuesto;
import com.jaimetorres.impuestos.repository.ImpuestoRepository;
import com.opencsv.CSVReader;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ImpuestoService {

	@Autowired
	private ImpuestoRepository repository;
	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	public void cargarCSV(MultipartFile file) throws Exception {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("El archivo no puede estar vacío");
		}
		if (!file.getOriginalFilename().endsWith(".csv")) {
			throw new IllegalArgumentException("El archivo debe ser formato CSV");
		}

		try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
			reader.skip(1);
			String[] line;
			int lineNumber = 1;
			while ((line = reader.readNext()) != null) {
				lineNumber++;
				if (line.length < 7) {
					throw new IllegalArgumentException(
							"Línea " + lineNumber + ": formato inválido, se esperan 7 campos");
				}

				Impuesto impuesto = new Impuesto();
				try {
					impuesto.setSticker(Long.parseLong(line[0].trim()));
					impuesto.setFechaMovimiento(LocalDate.parse(line[1].trim(), FORMATTER));
					impuesto.setFechaRecaudo(LocalDate.parse(line[2].trim(), FORMATTER));

					String tipoHorario = line[3].trim().toUpperCase();
					if (!tipoHorario.equals("A") && !tipoHorario.equals("N")) {
						throw new IllegalArgumentException("Tipo de horario debe ser 'A' o 'N'");
					}
					impuesto.setTipoHorario(tipoHorario);

					impuesto.setNroId(Long.parseLong(line[4].trim()));
					impuesto.setNroForm(Long.parseLong(line[5].trim()));

					BigDecimal valor = new BigDecimal(line[6].trim());
					if (valor.compareTo(BigDecimal.ZERO) < 0) {
						throw new IllegalArgumentException("El valor no puede ser negativo");
					}
					impuesto.setValor(valor);

					repository.save(impuesto);
				} catch (NumberFormatException e) {
					throw new IllegalArgumentException(
							"Línea " + lineNumber + ": error en formato numérico - " + e.getMessage());
				} catch (Exception e) {
					throw new IllegalArgumentException("Línea " + lineNumber + ": " + e.getMessage());
				}
			}
		}
	}

	public List<Impuesto> consultarPorFecha(LocalDate fecha) {
		if (fecha == null) {
			throw new IllegalArgumentException("La fecha no puede ser nula");
		}
		return repository.findByFechaMovimiento(fecha);
	}

	public ConsolidadoDTO consolidadoPorHorario(String tipo) {
		if (tipo == null || tipo.trim().isEmpty()) {
			throw new IllegalArgumentException("El tipo de horario no puede estar vacío");
		}
		tipo = tipo.trim().toUpperCase();
		if (!tipo.equals("A") && !tipo.equals("N")) {
			throw new IllegalArgumentException("El tipo de horario debe ser 'A' o 'N'");
		}

		List<Object[]> results = repository.consolidadoPorTipo(tipo);
		if (results.isEmpty()) {
			return new ConsolidadoDTO(0L, BigDecimal.ZERO);
		}
		Object[] result = results.get(0);
		Long cantidad = result[0] != null ? ((Number) result[0]).longValue() : 0L;
		BigDecimal suma = result[1] != null ? (BigDecimal) result[1] : BigDecimal.ZERO;
		return new ConsolidadoDTO(cantidad, suma);
	}

	public Impuesto consultarPorSticker(Long sticker) {
		if (sticker == null || sticker <= 0) {
			throw new IllegalArgumentException("El sticker debe ser un número positivo");
		}
		return repository.findById(sticker).orElse(null);
	}

	public ByteArrayOutputStream exportarExcel(LocalDate fecha) throws Exception {
		if (fecha == null) {
			throw new IllegalArgumentException("La fecha no puede ser nula");
		}

		List<Impuesto> datos = consultarPorFecha(fecha);
		if (datos.isEmpty()) {
			throw new IllegalArgumentException("No hay datos para exportar en la fecha: " + fecha);
		}

		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Impuestos");

		// encabezado
		Row header = sheet.createRow(0);
		String[] columns = { "Sticker", "Fecha Movimiento", "Fecha Recaudo", "Tipo Horario", "Nro ID", "Nro Form",
				"Valor" };
		for (int i = 0; i < columns.length; i++) {
			header.createCell(i).setCellValue(columns[i]);
		}

		int rowNum = 1;
		for (Impuesto imp : datos) {
			Row row = sheet.createRow(rowNum++);
			row.createCell(0).setCellValue(imp.getSticker());
			row.createCell(1).setCellValue(imp.getFechaMovimiento().toString());
			row.createCell(2).setCellValue(imp.getFechaRecaudo().toString());
			row.createCell(3).setCellValue(imp.getTipoHorario());
			row.createCell(4).setCellValue(imp.getNroId().toString());
			row.createCell(5).setCellValue(imp.getNroForm().toString());
			row.createCell(6).setCellValue(imp.getValor().doubleValue());
		}

		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		workbook.write(outputStream);
		workbook.close();
		return outputStream;
	}
}
