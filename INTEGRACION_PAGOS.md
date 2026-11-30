# Pagos QR (Yape / Plin) y barra de progreso

Este documento explica cómo se conectaron los QRs con el progreso financiero de Kallpa Solidary.

## 1. Situación anterior

- El modal de "Donar dinero" mostraba el QR de Yape y un formulario de tarjeta que **no enviaba nada**.
- Plin existía sólo como imagen huérfana en `backend/src/main/resources/static/assets/Plin.png`.
- La barra de las campañas usaba `Campana.porcentaje`, un número sembrado a mano que nadie recalculaba.
- En Reportes, el monto era `0` y la barra global estaba fija en `75%`.
- No existía ningún campo de dinero (`monto`) ni verificación de pagos.

## 2. Situación actual

### Flujo completo

1. El donante elige campaña y pulsa **Donar**.
2. En el modal elige **Yape** o **Plin**, escanea el QR y paga al número `929 612 926`.
3. Pulsa **Ya realicé el pago** y registra: nombre, monto, código de operación y fecha.
4. Se crea una `DonacionMonetaria` con estado `REGISTRADO`.
   - Requiere sesión iniciada (`POST /api/donaciones-monetarias` es `authenticated()`).
   - El código de operación es único por método de pago (evita duplicados).
5. Un ADMIN ve el pago en **Gestión → Donaciones Monetarias** y lo **Verifica** o **Rechaza**.
6. Al verificar, en la misma transacción:
   - la donación pasa a `VERIFICADO`;
   - se suman **todos** los pagos verificados de esa campaña;
   - se recalcula `Campana.porcentaje = min(100, recaudado / meta * 100)`;
   - se guarda el porcentaje y se expone `recaudado` al frontend.
7. Al volver a cargar `/api/campanas`, la tarjeta muestra el avance real y en Reportes el KPI y la barra global salen de `GET /api/reportes/kpis`.

El recálculo es **desde la fuente**, no incremental: verificar dos veces o rechazar un pago nunca duplica el monto.

### Archivos principales

| Capa | Archivo |
|---|---|
| Entidad monetaria | `backend/src/main/java/pe/utp/proyectofinal/entity/DonacionMonetaria.java` |
| Repositorio y sumas | `backend/src/main/java/pe/utp/proyectofinal/repository/DonacionMonetariaRepository.java` |
| Servicio y aprobación manual | `backend/src/main/java/pe/utp/proyectofinal/service/DonacionMonetariaService.java` |
| Cálculo por campaña | `backend/src/main/java/pe/utp/proyectofinal/service/CampanaService.java` |
| API de pagos | `backend/src/main/java/pe/utp/proyectofinal/controller/DonacionMonetariaController.java` |
| API de reportes | `backend/src/main/java/pe/utp/proyectofinal/controller/ReporteApiController.java` |
| Modal Yape/Plin | `frontend/src/pages/Campanas.tsx` |
| Barra por campaña | `frontend/src/components/CampaignCard.tsx` |
| Panel ADMIN | `frontend/src/pages/DonacionesMonetarias.tsx` |
| Barra global | `frontend/src/pages/Reportes.tsx` |
| Prueba de integración | `backend/src/test/java/pe/utp/proyectofinal/DonacionMonetariaIntegrationTest.java` |

### Endpoints nuevos

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/donaciones-monetarias?estado=...` | público | Lista pagos (opcionalmente filtrados) |
| GET | `/api/donaciones-monetarias/{id}` | público | Detalle de un pago |
| POST | `/api/donaciones-monetarias` | autenticado | Registra un yapeo/plin |
| POST | `/api/donaciones-monetarias/{id}/verificar` | ADMIN | Aprueba y recalcula progreso |
| POST | `/api/donaciones-monetarias/{id}/rechazar` | ADMIN | Rechaza y recalcula progreso |
| DELETE | `/api/donaciones-monetarias/{id}` | ADMIN | Elimina y recalcula progreso |
| GET | `/api/reportes/kpis` | público | KPIs reales (incluye `totalMontoRecaudado`) |
| GET | `/api/reportes/movimientos` | público | Movimientos de bienes y de dinero |

Ejemplo de registro:

```json
POST /api/donaciones-monetarias
{
  "nombreDonante": "Ana Pérez",
  "monto": 250.00,
  "codigoOperacion": "123456",
  "metodoPago": "yape",
  "campanaId": 4,
  "fechaDonacion": "2026-11-30"
}
```

## 3. Verificación manual

La aprobación es **100% manual**: el ADMIN revisa el código de operación y decide. No se integró ValidAPI ni otro proveedor automático porque no hay credenciales, documentación de payload ni firma disponibles, y el flujo acordado no lo necesita.

Si en el futuro se quiere verificación automática, se añadiría un servicio en `DonacionMonetariaService.verificar` (o un webhook que llame a ese mismo método). No haría falta cambiar la entidad, el frontend ni la forma de calcular el progreso.

## 4. Base de datos y despliegue

- `spring.jpa.hibernate.ddl-auto=update` crea la tabla `donaciones_monetarias` automáticamente al desplegar.
- `DataInitializer` siembra 3 pagos verificados y 1 registrado **sólo si la tabla está vacía**, y recalcula los porcentajes iniciales.
- La columna `porcentaje` sigue existiendo para compatibilidad, pero ahora es derivada: se recalcula al listar campañas y al verificar/rechazar/eliminar pagos.
- El QR de Plin se copió a `frontend/public/assets/Plin.png` para que Vite lo incluya en el build y el Dockerfile lo sirva junto a la API.

## 5. Prueba

```bash
cd backend && mvn test
cd frontend && npm run build
```

`DonacionMonetariaIntegrationTest` valida con H2 que un pago de S/ 250 en una campaña con meta S/ 1000 pasa de `0%` a `25%`, que `recaudado` es `250` y que el KPI global incluye el monto. Borrarlo no rompe la aplicación, pero se recomienda conservarlo porque es la única prueba que protege el recálculo de la barra.
