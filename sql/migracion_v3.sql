-- psql -U postgres -d natural_center -f sql/migracion_v3.sql
-- Para bases YA creadas (no borra datos). Se puede ejecutar más de una vez.
--   HU-29: tabla de productos favoritos.
--   HU-20: asigna una imagen de ejemplo a los 8 productos de muestra que aún no tengan una.
BEGIN;

CREATE TABLE IF NOT EXISTS favorito(
  usuario_id INT NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
  producto_id INT NOT NULL REFERENCES producto(id) ON DELETE CASCADE,
  fecha TIMESTAMP NOT NULL DEFAULT now(),
  PRIMARY KEY (usuario_id, producto_id));
CREATE INDEX IF NOT EXISTS favorito_producto_idx ON favorito(producto_id);

UPDATE producto SET imagen_url = v.url
  FROM (VALUES
    ('Sábila (aloe vera) en gel','img/productos/sabila.svg'),
    ('Cúrcuma en polvo','img/productos/curcuma.svg'),
    ('Moringa en cápsulas','img/productos/moringa.svg'),
    ('Omega 3','img/productos/omega3.svg'),
    ('Árnica homeopática','img/productos/arnica.svg'),
    ('Caléndula en crema','img/productos/calendula.svg'),
    ('Té de jengibre y limón','img/productos/te-jengibre.svg'),
    ('Aromática de manzanilla','img/productos/manzanilla.svg')) AS v(nombre,url)
  WHERE producto.nombre = v.nombre AND (producto.imagen_url IS NULL OR producto.imagen_url = '');

COMMIT;
