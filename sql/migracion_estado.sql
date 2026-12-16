-- Para bases YA creadas (no borra datos): limita los estados del pedido (HU-21).
-- psql -U postgres -d natural_center -f sql/migracion_estado.sql
ALTER TABLE pedido DROP CONSTRAINT IF EXISTS pedido_estado_chk;
ALTER TABLE pedido ADD CONSTRAINT pedido_estado_chk CHECK (estado IN ('PENDIENTE','LISTO','ENTREGADO','CANCELADO'));
