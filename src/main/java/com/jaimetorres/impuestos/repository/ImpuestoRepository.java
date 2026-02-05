package com.jaimetorres.impuestos.repository;

import com.jaimetorres.impuestos.model.Impuesto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ImpuestoRepository extends JpaRepository<Impuesto, Long> {
    
    List<Impuesto> findByFechaMovimiento(LocalDate fecha);
    
    @Query("SELECT COUNT(i), SUM(i.valor) FROM Impuesto i WHERE i.tipoHorario = :tipo")
    List<Object[]> consolidadoPorTipo(@Param("tipo") String tipo);
}
