COMMENT ON TABLE usuario_usrp IS '2026-12-18';

-- Soporte para reenvio de ejecuciones de API con error: relacion con la ejecucion origen.
ALTER TABLE webserviceejecucion_wsep
    ADD COLUMN IF NOT EXISTS cwse_ejecucionorigen character varying(32);

COMMENT ON COLUMN webserviceejecucion_wsep.cwse_ejecucionorigen IS 'Id de la nueva ejecucion creada al reenviar esta ejecucion';

update propiedadvalordefinido_pvdp
	set cpvd_uso_relaciones = 'Campo donde se guarda el pedidoventa resultado de la consulta'
where cpvd_llave in ('PROP_140','PROP_189');