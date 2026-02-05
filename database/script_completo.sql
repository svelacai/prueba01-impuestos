-- ============================================
-- SISTEMA DE GESTION DE IMPUESTOS
-- PRUEBA TECNICA JAIME TORRES 
-- Base de datos: PRUEBA01
-- ============================================

-- ============================================
-- PASO 1: CREAR BASE DE DATOS
-- ============================================
CREATE DATABASE "PRUEBA01" WITH OWNER = postgres ENCODING = 'UTF8';

-- ============================================
-- PASO 2: CREAR TABLA IMPUESTOS
-- ============================================
CREATE TABLE IF NOT EXISTS public.impuestos
(
    sticker bigint NOT NULL,
    fecha_movimiento date NOT NULL,
    fecha_recaudo date NOT NULL,
    tipo_horario character varying(1),
    nro_id bigint DEFAULT 0,
    nro_form bigint DEFAULT 0,
    valor numeric(15,0) DEFAULT 0,
    CONSTRAINT impuestos_pkey PRIMARY KEY (sticker)
);

ALTER TABLE public.impuestos OWNER to postgres;

-- ============================================
-- PASO 3: INSERTAR DATOS DE EJEMPLO
-- ============================================
INSERT INTO public.impuestos (sticker, fecha_movimiento, fecha_recaudo, tipo_horario, nro_id, nro_form, valor) VALUES
(1095050510967, '2025-03-11', '2025-03-11', 'N', 8600021538, 320250006251421, 1300000),
(1095050510968, '2025-03-11', '2025-03-12', 'A', 8600021539, 320250006251422, 850000),
(1095050510969, '2025-03-12', '2025-03-12', 'N', 8600021540, 320250006251423, 2500000),
(1095050510970, '2025-03-12', '2025-03-13', 'A', 8600021541, 320250006251424, 1750000),
(1095050510971, '2025-03-13', '2025-03-13', 'N', 8600021542, 320250006251425, 950000),
(1095050510972, '2023-05-12', '2023-05-12', 'A', 8600021543, 320250006251426, 500000),
(1095050510973, '2023-05-12', '2023-05-13', 'N', 8600021544, 320250006251427, 750000),
(1095050510974, '2023-05-12', '2023-05-12', 'A', 8600021545, 320250006251428, 1200000);

-- ============================================
-- CONSULTAS REQUERIDAS
-- ============================================
-- 2.a) Consultar toda la información de la fecha 12/05/2023
SELECT 
    fecha_movimiento AS "Fecha de Movimiento",
    sticker AS "Sticker",
    nro_id AS "Número de identificación",
    nro_form AS "Número de Formulario",
    valor AS "Valor"
FROM public.impuestos
WHERE fecha_movimiento = '2023-05-12'
ORDER BY sticker;


-- ============================================
-- 2.b) Consolidado por Cantidad y Valor - Horario N
SELECT 
    COUNT(*) AS "Cantidad de registros cargados al sistema",
    SUM(valor) AS "Suma total de los valores cargados al sistema"
FROM public.impuestos
WHERE tipo_horario = 'N';


-- ============================================
-- 2.b) Consolidado por Cantidad y Valor - Horario A
SELECT 
    COUNT(*) AS "Cantidad de registros cargados al sistema",
    SUM(valor) AS "Suma total de los valores cargados al sistema"
FROM public.impuestos
WHERE tipo_horario = 'A';


-- ============================================
-- 2.c) Consultar registro por Sticker específico
SELECT 
    fecha_movimiento AS "Fecha de movimiento",
    tipo_horario AS "Tipo de horario",
    fecha_recaudo AS "Fecha de recaudo",
    nro_id AS "Número de identificación",
    nro_form AS "Número de formulario",
    valor AS "Valor"
FROM public.impuestos
WHERE sticker = 1095050510967;


-- ============================================
-- CONSULTAS ADICIONALES

-- Ver todos los registros
SELECT * FROM public.impuestos ORDER BY fecha_movimiento, sticker;

-- Contar total de registros
SELECT COUNT(*) AS "Total registros" FROM public.impuestos;

-- Resumen por tipo de horario
SELECT 
    tipo_horario,
    COUNT(*) AS cantidad,
    SUM(valor) AS suma_total
FROM public.impuestos
GROUP BY tipo_horario
ORDER BY tipo_horario;


