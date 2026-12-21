COMMENT ON TABLE usuario_usrp IS '2026-12-21';

-- Opciones permitidas para las propiedades con dominio cerrado.
UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'S=Sumando;;R=Restando'
 WHERE cpvd_llave = 'PROP_316';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'CATEGORIA_PRODUCTOS=Categoria de productos;;PROCESO=Proceso;;PRODUCTOS=Productos;;PLANTILLAS=Plantillas;;ROLES=Roles;;FORMATO_EXPORTAR=Formato de exportacion;;TARIFARIO=Tarifario'
 WHERE cpvd_llave = 'PROP_08';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'E=Correo electronico;;T=Telefono;;S=Sin formato;;D=Sin transformacion;;N=Solo numeros'
 WHERE cpvd_llave = 'PROP_75';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'PDF=PDF;;XLS=Excel;;HTML=HTML;;CSV=CSV;;FREEMARKER=FreeMarker'
 WHERE cpvd_llave = 'PROP_246';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'empty=Vacio;;centered=Centrado;;enterprise=Enterprise;;material=Material;;modern=Moderno;;classic=Clasico;;classy=Classy;;compact=Compacto;;dense=Denso;;futuristic=Futurista;;thin=Delgado'
 WHERE cpvd_llave = 'PROP_260';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'GET=Consultar;;HEAD=Cabecera;;POST=Crear;;PUT=Actualizar;;PATCH=Actualizar parcial;;DELETE=Eliminar;;OPTIONS=Opciones;;TRACE=Trazar'
 WHERE cpvd_llave = 'PROP_269';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = '1=Documentos;;2=Asignaciones;;3=Mensajes;;4=Inventario;;5=Valores;;6=Reportes;;7=APIs;;8=Ubicacion;;9=Comprobantes;;10=Errores'
 WHERE cpvd_llave = 'PROP_216';