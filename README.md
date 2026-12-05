# Kata 6 · Acceso a bases de datos

## Objetivo de la entrega

El objetivo de esta entrega es practicar la persistencia en Java con JDBC (`java.sql`) sin que la aplicación dependa de una base de datos concreta. Se trabaja primero con SQLite, que es un fichero que la aplicación abre directamente, 
y después con MySQL, un gestor (DBMS) que se ejecuta dentro de un contenedor Docker y al que la aplicación se conecta.

El código se organiza con arquitectura hexagonal: `PersonStore` es el puerto de salida, `SqlPersonStore` es el adaptador y cada dialecto (`SqliteDialect`, `MySqlDialect`) aporta las sentencias SQL de su motor. 
Al final se migran las personas guardadas en SQLite a MySQL cambiando solo la conexión y el dialecto.

## Cómo compilar y ejecutar MySQL

El proyecto se gestiona con Maven y MySQL se despliega con Docker Compose. Es necesario tener Docker Desktop abierto antes de empezar.

1. Crear la carpeta de la base de datos SQLite (`db/` no se subió al repositorio, pero se muestra en el vídeo):
   ```
   db/sqlite
   ```
2. Desde un archivo docker-compose.yaml en la raíz del proyecto levantar MySQL y Adminer desde la terminal con Docker Desktop abierto:
   ```
   docker compose up --build -d
   ```
3. Cuando los contenedores estén en verde, ejecutar la clase `software.ulpgc.katas.Main` desde IntelliJ.

El `Main` abre dos conexiones; desde el Docker Desktop abrimos el `http://localhost:8080` y vemos el Adminer ejecutándose en el navegador.

## Instrucciones para comprobar

Con Docker Desktop abierto y con `mysql` y `adminer` en verde, ejecutar `Main`. En la consola aparecen las personas leídas desde MySQL, por ejemplo:

```
Person[id=1, name=Carlos, birthday=...]
Person[id=2, name=María, birthday=...]
```

Enlace al navegador para ver la tabla en MySQL:

http://localhost:8080 (Adminer) → Sistema: MySQL, Servidor: `mysql-db`, Usuario: `user`, Contraseña: `1234`, Base de datos: `people`.

La base SQLite se puede abrir con DB Browser for SQLite en `db/sqlite/people.db`.

## Dependencias y versiones de JDK

- Gestor de dependencias: Maven.
- JDK: 26.
- Docker Desktop con Docker Compose.
- Imágenes Docker:
  - `mysql:8.4`
  - `adminer`
- Librerías:
  - SQLite JDBC (`org.xerial:sqlite-jdbc:3.54.1.0`): driver de SQLite.
  - MySQL Connector/J (`com.mysql:mysql-connector-j:26.10.0`): driver de MySQL.
  - `java.sql` (incluido en el JDK): interfaz común (`Connection`, `Statement`, `PreparedStatement`, `ResultSet`).
- Herramientas: DB Browser for SQLite para ver `people.db`.

## Estructura de la entrega y clases principales

```
kata6/
├── .gitignore
├── README.md
├── docker-compose.yaml                     # Despliegue de MySQL y Adminer
├── pom.xml                                 # Drivers de SQLite y MySQL
├── db/                                     # No se sube (se genera al ejecutar)
│   ├── sqlite/people.db
│   └── mysql/
└── src/main/java/software/ulpgc/katas/
    ├── Main.java                           # Migra las personas de SQLite a MySQL
    ├── architecture/
    │   ├── model/
    │   │   └── Person.java                 # record (id, name, birthday)
    │   └── ports/
    │       └── PersonStore.java            # Puerto: loadAll, load, store
    └── infrastructure/
        ├── adapters/
        │   └── SqlPersonStore.java         # Adaptador JDBC + interfaz SqlDialect
        └── dialects/
            ├── SqliteDialect.java          # Sentencias SQL de SQLite
            └── MySqlDialect.java           # Sentencias SQL de MySQL
```

## Descripción de la arquitectura

```
Main --> PersonStore (puerto) --> SqlPersonStore (adaptador) --> Connection
                                         │
                                         └── SqlDialect --> SqliteDialect  (jdbc:sqlite:db/sqlite/people.db)
                                                        └-> MySqlDialect   (jdbc:mysql://localhost:3306/people)
```

- **Person**: modelo de dominio, un `record` con `id`, `name` y `birthday` (`Instant`). No sabe nada de SQL.
- **PersonStore**: puerto de salida. Dice qué necesita la aplicación (cargar todas las personas, cargar una por id y guardar una o varias), no cómo se hace. Extiende `Closeable` para poder usarlo en un `try-with-resources`.
- **SqlPersonStore**: adaptador. Recibe la conexión y el dialecto. En el constructor desactiva el autocommit, prepara el insert y crea la tabla. Convierte cada fila del `ResultSet` en un `Person` mediante métodos privados, de modo que el `ResultSet` nunca sale de la clase. Los `store` hacen `commit` al final, así que si algo falla a mitad de una lista no queda nada a medias. `close` cierra los statements y la conexión.
- **SqlDialect**: interfaz interna con las sentencias de cada motor (idea de Abstract Factory): el adaptador siempre hace lo mismo y el dialecto le da el SQL concreto.
- **SqliteDialect / MySqlDialect**: cambian los tipos de la tabla y el upsert (`ON CONFLICT ... DO UPDATE` en SQLite y `ON DUPLICATE KEY UPDATE` en MySQL). Las consultas de lectura son iguales.

### Tabla `people`

| Columna  | SQLite    | MySQL          | Descripción                          |
|----------|-----------|----------------|--------------------------------------|
| id       | INTEGER   | INT            | Clave primaria                       |
| name     | TEXT      | VARCHAR(255)   | Nombre de la persona                 |
| birthday | INTEGER   | BIGINT         | Fecha de nacimiento en segundos (epoch) |

### Servicios de Docker Compose

| Servicio  | Imagen      | Puerto | Datos de acceso                                  |
|-----------|-------------|--------|--------------------------------------------------|
| mysql-db  | mysql:8.4   | 3306   | base de datos `people`, usuario `user`, contraseña `1234` |
| adminer   | adminer     | 8080   | interfaz web para consultar MySQL                |

Las credenciales son solo de desarrollo local para el contenedor de la kata.

## Repetición de la kata

La kata se ha repetido tres veces con el mismo alcance y la misma secuencia de commits (conexión, tabla, inserción y lectura, modelo, puerto, adaptador, dialecto SQLite, MySQL con Docker, dialecto MySQL y migración):

| Rama           | Contenido                                  |
|----------------|--------------------------------------------|
| `repetition-1` | Primera repetición completa                |
| `repetition-2` | Segunda repetición completa                |
| `develop`      | Tercera repetición, la que se graba en el vídeo |
| `master`       | Versión final evaluable (merge de `develop` + README) |

## Flujo de Git usado

1. Creación del proyecto y configuración inicial (`.gitignore` con `target/`, `.idea/` y `db/`). Commit: «Project created».
2. Desarrollo de la kata paso a paso mediante commits, una rama por repetición:
   - Add SQLite connection with JDBC driver
   - Create, insert and read people with PreparedStatement
   - Add Person record
   - Add PersonStore port
   - Add store methods with manual commit
   - Add SqliteDialect and fix Main class
   - Add MySQL container with docker compose
   - Add MySqlDialect
   - Migrate people from SQLite to MySQL
3. Merge de `develop` a `master` y creación del README.
4. Push de todas las ramas al repositorio remoto en GitHub.

## Cómo clonar y comprobar que compila

1. Abrir IntelliJ IDEA.
2. En la pantalla de inicio, seleccionar **Clone Repository**.
3. Pegar la URL del repositorio https://github.com/catthyy25/kata6 y cambiar la carpeta de destino.
4. Esperar a que Maven cargue las dependencias, crear la carpeta `db/sqlite`, abrir Docker Desktop y seguir los pasos de "Cómo compilar y ejecutar".

## Evidencias de verificación y pruebas

- Se comprobó que, sin el driver en el `pom.xml`, la conexión falla con `SQLException` (*No suitable driver*), porque `java.sql` es solo la interfaz; al añadir `sqlite-jdbc` se crea `people.db`.
- Se comprobó en DB Browser que la tabla `people` se crea y que las personas insertadas aparecen.
- Se comprobó que volver a ejecutar no duplica filas: el upsert actualiza la persona si el id ya existe.
- Se comprobó que `docker compose up -d` deja `mysql` y `adminer` en verde.
- Se comprobó que, sin `mysql-connector-j`, la migración falla, y que al añadirlo las personas de SQLite aparecen en la tabla `people` de MySQL (consola y Adminer).

## Atajos de teclado utilizados

| Atajo           | Uso                                                                 |
|-----------------|---------------------------------------------------------------------|
| Alt + Enter     | Acciones rápidas del IDE: importar clases, *Implement methods*.     |
| Alt + Ins       | Crear un nuevo package, clase o archivo.                            |
| Control + K     | Abrir la ventana de commit para escribir el mensaje.                |
| Control + Enter | Confirmar y realizar el commit.                                     |
| Alt + 9         | Abrir la ventana de Git para ver ramas y commits.                   |

## Vídeo explicativo

Enlace en YouTube: *(pendiente de añadir)*
