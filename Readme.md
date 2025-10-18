[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/Y0TCqZ-6)
# Parcial 2: Computación en internet I

Docentes: Alejandro Muñoz, Nicolas Salazar y Santiago Guitierrez.

Entrega: viernes, 17 de octubre

Tiempo para desarrollarlo: 1 hora y 40 minutos



## Consideraciones y restricciones

1.	El estudiante podrá visualizar sus apuntes del curso, así como repositorios relacionados al contexto del curso. No Podrá hacer uso de internet y búsquedas de código a través del navegador.
2.	El estudiante no podrá hacer uso de ningún tipo de herramienta relacionada con IA Generativa como lo son: Chat GPT, Gemini, Copilot, Claude y similares. 
3.	El estudiante no podrá hacer uso de ningún dispositivo electrónico además del computador del laboratorio para realizar la evaluación.

> ⚠️ **Nota importante:**  
>De realizar alguna acción no permitida se anulará el examen y se hará el respectivo reporte al departamento para iniciar un proceso disciplinario.

# Warehouse Manager

Sistema de gestión de suministros para una bodega.

## Contexto de la asignación

Eres parte del equipo de desarrollo de un sistema de gestión para bodegas industriales.
La gerencia te ha solicitado construir una aplicación llamada Warehouse Manager, cuyo propósito es permitir a los encargados de la bodega organizar y controlar los diferentes suministros (supplies) almacenados.

Cada bodega (Warehouse) cuenta con un saldo total que representa el valor monetario de todos sus suministros, y un saldo disponible que refleja el valor actual disponible para operaciones (por ejemplo, para ventas o envíos).

A partir de este inventario, el encargado puede registrar nuevos suministros, actualizar las existencias (aumentar o disminuir la cantidad de un suministro), y calcular el valor total de la bodega con base en los precios unitarios de cada suministro.

## 🎯 Objetivos del sistema

El sistema debe permitir que los usuarios:

- Creen suministros (supply) con un nombre, precio y cantidad inicial.

- Aumentar la cantidad de un suministro existente.

- Disminuir la cantidad de un suministro existente, debe verificar la existencia del suministro.

- Consulten el estado actual de la bodega. devolviendo valor total del inventario y el detalle de cada suministro.


## ⚙️ Arquitectura general

### Modelo propuesto

Tenga en cuenta que el siguiente diagrama es una propuesta, usted puede hacer las modificaciones que considere necesarias.

![alt text](image.png)

El sistema se basa en un servidor TCP que escucha solicitudes en formato JSON en un puerto (por defecto, **5001**) y responde con mensajes en el mismo formato.

Cada cliente se conecta a través de un Socket y envía una petición con una acción (action) y un conjunto de datos (data).

Ejemplo de solicitud añadir elemento
```json
{
  "action": "ADD_SUPPLY",
  "data": {
    "name": "Tuerca",
    "price":"1000.0",
    "quantity": "5"
  }
}
// respuesta esperada
{
  "status": "ok",
  "data": {
    "name": "Tuerca",
    "price": 1000.0,
    "quantity":5,
    "warehouse": {
      "totalValue": 5000.0,
    }
  }
}
```

Ejemplo de solicitud incrementar cantidad para elemento
```json
{
  "action": "INCREASE_SUPPLY",
  "data": {
    "name": "Tuerca",
    "amount": "10.0"
  }
}
// respuesta esperada
{
  "status": "ok",
  "data": {
    "name": "Tuerca",
    "price": 1000.0,
    "quantity":10,
    "warehouse": {
      "totalValue": 10000.0,
    }
  }
}
```

Ejemplo de solicitud decrementar cantidad para elemento
```json
{
  "action": "DECREASE_SUPPLY",
  "data": {
    "name": "Tuerca",
    "amount": "7"
  }
}
// respuesta esperada
{
  "status": "ok",
  "data": {
    "name": "Tuerca",
    "price": 1000.0,
    "quantity":7,
    "warehouse": {
      "totalValue": 7000.0,
    }
  }
}
```

Ejemplo de solicitud obtener warehouse
```json
{
  "action": "GET_WAREHOUSE",
  "data": {
  }
}
// respuesta esperada
{
  "status": "ok",
  "data": {
    "totalValue": 4000.0,
    "supplies": [{
        "name": "Tuerca",
        "quantity": 8.0,
        "unitPrice":1000.0
    }]
  }
}

```


### Ejecución

1. Ejecutar las pruebas con Gradle o JUnit

    Con Gradle:
    
```bash
./gradlew test
```

2. Con JUnit directamente (si usas VS Code o IntelliJ, puedes correr PocketServiceTest desde el IDE).

## Criterios de evaluación


| **Criterio**             | **Descripción**                                                                                 | **Peso** |
|---------------------------|------------------------------------------------------------------------------------------------|-----------|
| **Funcionalidad básica y calidad de código**  | Implementación de los servicios según las reglas de negocio                                        | 40%       |
| **Persistencia y consistencia** | Los datos de los bolsillos se persisten con JDBC de manera consistente       | 10%       |
| **Concurrencia**          | El servidor usa hilos para atender multiples clientes y maneja la sincronización de accesos concurrentes   | 10%       |
| **Pruebas** | Porcentaje de pruebas que pasan * 5                      | 40%       |
