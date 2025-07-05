-- Ottimizzazioni per velocizzare le query delle partite

-- Indice sulla zona per velocizzare il filtro per zona
CREATE INDEX idx_partite_zona ON partite(zona);

-- Indice sull'orario per velocizzare il filtro delle partite future
CREATE INDEX idx_partite_orario ON partite(orario);

-- Indice composito per la query principale
CREATE INDEX idx_partite_zona_orario ON partite(zona, orario);

-- Indice sulle prenotazioni per velocizzare il conteggio
CREATE INDEX idx_prenotazioni_partita_id ON prenotazioni(partita_id);

-- Verifica che gli indici siano stati creati
SHOW INDEX FROM partite;
SHOW INDEX FROM prenotazioni;