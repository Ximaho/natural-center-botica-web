#  Natural Center + Botica

Aplicación web para la **exhibición y venta virtual de productos de medicina natural** de Natural Center + Botica, con sucursales en **Andalucía** y **Bugalagrande** (Valle del Cauca).

Proyecto final de la asignatura **Desarrollo de Software I** — Facultad de Ingeniería, 2026.

**Equipo:** 
- Arroyave Isabella - 2459623
- Cocoma Tascon Josue David - 2477087
- Montaño Vergara Juan Diego - 2477334
- Palomino Murcia Kevin Santiago - 2477200
- Polania Navarro Juan Manuel- 2477452


---

## Descripción

El negocio atiende en sus locales y a domicilio, pero no tiene un catálogo digital propio: los precios y la disponibilidad se consultan por mensajería. Este prototipo permite que el cliente consulte un catálogo actualizado, vea precio, descuento y existencias por sucursal, y realice pedidos en línea; y que el administrador mantenga el catálogo vigente.

## Funcionalidades

**Cliente**
- Catálogo con búsqueda por nombre y filtro por categoría.
- Detalle del producto: descripción, presentación, precio, descuento y existencias por sucursal.
- Carrito de compras.
- Registro e inicio de sesión.
- Confirmación de pedido (recoger en sucursal o a domicilio) y consulta de "Mis pedidos".

- Mi perfil: teléfono, dirección, barrio, municipio y contraseña (la dirección se usa al pedir a domicilio).
- **Favoritos** (HU-29): el corazón ♡ de cada producto (catálogo y detalle) lo guarda en "♥ Favoritos". Quien no ha iniciado sesión va al login. Los favoritos de un producto oculto no se muestran, pero se conservan y reaparecen si se reactiva.
- **Imágenes** (HU-20): cada producto muestra su imagen (URL o ruta del proyecto) y, si no tiene o la URL falla, el emoji de su categoría. Los 8 productos de ejemplo traen imágenes en `img/productos/`.
- **Uso desde el celular** (HU-22): menú desplegable ☰, tarjetas de dos columnas, tablas del carrito, de pedidos y del administrador convertidas en tarjetas, y campos y botones de tamaño táctil.

**Vendedor** (pertenece a una sucursal)
- Ve y cambia el estado de los pedidos **de su sucursal**.
- Actualiza las existencias de su sucursal.

**Administrador**
- Crear y editar productos (HU-17 y HU-18): nombre, descripción, presentación, precio, categoría e imagen opcional, con vista previa de la imagen. Si el formulario tiene un error se vuelve a mostrar con lo escrito.
- Gestionar el stock de cada sucursal (HU-19): un campo por sucursal en el mismo formulario; el producto y todo su stock se guardan en **una sola transacción**. La tabla muestra el stock de cada sucursal.
- "Eliminar" oculta el producto del catálogo sin borrar el historial de pedidos; se puede reactivar (HU-16). Pide confirmación al ocultar y avisa el resultado.
- Descuentos con porcentaje y fechas de inicio y fin.
- Pedidos de todas las sucursales y cambio de estado (PENDIENTE, LISTO, ENTREGADO, CANCELADO). Cancelar devuelve las unidades al inventario.
- Usuarios: crear administradores y vendedores, activar o desactivar cuentas.
- **Reportes de ventas** (HU-25): ventas por sucursal y 5 productos más vendidos, con rango de fechas opcional. No cuenta pedidos cancelados.

**Reglas de negocio**
- Al confirmar un pedido se valida y descuenta el inventario de la sucursal elegida en **una sola transacción**: si falta stock, no se guarda nada.
- `/admin/*` solo para `ADMIN`; `/vendedor/*` solo para `VENDEDOR`; `/pedido` y `/perfil` requieren sesión iniciada.
- Si un producto del carrito se oculta o deja de existir, se quita del carrito y se avisa al cliente.
- Los pedidos guardan el precio y el % de descuento del momento de la compra.

## Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Backend | Servlets y JSP (Jakarta EE 10), JSTL |
| Frontend | HTML y CSS |
| Base de datos | PostgreSQL (JDBC) |
| Construcción | Maven (empaquetado `.war`) |
| Servidor | Apache Tomcat 10.1 |

> Tomcat debe ser la versión **10.1** (la 9 no funciona, el proyecto usa `jakarta.*`).

## Estructura del proyecto

```
natural-center/
├── pom.xml
├── sql/
│   ├── schema.sql              # instalación nueva: tablas + datos de ejemplo
│   ├── migracion_v2.sql        # actualiza una base vieja SIN borrar datos
│   ├── migracion_v3.sql        # agrega favoritos (HU-29) e imágenes de ejemplo (HU-20) SIN borrar datos
│   └── migracion_estado.sql    # solo los estados del pedido (ya va dentro de migracion_v2)
└── src/main/
    ├── java/com/naturalcenter/
    │   ├── Db.java             # conexión y utilidades JDBC
    │   ├── AuthFilter.java     # codificación UTF-8 y control de acceso
    │   ├── AuthServlet.java    # login, registro y logout
    │   ├── CatalogoServlet.java# catálogo y detalle de producto
    │   ├── CarritoServlet.java # carrito (en sesión)
    │   ├── FavoritoServlet.java# productos favoritos (HU-29)
    │   ├── PedidoServlet.java  # confirmación y listado de pedidos
    │   ├── PerfilServlet.java  # mi perfil (HU-24)
    │   ├── AdminServlet.java   # CRUD de productos y stock
    │   ├── AdminPedidosServlet.java    # pedidos y estados: admin y vendedor (HU-21)
    │   ├── AdminDescuentosServlet.java # descuentos con fechas
    │   ├── AdminUsuariosServlet.java   # crear/activar usuarios
    │   ├── VendedorStockServlet.java   # stock de la sucursal del vendedor
    │   └── ReportesServlet.java        # reporte de ventas (HU-25)
    └── webapp/
        ├── index.jsp
        ├── css/style.css
        ├── img/productos/      # imágenes de ejemplo de los 8 productos
        └── WEB-INF/
            ├── web.xml
            └── jsp/            # vistas (catálogo, carrito, admin, etc.)
```

## Modelo de datos

Diez tablas: `sucursal`, `usuario`, `cliente`, `categoria`, `producto`, `inventario`, `descuento`, `pedido`, `detalle_pedido` y `favorito` (usuario + producto, llave primaria compuesta). Nada se borra: las tablas llevan `activo`; `favorito` es la excepción, porque quitar un favorito sí elimina la fila.

## Requisitos previos

- JDK 17 o superior
- Maven 3.9+
- PostgreSQL
- Apache Tomcat 10.1

## Instalación y ejecución

### 1. Crear la base de datos

```bash
# Si ya tienes una base creada con la versión anterior, NO uses schema.sql (borra todo):
#   psql -U postgres -d natural_center -f sql/migracion_v2.sql   (si viene de antes de los descuentos)
#   psql -U postgres -d natural_center -f sql/migracion_v3.sql   (favoritos e imágenes de ejemplo)
psql -U postgres -c "CREATE DATABASE natural_center ENCODING 'UTF8' TEMPLATE template0 LOCALE_PROVIDER icu ICU_LOCALE 'es-CO';"
psql -U postgres -d natural_center -f sql/schema.sql
```

> En Windows, si ves caracteres raros en la consola, ejecuta antes `set PGCLIENTENCODING=UTF8`.
> Si la creación de la base falla por `LOCALE_PROVIDER`, usa `LC_COLLATE 'C' LC_CTYPE 'C'` en su lugar.

### 2. Configurar la conexión

Por defecto la aplicación se conecta a `localhost:5432`, base `natural_center`, usuario `postgres`. Se cambia con variables de entorno:

| Variable | Valor por defecto |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/natural_center` |
| `DB_USER` | `postgres` |
| `DB_PASS` | `postgres` |

Windows (CMD): `set DB_PASS=tu_clave` · Linux/macOS: `export DB_PASS=tu_clave`

### 3. Compilar

```bash
mvn clean package
```

Genera `target/natural-center.war`.

### 4. Desplegar en Tomcat

Windows (CMD):

```bat
set CATALINA_HOME=C:\tomcat
set DB_PASS=tu_clave
copy /y target\natural-center.war C:\tomcat\webapps\
C:\tomcat\bin\startup.bat
```

Linux/macOS:

```bash
export CATALINA_HOME=/opt/tomcat
export DB_PASS=tu_clave
cp target/natural-center.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh
```

Abre **http://localhost:8080/natural-center/**

### Redesplegar después de cambiar código

```bat
mvn clean package
C:\tomcat\bin\shutdown.bat
rmdir /s /q C:\tomcat\webapps\natural-center
rmdir /s /q C:\tomcat\work\Catalina\localhost\natural-center
copy /y target\natural-center.war C:\tomcat\webapps\
C:\tomcat\bin\startup.bat
```

Después recarga el navegador con `Ctrl + F5`.

## Cuentas de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@naturalcenter.co` | `admin123` |
| Vendedor Andalucía | `vendedor.andalucia@naturalcenter.co` | `vendedor123` |
| Vendedor Bugalagrande | `vendedor.bugalagrande@naturalcenter.co` | `vendedor123` |
| Cliente | `cliente@correo.com` | `cliente123` |

## Solución de problemas

| Problema | Causa probable |
|---|---|
| `CATALINA_HOME environment variable is not defined correctly` | Falta `set CATALINA_HOME=C:\tomcat` en esa terminal. |
| `relation "favorito" does not exist` | Falta ejecutar `sql/migracion_v3.sql` en la base ya creada. |
| Error 404 | El `.war` no está en `webapps`, Tomcat no terminó de arrancar, o se usa Tomcat 9. |
| Error 500 | Contraseña de base de datos incorrecta (`DB_PASS`) o PostgreSQL apagado. Revisar `logs/` de Tomcat. |
| Tildes o emojis rotos | Versión anterior desplegada: redesplegar borrando `webapps/natural-center` y `work/Catalina/localhost/natural-center`. |
| `mvn` no se reconoce | Maven no está en el `Path`. |

## Alcance del prototipo

Este es un prototipo académico. Queda fuera de su alcance: pasarela de pagos, subida de imágenes (se usa una URL opcional), recuperación de contraseña, envío de PDF por correo y sincronización con el sistema de punto de venta. Los reportes son consultas en pantalla (sin PDF ni gráficos). Las contraseñas se almacenan con SHA-256; para un entorno real se recomienda usar un algoritmo con sal como bcrypt.
