COMMENT ON TABLE usuario_usrp IS '2026-12-22';

-- Clasificacion visual de la validacion de propiedades en cpvd_valores_permitidos.
UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'LIBRE'
 WHERE cpvd_valores_permitidos IS NULL OR cpvd_valores_permitidos = '';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^\d+(\.\d+)?$'
 WHERE cpvd_llave = 'PROP_02';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'OPCIONES:CATEGORIA_PRODUCTOS=Categoria de productos;;PROCESO=Proceso;;PRODUCTOS=Productos;;PLANTILLAS=Plantillas;;ROLES=Roles;;FORMATO_EXPORTAR=Formato de exportacion;;TARIFARIO=Tarifario'
 WHERE cpvd_llave = 'PROP_08';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^\d+$'
 WHERE cpvd_llave = 'PROP_13';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:TARIFARIO'
 WHERE cpvd_llave = 'PROP_15';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_18';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_19';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_28';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_29';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^-?\d+(\.\d+)?$'
 WHERE cpvd_llave = 'PROP_30';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^-?\d+$'
 WHERE cpvd_llave = 'PROP_31';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_36';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_37';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PROCESO'
 WHERE cpvd_llave = 'PROP_39';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_42';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_44';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_47';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_48';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_49';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_50';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:API'
 WHERE cpvd_llave = 'PROP_57';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:API'
 WHERE cpvd_llave = 'PROP_60';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:REPORTE'
 WHERE cpvd_llave = 'PROP_70';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:REPORTE'
 WHERE cpvd_llave = 'PROP_71';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:REPORTE'
 WHERE cpvd_llave = 'PROP_72';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:API'
 WHERE cpvd_llave = 'PROP_73';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'OPCIONES:E=Correo electronico;;T=Telefono;;S=Sin formato;;D=Sin transformacion;;N=Solo numeros'
 WHERE cpvd_llave = 'PROP_75';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_76';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_78';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_80';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_82';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:COLOR'
 WHERE cpvd_llave = 'PROP_92';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_96';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_99';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:REPORTE'
 WHERE cpvd_llave = 'PROP_100';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_109';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:REPORTE'
 WHERE cpvd_llave = 'PROP_111';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:REPORTE'
 WHERE cpvd_llave = 'PROP_112';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:REPORTE'
 WHERE cpvd_llave = 'PROP_113';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:USUARIO'
 WHERE cpvd_llave = 'PROP_115';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:USUARIO'
 WHERE cpvd_llave = 'PROP_116';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:USUARIO'
 WHERE cpvd_llave = 'PROP_117';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_121';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_123';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_124';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_127';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_132';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:USUARIO'
 WHERE cpvd_llave = 'PROP_136';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:REPORTE'
 WHERE cpvd_llave = 'PROP_137';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:REPORTE'
 WHERE cpvd_llave = 'PROP_138';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:TEMPORIZADOR'
 WHERE cpvd_llave = 'PROP_140';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_148';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_149';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_150';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_151';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_152';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_153';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_162';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:API'
 WHERE cpvd_llave = 'PROP_169';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_171';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_178';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_184';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:TEMPORIZADOR'
 WHERE cpvd_llave = 'PROP_185';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:TEMPORIZADOR'
 WHERE cpvd_llave = 'PROP_189';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:API'
 WHERE cpvd_llave = 'PROP_193';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^\d+$'
 WHERE cpvd_llave = 'PROP_194';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:API'
 WHERE cpvd_llave = 'PROP_195';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_197';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_201';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_203';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:REPORTE'
 WHERE cpvd_llave = 'PROP_205';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_207';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_208';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:REPORTE'
 WHERE cpvd_llave = 'PROP_212';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_213';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_214';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^\d+$'
 WHERE cpvd_llave = 'PROP_215';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'OPCIONES:1=Documentos;;2=Asignaciones;;3=Mensajes;;4=Inventario;;5=Valores;;6=Reportes;;7=APIs;;8=Ubicacion;;9=Comprobantes;;10=Errores'
 WHERE cpvd_llave = 'PROP_216';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^\d+$'
 WHERE cpvd_llave = 'PROP_217';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^\d+$'
 WHERE cpvd_llave = 'PROP_218';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PRODUCTO'
 WHERE cpvd_llave = 'PROP_221';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_225';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_231';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_242';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_243';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_244';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'OPCIONES:PDF=PDF;;XLS=Excel;;HTML=HTML;;CSV=CSV;;FREEMARKER=FreeMarker'
 WHERE cpvd_llave = 'PROP_246';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^[A-Za-z0-9._+-]+$'
 WHERE cpvd_llave = 'PROP_247';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_252';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_253';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_254';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_256';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^\d+$'
 WHERE cpvd_llave = 'PROP_257';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'OPCIONES:empty=Vacio;;centered=Centrado;;enterprise=Enterprise;;material=Material;;modern=Moderno;;classic=Clasico;;classy=Classy;;compact=Compacto;;dense=Denso;;futuristic=Futurista;;thin=Delgado'
 WHERE cpvd_llave = 'PROP_260';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:API'
 WHERE cpvd_llave = 'PROP_262';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^\d+$'
 WHERE cpvd_llave = 'PROP_263';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_266';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CAMPO'
 WHERE cpvd_llave = 'PROP_267';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'OPCIONES:GET=Consultar;;HEAD=Cabecera;;POST=Crear;;PUT=Actualizar;;PATCH=Actualizar parcial;;DELETE=Eliminar;;OPTIONS=Opciones;;TRACE=Trazar'
 WHERE cpvd_llave = 'PROP_269';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^\d{1,3}(\.\d+)?$'
 WHERE cpvd_llave = 'PROP_271';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:USUARIO'
 WHERE cpvd_llave = 'PROP_272';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_275';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_278';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_283';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:CATALOGO'
 WHERE cpvd_llave = 'PROP_285';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_292';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'REGEX:^\d+$'
 WHERE cpvd_llave = 'PROP_298';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:API'
 WHERE cpvd_llave = 'PROP_301';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'OPCIONES:S=Sumando;;R=Restando'
 WHERE cpvd_llave = 'PROP_316';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_318';

UPDATE propiedadvalordefinido_pvdp
   SET cpvd_valores_permitidos = 'INTERNA:PLANTILLA'
 WHERE cpvd_llave = 'PROP_321';

-- Depuracion conservadora: solo definiciones sin referencias en Java, TypeScript, SQL de datos ni SDD.
UPDATE propiedadvalordefinido_pvdp
   SET cpvd_estado = 'I'
 WHERE cpvd_llave IN ('PROP_83', 'PROP_87','PROP_88', 'PROP_125', 'PROP_126', 'PROP_128', 'PROP_130', 'PROP_131', 'PROP_268');
