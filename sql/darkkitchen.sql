-- ============================================================
-- Dark Kitchen — Script de base de datos (MySQL / XAMPP)
-- Orden de creacion: de menor a mayor dependencia
--   marca, insumo  ->  plato  ->  detalle_receta  ->  pedido
-- ============================================================

CREATE DATABASE IF NOT EXISTS darkkitchen
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE darkkitchen;

-- ------------------------------------------------------------
-- Limpieza (orden inverso de dependencias, para reiniciar la BD)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS pedido;
DROP TABLE IF EXISTS detalle_receta;
DROP TABLE IF EXISTS plato;
DROP TABLE IF EXISTS insumo;
DROP TABLE IF EXISTS marca;

-- ------------------------------------------------------------
-- Tablas
-- ------------------------------------------------------------

CREATE TABLE marca (
    id_marca    BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    color       VARCHAR(7) NOT NULL DEFAULT '#f97316'
) ENGINE=InnoDB;

CREATE TABLE insumo (
    id_insumo     BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(100) NOT NULL UNIQUE,
    unidad_medida VARCHAR(20)  NOT NULL,
    stock_actual  DOUBLE       NOT NULL DEFAULT 0,
    stock_minimo  DOUBLE       NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE plato (
    id_plato BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre   VARCHAR(100) NOT NULL,
    id_marca BIGINT NOT NULL,
    CONSTRAINT fk_plato_marca FOREIGN KEY (id_marca) REFERENCES marca (id_marca)
) ENGINE=InnoDB;

-- Ya no tiene columna unidad_medida: la cantidad de cada detalle siempre se
-- entiende en la unidad con la que el insumo referenciado fue registrado
-- (insumo.unidad_medida), asi que guardarla aqui de nuevo seria redundante.
CREATE TABLE detalle_receta (
    id_detalle BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_plato   BIGINT NOT NULL,
    id_insumo  BIGINT NOT NULL,
    cantidad   DOUBLE NOT NULL,
    CONSTRAINT fk_detalle_plato FOREIGN KEY (id_plato) REFERENCES plato (id_plato),
    CONSTRAINT fk_detalle_insumo FOREIGN KEY (id_insumo) REFERENCES insumo (id_insumo)
) ENGINE=InnoDB;

CREATE TABLE pedido (
    id_pedido BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_plato  BIGINT NOT NULL,
    estado    VARCHAR(20) NOT NULL DEFAULT 'Recibido',
    fecha     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pedido_plato FOREIGN KEY (id_plato) REFERENCES plato (id_plato)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Datos de prueba
-- ------------------------------------------------------------

-- Marcas (5)
INSERT INTO marca (nombre, descripcion, color) VALUES
('Green Bowl',   'Bowls saludables y veganos.',        '#22c55e'),
('Pizza Nostra', 'Pizza artesanal al horno de leña.',  '#f97316'),
('Sushi Ando',   'Sushi tradicional japones.',         '#3b82f6'),
('Burger Town',  'Hamburguesas artesanales gourmet.',  '#ef4444'),
('Taco Fiesta',  'Cocina mexicana callejera.',         '#eab308');

-- Insumos (20) con distintos estados de stock:
--   SIN_STOCK (stock_actual = 0), BAJO_MINIMO (0 < actual < minimo), OPTIMO (actual >= minimo)
INSERT INTO insumo (nombre, unidad_medida, stock_actual, stock_minimo) VALUES
('Quinoa',              'kg',       18.50,  5.00),  -- OPTIMO
('Palta',                'kg',       3.00,  5.00),  -- BAJO_MINIMO
('Queso mozzarella',     'kg',       4.00, 10.00),  -- BAJO_MINIMO
('Tomate',                'kg',      12.00,  8.00),  -- OPTIMO
('Arroz sushi',           'kg',       0.00,  8.00),  -- SIN_STOCK
('Alga nori',             'unidades',150.00, 50.00), -- OPTIMO
('Salmón',                'kg',       6.50,  5.00),  -- OPTIMO
('Pepino',                'kg',       2.00,  4.00),  -- BAJO_MINIMO
('Harina de trigo',       'kg',      25.00, 10.00),  -- OPTIMO
('Masa de pizza',         'unidades',  0.00, 10.00), -- SIN_STOCK
('Carne molida',          'kg',       8.00,  6.00),  -- OPTIMO
('Pan de hamburguesa',    'unidades', 30.00, 20.00), -- OPTIMO
('Lechuga',                'kg',       1.50,  3.00),  -- BAJO_MINIMO
('Cebolla',                'kg',       5.00,  2.00),  -- OPTIMO
('Tortilla de maíz',      'unidades',  0.00, 40.00), -- SIN_STOCK
('Frijoles',               'kg',      10.00,  5.00),  -- OPTIMO
('Aguacate',               'kg',       0.50,  3.00),  -- BAJO_MINIMO
('Limón',                 'kg',       4.00,  2.00),  -- OPTIMO
('Cilantro',               'kg',       0.20,  1.00),  -- BAJO_MINIMO
('Aceite de oliva',        'l',        0.00,  3.00);  -- SIN_STOCK

-- Platos (10) -- id_marca: 1=Green Bowl, 2=Pizza Nostra, 3=Sushi Ando, 4=Burger Town, 5=Taco Fiesta
INSERT INTO plato (nombre, id_marca) VALUES
('Bowl de quinoa',       1),
('Ensalada César',       1),
('Pizza margarita',      2),
('Pizza pepperoni',      2),
('Roll california',      3),
('Sashimi de salmón',    3),
('Hamburguesa clásica',  4),
('Hamburguesa doble',    4),
('Tacos de carne',       5),
('Burrito de frijoles',  5);

-- Detalle de receta (30) -- 3 insumos por plato
-- id_insumo: 1 Quinoa(kg), 2 Palta(kg), 3 Queso mozzarella(kg), 4 Tomate(kg), 5 Arroz sushi(kg),
--            6 Alga nori(unidades), 7 Salmón(kg), 8 Pepino(kg), 9 Harina de trigo(kg),
--            10 Masa de pizza(unidades), 11 Carne molida(kg), 12 Pan de hamburguesa(unidades),
--            13 Lechuga(kg), 14 Cebolla(kg), 15 Tortilla de maíz(unidades), 16 Frijoles(kg),
--            17 Aguacate(kg), 18 Limón(kg), 19 Cilantro(kg), 20 Aceite de oliva(l)
-- La cantidad de cada fila esta expresada en la unidad de su propio insumo
-- (no hay columna de unidad aqui: ya no se elige, siempre es la del insumo).
INSERT INTO detalle_receta (id_plato, id_insumo, cantidad) VALUES
-- Plato 1: Bowl de quinoa
(1, 1, 0.15), (1, 2, 0.08), (1, 4, 0.05),
-- Plato 2: Ensalada César
(2, 13, 0.10), (2, 3, 0.03), (2, 14, 0.02),
-- Plato 3: Pizza margarita
(3, 10, 1), (3, 3, 0.20), (3, 4, 0.10),
-- Plato 4: Pizza pepperoni
(4, 10, 1), (4, 3, 0.18), (4, 14, 0.03),
-- Plato 5: Roll california
(5, 5, 0.12), (5, 6, 2), (5, 17, 0.04),
-- Plato 6: Sashimi de salmón
(6, 7, 0.15), (6, 18, 0.01), (6, 19, 0.005),
-- Plato 7: Hamburguesa clásica
(7, 12, 1), (7, 11, 0.15), (7, 13, 0.02),
-- Plato 8: Hamburguesa doble
(8, 12, 1), (8, 11, 0.30), (8, 3, 0.06),
-- Plato 9: Tacos de carne
(9, 15, 3), (9, 11, 0.20), (9, 19, 0.01),
-- Plato 10: Burrito de frijoles
(10, 15, 1), (10, 16, 0.15), (10, 17, 0.05);

-- Pedidos (15) en distintos estados del pase de cocina
INSERT INTO pedido (id_plato, estado, fecha) VALUES
(1,  'Recibido',       '2026-07-19 12:05:00'),
(5,  'Recibido',       '2026-07-19 12:07:00'),
(7,  'Recibido',       '2026-07-19 12:10:00'),
(9,  'Recibido',       '2026-07-19 12:12:00'),
(3,  'En preparación', '2026-07-19 11:55:00'),
(6,  'En preparación', '2026-07-19 11:58:00'),
(8,  'En preparación', '2026-07-19 12:01:00'),
(2,  'Listo',          '2026-07-19 11:40:00'),
(10, 'Listo',          '2026-07-19 11:45:00'),
(4,  'Entregado',      '2026-07-19 11:10:00'),
(1,  'Entregado',      '2026-07-19 11:15:00'),
(7,  'Entregado',      '2026-07-19 11:20:00'),
(5,  'Entregado',      '2026-07-19 10:50:00'),
(9,  'Entregado',      '2026-07-19 10:35:00'),
(2,  'Entregado',      '2026-07-19 10:20:00');
