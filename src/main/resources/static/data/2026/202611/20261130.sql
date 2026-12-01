COMMENT ON TABLE usuario_usrp IS '2026-11-30';

ALTER TABLE account.registro_reg ADD creg_expedientenombre varchar(200);

ALTER TABLE public.webservice_wbsp ADD COLUMN cwbs_tipo varchar(1) NOT NULL DEFAULT 'A';

UPDATE public.webservice_wbsp SET cwbs_tipo = 'M' WHERE cwbs_codigo LIKE 'MJS%';
