COMMENT ON TABLE usuario_usrp IS '2026-12-23';

-- Soporte para reenvio de ejecuciones de API con error: id de la nueva ejecucion creada al reenviar.
ALTER TABLE historic.z_wse_webserviceejecucion
    ADD COLUMN IF NOT EXISTS cwse_ejecucionorigen character varying(32);

COMMENT ON COLUMN historic.z_wse_webserviceejecucion.cwse_ejecucionorigen IS 'Id de la nueva ejecucion creada al reenviar esta ejecucion';
