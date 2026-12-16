INSERT INTO piezas SELECT 1,'Kit de carrocería',40,'kits' WHERE NOT EXISTS(SELECT 1 FROM piezas WHERE id=1);
INSERT INTO piezas SELECT 2,'Panel lateral',120,'unidades' WHERE NOT EXISTS(SELECT 1 FROM piezas WHERE id=2);
INSERT INTO piezas SELECT 3,'Conjunto de puertas',30,'juegos' WHERE NOT EXISTS(SELECT 1 FROM piezas WHERE id=3);
