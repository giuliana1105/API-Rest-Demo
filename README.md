# Aplicación móvil que consume API

**MATERIA:** Aplicaciones móviles  
**DOCENTE:** Ing. Diego Trejo  
**ESTUDIANTE:** Giuliana Espinoza  
**FECHA:** 04 de Mayo del 2026  

---

## Tabla de Contenidos

1. [Creación de la API](#1-creación-de-la-api)  
2. [Lista de todos los registros](#2-lista-de-todos-los-registros)  
3. [Crear un nuevo registro](#3-crear-un-nuevo-registro)  
4. [Buscar un registro por ID](#4-buscar-un-registro-por-id)  
5. [Eliminar un registro por ID](#5-eliminar-un-registro-por-id)  
6. [Editar un registro](#6-editar-un-registro)  

---

## 1. Creación de la API

Se muestra el panel principal del proyecto en **mockapi.io**, donde se creó la API REST denominada **"ApiRestDemo"**.  

Se pueden observar los dos recursos configurados:
- **Marcas**
- **Vehículos**

Cada uno contiene 15 registros generados automáticamente.  

También se aprecia el **endpoint base de la API**, el cual será consumido por la aplicación móvil.
<img width="600" height="300" alt="image" src="https://github.com/user-attachments/assets/a1bd2f52-31f0-4367-b2a5-c5e8f6eb7f30" />


---

## 2. Lista de todos los registros

Se muestra la pantalla principal de la aplicación móvil con la lista completa de **marcas de vehículos** obtenida desde la API.  

Cada elemento presenta:
- ID  
- Nombre  
- País de origen  

En la interfaz se observan los botones:
- **Buscar**
- **Borrar**
- **Todas**

Además, en la parte inferior se encuentra el botón:

➕ **Agregar Marca**  

Este permite registrar nuevas marcas en la API.
<img width="250" height="500" alt="image" src="https://github.com/user-attachments/assets/0d8eba54-94a9-4a9d-8341-35978572385c" />


---

## 3. Crear un nuevo registro

Se visualiza la pantalla luego de haber agregado el registro:

**Ferrari (Italia)**  

El nuevo registro aparece con:
- **ID:** 17  

Esto confirma que la operación **POST** a la API se ejecutó correctamente.

### Formulario de creación

Se muestra el formulario **"Nueva Marca"**, donde el usuario ingresó:
- Nombre: **Ferrari**
- País: **Italia**

Al presionar el botón **"Crear"**, se realiza una petición:

```http
POST /marcas
```

Esto envía los datos al endpoint de la API y crea el nuevo registro.
<img width="689" height="733" alt="image" src="https://github.com/user-attachments/assets/acdf54bb-e303-4be8-8bf4-59cab947dd99" />


---

## 4. Buscar un registro por ID

Se muestra el resultado de la búsqueda por ID en la aplicación.  

El usuario ingresó:
- **ID:** 17  

Luego presionó **"Buscar"**, ejecutando una petición:

```http
GET /marcas/17
```

Resultado obtenido:

```
ID: 17 | Ferrari (Italia)
```

Esto demuestra que la API devuelve únicamente el registro solicitado.
<img width="250" height="500" alt="image" src="https://github.com/user-attachments/assets/c5db9032-c1cb-475b-865b-294ecca9bf74" />


---

## 5. Eliminar un registro por ID

Se muestra la lista de marcas actualizada después de eliminar el registro con ID 17.  

La marca **Ferrari** ya no aparece, lo que confirma que la petición:

```http
DELETE /marcas/17
```

se ejecutó correctamente.

### Confirmación de eliminación

Antes de eliminar, la aplicación muestra un cuadro de diálogo:

```
¿Eliminar marca con ID 17?
```

Esto evita eliminaciones accidentales y mejora la experiencia del usuario.
<img width="500" height="500" alt="image" src="https://github.com/user-attachments/assets/57ea3162-71ca-46b2-91fa-04182d2e7721" />


---

## 6. Editar un registro

Se muestra la actualización del registro con ID 2 mediante una petición **PUT**.

### Resultado final

El registro ahora aparece como:

```
Ford (Estados Unidos - Londres)
```

Esto confirma que los cambios fueron guardados correctamente en la API.

### Estado previo

Antes de la actualización, la lista mostraba:
- Toyota  
- Ford  
- Chevrolet  
- Honda  

### Formulario de edición

En el formulario **"Editar Marca"**, el usuario modificó:

- País de origen:  
  **Estados Unidos → Estados Unidos - Londres**

Al presionar **"Actualizar"**, se ejecuta la petición:

```http
PUT /marcas/2
```

### Opciones adicionales

El formulario también incluye:
-  **Eliminar Marca**
-  **Ver vehículos de esta marca**

<img width="500" height="500" alt="image" src="https://github.com/user-attachments/assets/29207f17-8908-4f97-a82a-374981b860c3" />

---
