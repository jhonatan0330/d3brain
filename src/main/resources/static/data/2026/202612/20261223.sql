COMMENT ON TABLE usuario_usrp IS '2026-12-23';

-- Soporte para reenvio de ejecuciones de API con error: relacion con la ejecucion origen.
ALTER TABLE historic.z_wse_webserviceejecucion
    ADD COLUMN IF NOT EXISTS cwse_ejecucionorigen character varying(32);
