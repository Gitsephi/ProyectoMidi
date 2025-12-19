 CREATE TABLE IF NOT EXISTS T_Kit_Sonidos (
                    id_kit             INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre             TEXT    NOT NULL,
                    fecha_creacion     TEXT,
                    fecha_actualizacion TEXT
                );

                CREATE TABLE IF NOT EXISTS T_Sonido (
                    id_sonido         INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre            TEXT    NOT NULL,
                    tipo              TEXT    NOT NULL,
                    nota_midi         INTEGER,
                    ruta_archivo      TEXT,
                    es_predeterminado INTEGER NOT NULL
                );

                CREATE TABLE IF NOT EXISTS T_Mapeo_Teclado (
                    id_mapeo   INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_kit     INTEGER NOT NULL,
                    id_sonido  INTEGER NOT NULL,
                    tecla      TEXT    NOT NULL,
                    velocidad  INTEGER,
                    FOREIGN KEY (id_kit)    REFERENCES T_Kit_Sonidos(id_kit),
                    FOREIGN KEY (id_sonido) REFERENCES T_Sonido(id_sonido),
                    UNIQUE (id_kit, tecla)
                );