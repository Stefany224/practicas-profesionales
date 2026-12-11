# Prácticas Profesionales · Sistema de registro

Aplicación web para que un colegio técnico registre las prácticas profesionales de sus estudiantes.
Los **estudiantes** agregan y consultan sus prácticas, y los **profesores** pueden agregar, consultar,
actualizar y eliminar las de todos los estudiantes, además de revisar el historial de cambios.

Hecha con **Spring Boot 3.5.6 (Java 21)**, **Spring MVC**, **Spring Data JPA**, **Thymeleaf**, **Spring Security**,
**PostgreSQL** (datos principales, tablas creadas con **Flyway**) y **MongoDB Atlas** (historial de auditoría).

---

## Paso 1 · Clonar el proyecto

```powershell
git clone https://github.com/Stefany224/practicas-profesionales.git
```

O descargar el ZIP desde GitHub (*Code > Download ZIP*) y descomprimirlo.

---

## Paso 2 · Crear la base de datos PostgreSQL

No hay que importar ningún respaldo. Solo se crea, una sola vez, la base vacía **`practicas_db`** y el usuario
**`practicas`** con clave **`practicas`**, que es con el que se conecta la aplicación. Las tablas y los datos de
ejemplo los carga la aplicación sola al iniciar.

1. Abrir pgAdmin y conectarse al servidor PostgreSQL.
2. Clic derecho en **Databases > Create > Database...**, nombre **`practicas_db`** y guardar.
3. Clic derecho sobre **`practicas_db`** > **Query Tool**.
4. Abrir el archivo [`crear-bd-pgadmin.sql`](crear-bd-pgadmin.sql) y ejecutarlo completo con **F5**.

---

## Paso 3 · Abrir el proyecto en Eclipse

1. **File > Import... > Maven > Existing Maven Projects > Next**.
2. En *Root Directory* elegir la carpeta del proyecto y presionar **Finish**.
3. Esperar a que Maven descargue las dependencias.

---

## Paso 4 · Configurar la conexión a MongoDB Atlas

La dirección de MongoDB lleva usuario y clave, por eso no está escrita en el código y se entrega como variable
de entorno.

1. Clic derecho sobre `src/main/java/cl/ipss/practicas/PracticasApplication.java` > **Run As > Run Configurations...**
2. Elegir **Java Application > PracticasApplication** (si no aparece, doble clic en *Java Application* para crearla).
3. Pestaña **Environment > Add...**
   - Name: `MONGODB_URI`
   - Value: `mongodb+srv://USUARIO:CLAVE@SERVIDOR/practicas_auditoria?retryWrites=true&w=majority`
4. **Apply**.

Si no se configura, la aplicación funciona igual, pero el historial de cambios no queda guardado.

---

## Paso 5 · Ejecutar

En la misma ventana presionar **Run**. Cuando en la consola aparezca `Started PracticasApplication`, abrir:

**<http://localhost:8086>**

Contraseña de profesores `profe123` y de estudiantes `estudiante123`.

| Especialidad | Profesores | Estudiantes |
|---|---|---|
| Programación | `carolina.munoz@colegio.cl`, `daniela.herrera@colegio.cl` | `valentina.rojas@alumnos.cl`, `benjamin.castro@alumnos.cl`, `javiera.munoz@alumnos.cl`, `tomas.vergara@alumnos.cl` |
| Administración | `jorge.fuentes@colegio.cl`, `patricio.vidal@colegio.cl` | `matias.gonzalez@alumnos.cl`, `fernanda.lopez@alumnos.cl`, `constanza.riquelme@alumnos.cl`, `diego.navarro@alumnos.cl` |
| Electricidad | `rodrigo.saavedra@colegio.cl`, `marcela.contreras@colegio.cl` | `camila.torres@alumnos.cl`, `sebastian.herrera@alumnos.cl`, `ignacio.pizarro@alumnos.cl`, `antonia.sepulveda@alumnos.cl` |
| Mecánica Automotriz | `luis.araya@colegio.cl`, `francisca.molina@colegio.cl` | `joaquin.bustos@alumnos.cl`, `martina.caceres@alumnos.cl`, `vicente.gallardo@alumnos.cl`, `catalina.figueroa@alumnos.cl` |