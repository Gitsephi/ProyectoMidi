CREATE TABLE IF NOT EXISTS T_Composicion (
  id_comp        INTEGER PRIMARY KEY AUTOINCREMENT,
  nombre         TEXT NOT NULL,
  tempo_bpm      INTEGER NOT NULL DEFAULT 120,
  fecha_creacion TEXT,
  id_kit         INTEGER,
  FOREIGN KEY (id_kit) REFERENCES T_Kit_Sonidos(id_kit)
);

CREATE TABLE IF NOT EXISTS T_Evento (
  id_evento    INTEGER PRIMARY KEY AUTOINCREMENT,
  id_comp      INTEGER NOT NULL,
  t_ms         INTEGER NOT NULL,
  tipo_evento  TEXT NOT NULL,          --sonido o silencio
  id_sonido    INTEGER,                --nulo cuando es silencoo
  tecla        TEXT,
  velocidad    INTEGER,
  FOREIGN KEY (id_comp) REFERENCES T_Composicion(id_comp) ON DELETE CASCADE,
  FOREIGN KEY (id_sonido) REFERENCES T_Sonido(id_sonido)
);

CREATE INDEX IF NOT EXISTS idx_evento_comp_tms
ON T_Evento(id_comp, t_ms);
