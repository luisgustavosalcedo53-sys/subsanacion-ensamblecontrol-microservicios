INSERT INTO robots SELECT 1,'Brazo R-01','Soldadura de carrocería','DISPONIBLE' WHERE NOT EXISTS(SELECT 1 FROM robots WHERE id=1);
INSERT INTO robots SELECT 2,'Brazo R-02','Montaje de paneles','DISPONIBLE' WHERE NOT EXISTS(SELECT 1 FROM robots WHERE id=2);
INSERT INTO robots SELECT 3,'Brazo R-03','Inspección de uniones','MANTENIMIENTO' WHERE NOT EXISTS(SELECT 1 FROM robots WHERE id=3);
