COMMENT ON TABLE usuario_usrp IS '2026-12-19';

-- Opciones permitidas para el valor de una propiedad: CODIGO=Descripcion;;CODIGO=Descripcion.
ALTER TABLE propiedadvalordefinido_pvdp
    ADD COLUMN IF NOT EXISTS cpvd_valores_permitidos VARCHAR(500);

COMMENT ON COLUMN propiedadvalordefinido_pvdp.cpvd_valores_permitidos IS 'Opciones permitidas para el valor de la propiedad (CODIGO=Descripcion;;CODIGO=Descripcion)';
