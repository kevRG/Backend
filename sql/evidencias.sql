-- AguaAlerta: deja que evidencias_reporte guarde las fotos que manda el formulario de reportes.
-- El front manda cada foto como imagen JPEG en base64 (data URL), que mide decenas de KB y no
-- cabe en VARCHAR(255). Se corre una sola vez en el SQL Editor de Neon; no borra datos.
ALTER TABLE evidencias_reporte ALTER COLUMN url_fotografia TYPE TEXT;
