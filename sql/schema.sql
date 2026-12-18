-- createdb natural_center && psql -d natural_center -f sql/schema.sql
-- Esquema COMPLETO (instalación nueva). Si ya tienes una base creada con la versión anterior,
-- NO ejecutes este archivo (borra todo): usa sql/migracion_v2.sql.
DROP TABLE IF EXISTS favorito, detalle_pedido, pedido, descuento, inventario, producto, categoria, cliente, usuario, sucursal CASCADE;

CREATE TABLE sucursal(id SERIAL PRIMARY KEY, nombre VARCHAR(60) NOT NULL, ciudad VARCHAR(40) NOT NULL, direccion VARCHAR(120), telefono VARCHAR(20),
  activo BOOLEAN NOT NULL DEFAULT TRUE);

CREATE TABLE usuario(id SERIAL PRIMARY KEY, nombre VARCHAR(80) NOT NULL, correo VARCHAR(100) UNIQUE NOT NULL, clave_hash CHAR(64) NOT NULL,
  rol VARCHAR(10) NOT NULL CONSTRAINT usuario_rol_check CHECK (rol IN ('ADMIN','VENDEDOR','CLIENTE')),
  telefono VARCHAR(20), direccion VARCHAR(120),
  sucursal_id INT REFERENCES sucursal(id),               -- solo para VENDEDOR
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT usuario_vend_suc_chk CHECK (rol <> 'VENDEDOR' OR sucursal_id IS NOT NULL));

CREATE TABLE cliente(usuario_id INT PRIMARY KEY REFERENCES usuario(id) ON DELETE CASCADE, barrio VARCHAR(60), municipio VARCHAR(60),
  fecha_registro DATE NOT NULL DEFAULT CURRENT_DATE, activo BOOLEAN NOT NULL DEFAULT TRUE);

CREATE TABLE categoria(id SERIAL PRIMARY KEY, nombre VARCHAR(50) NOT NULL, icono VARCHAR(8), activo BOOLEAN NOT NULL DEFAULT TRUE);

CREATE TABLE producto(id SERIAL PRIMARY KEY, nombre VARCHAR(100) NOT NULL, descripcion TEXT, presentacion VARCHAR(60),
  precio NUMERIC(10,2) NOT NULL CHECK (precio >= 0),
  imagen_url VARCHAR(255), categoria_id INT NOT NULL REFERENCES categoria(id), activo BOOLEAN NOT NULL DEFAULT TRUE);

CREATE TABLE inventario(producto_id INT REFERENCES producto(id) ON DELETE CASCADE, sucursal_id INT REFERENCES sucursal(id),
  stock INT NOT NULL CHECK (stock >= 0), activo BOOLEAN NOT NULL DEFAULT TRUE, PRIMARY KEY (producto_id, sucursal_id));

CREATE TABLE descuento(id SERIAL PRIMARY KEY, producto_id INT NOT NULL REFERENCES producto(id),
  porcentaje NUMERIC(5,2) NOT NULL CHECK (porcentaje > 0 AND porcentaje <= 90),
  fecha_inicio DATE NOT NULL, fecha_fin DATE NOT NULL, activo BOOLEAN NOT NULL DEFAULT TRUE, CHECK (fecha_fin >= fecha_inicio));

CREATE TABLE pedido(id SERIAL PRIMARY KEY, usuario_id INT NOT NULL REFERENCES usuario(id), sucursal_id INT NOT NULL REFERENCES sucursal(id),
  fecha TIMESTAMP NOT NULL DEFAULT now(), tipo_entrega VARCHAR(10) NOT NULL CHECK (tipo_entrega IN ('RECOGER','DOMICILIO')),
  direccion_entrega VARCHAR(120),
  estado VARCHAR(12) NOT NULL DEFAULT 'PENDIENTE' CONSTRAINT pedido_estado_chk CHECK (estado IN ('PENDIENTE','LISTO','ENTREGADO','CANCELADO')),
  total NUMERIC(12,2) NOT NULL, activo BOOLEAN NOT NULL DEFAULT TRUE);

CREATE TABLE detalle_pedido(id SERIAL PRIMARY KEY, pedido_id INT NOT NULL REFERENCES pedido(id) ON DELETE CASCADE,
  producto_id INT NOT NULL REFERENCES producto(id), cantidad INT NOT NULL CHECK (cantidad > 0), precio_unitario NUMERIC(10,2) NOT NULL,
  porcentaje_descuento NUMERIC(5,2) NOT NULL DEFAULT 0, activo BOOLEAN NOT NULL DEFAULT TRUE);

-- HU-29: productos favoritos del cliente (un producto solo puede estar una vez por usuario)
CREATE TABLE favorito(usuario_id INT NOT NULL REFERENCES usuario(id) ON DELETE CASCADE, producto_id INT NOT NULL REFERENCES producto(id) ON DELETE CASCADE,
  fecha TIMESTAMP NOT NULL DEFAULT now(), PRIMARY KEY (usuario_id, producto_id));
CREATE INDEX favorito_producto_idx ON favorito(producto_id);

-- ===== Datos de ejemplo =====
INSERT INTO sucursal(nombre,ciudad,direccion,telefono) VALUES
 ('Natural Center + Botica Andalucía','Andalucía','Centro, Andalucía (V.)','3000000001'),
 ('Natural Center + Botica Bugalagrande','Bugalagrande','Centro, Bugalagrande (V.)','3000000002');

INSERT INTO usuario(nombre,correo,clave_hash,rol,sucursal_id) VALUES
 ('Administrador','admin@naturalcenter.co',encode(sha256('admin123'::bytea),'hex'),'ADMIN',NULL),
 ('Cliente Demo','cliente@correo.com',encode(sha256('cliente123'::bytea),'hex'),'CLIENTE',NULL),
 ('Vendedor Andalucía','vendedor.andalucia@naturalcenter.co',encode(sha256('vendedor123'::bytea),'hex'),'VENDEDOR',1),
 ('Vendedor Bugalagrande','vendedor.bugalagrande@naturalcenter.co',encode(sha256('vendedor123'::bytea),'hex'),'VENDEDOR',2);
INSERT INTO cliente(usuario_id) SELECT id FROM usuario WHERE rol = 'CLIENTE';

INSERT INTO categoria(nombre,icono) VALUES ('Plantas medicinales','🌿'),('Suplementos','💊'),('Homeopatía','💧'),('Infusiones','🍵');

INSERT INTO producto(nombre,descripcion,presentacion,precio,categoria_id,imagen_url) VALUES
 ('Sábila (aloe vera) en gel','Gel de aloe vera para uso externo e hidratación de la piel.','Frasco 250 ml',18000,1,'img/productos/sabila.svg'),
 ('Cúrcuma en polvo','Raíz de cúrcuma molida, uso culinario y como infusión.','Bolsa 100 g',12000,1,'img/productos/curcuma.svg'),
 ('Moringa en cápsulas','Suplemento dietario a base de hoja de moringa.','60 cápsulas',35000,2,'img/productos/moringa.svg'),
 ('Omega 3','Suplemento dietario de ácidos grasos omega 3.','90 cápsulas',48000,2,'img/productos/omega3.svg'),
 ('Árnica homeopática','Preparado homeopático de árnica para golpes y moretones.','Gotas 30 ml',22000,3,'img/productos/arnica.svg'),
 ('Caléndula en crema','Crema de caléndula producida en nuestro laboratorio.','Tarro 60 g',16000,3,'img/productos/calendula.svg'),
 ('Té de jengibre y limón','Infusión natural para el bienestar digestivo.','20 sobres',9500,4,'img/productos/te-jengibre.svg'),
 ('Aromática de manzanilla','Infusión relajante de manzanilla seca.','Bolsa 50 g',7000,4,'img/productos/manzanilla.svg');

INSERT INTO inventario(producto_id,sucursal_id,stock) SELECT p.id, s.id, ((p.id*7 + s.id*5) % 18) FROM producto p CROSS JOIN sucursal s;

-- Descuentos de ejemplo (vigentes 1 año desde hoy): Sábila 10 %, Moringa 15 %, Caléndula 5 %
INSERT INTO descuento(producto_id,porcentaje,fecha_inicio,fecha_fin) VALUES
 (1,10,CURRENT_DATE,CURRENT_DATE+365),(3,15,CURRENT_DATE,CURRENT_DATE+365),(6,5,CURRENT_DATE,CURRENT_DATE+365);
