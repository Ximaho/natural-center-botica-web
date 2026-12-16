-- psql -U postgres -d natural_center -f sql/migracion_v2.sql
-- Pasa tu base actual al esquema nuevo SIN borrar datos. Se puede ejecutar más de una vez.
BEGIN;
-- 1) Columna activo (borrado lógico) en todas las tablas que no la tenían
ALTER TABLE sucursal       ADD COLUMN IF NOT EXISTS activo BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE categoria      ADD COLUMN IF NOT EXISTS activo BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE usuario        ADD COLUMN IF NOT EXISTS activo BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE inventario     ADD COLUMN IF NOT EXISTS activo BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE pedido         ADD COLUMN IF NOT EXISTS activo BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE detalle_pedido ADD COLUMN IF NOT EXISTS activo BOOLEAN NOT NULL DEFAULT TRUE;
-- 2) Rol VENDEDOR (pertenece a una sucursal)
ALTER TABLE usuario ADD COLUMN IF NOT EXISTS sucursal_id INT REFERENCES sucursal(id);
DO $$ DECLARE r RECORD; BEGIN
  FOR r IN SELECT conname FROM pg_constraint WHERE conrelid = 'usuario'::regclass AND contype = 'c' AND pg_get_constraintdef(oid) LIKE '%rol%' LOOP
    EXECUTE format('ALTER TABLE usuario DROP CONSTRAINT %I', r.conname);
  END LOOP;
END $$;
ALTER TABLE usuario ADD CONSTRAINT usuario_rol_check CHECK (rol IN ('ADMIN','VENDEDOR','CLIENTE'));
ALTER TABLE usuario ADD CONSTRAINT usuario_vend_suc_chk CHECK (rol <> 'VENDEDOR' OR sucursal_id IS NOT NULL);
INSERT INTO usuario(nombre,correo,clave_hash,rol,sucursal_id)
  SELECT 'Vendedor '||s.ciudad, 'vendedor.'||lower(translate(s.ciudad,'áéíóú','aeiou'))||'@naturalcenter.co', encode(sha256('vendedor123'::bytea),'hex'), 'VENDEDOR', s.id FROM sucursal s
  ON CONFLICT (correo) DO NOTHING;
-- 3) Datos del cliente (barrio, municipio, fecha de registro)
CREATE TABLE IF NOT EXISTS cliente(usuario_id INT PRIMARY KEY REFERENCES usuario(id) ON DELETE CASCADE, barrio VARCHAR(60), municipio VARCHAR(60),
  fecha_registro DATE NOT NULL DEFAULT CURRENT_DATE, activo BOOLEAN NOT NULL DEFAULT TRUE);
INSERT INTO cliente(usuario_id) SELECT id FROM usuario WHERE rol = 'CLIENTE' ON CONFLICT DO NOTHING;
-- 4) Descuentos con fechas: los porcentajes que había en producto pasan a la tabla descuento (vigentes 1 año; ajústalos en /admin/descuentos)
CREATE TABLE IF NOT EXISTS descuento(id SERIAL PRIMARY KEY, producto_id INT NOT NULL REFERENCES producto(id), porcentaje NUMERIC(5,2) NOT NULL CHECK (porcentaje > 0 AND porcentaje <= 90),
  fecha_inicio DATE NOT NULL, fecha_fin DATE NOT NULL, activo BOOLEAN NOT NULL DEFAULT TRUE, CHECK (fecha_fin >= fecha_inicio));
ALTER TABLE detalle_pedido ADD COLUMN IF NOT EXISTS porcentaje_descuento NUMERIC(5,2) NOT NULL DEFAULT 0;
DO $$ BEGIN
  IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'producto' AND column_name = 'descuento_pct') THEN
    INSERT INTO descuento(producto_id,porcentaje,fecha_inicio,fecha_fin) SELECT id, descuento_pct, CURRENT_DATE, CURRENT_DATE + 365 FROM producto WHERE descuento_pct > 0;
    ALTER TABLE producto DROP COLUMN descuento_pct;
  END IF;
END $$;
-- 5) Estados permitidos del pedido
ALTER TABLE pedido DROP CONSTRAINT IF EXISTS pedido_estado_chk;
ALTER TABLE pedido ADD CONSTRAINT pedido_estado_chk CHECK (estado IN ('PENDIENTE','LISTO','ENTREGADO','CANCELADO'));
COMMIT;
