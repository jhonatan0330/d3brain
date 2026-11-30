COMMENT ON TABLE usuario_usrp IS '2026-11-27';

update procesotransicion_ptrp pp
set cptr_codigo = upper(cptr_codigo);

update procesoestado_pesp pp
set cpes_codigo = upper(cpes_codigo);