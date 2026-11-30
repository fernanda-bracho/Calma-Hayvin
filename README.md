# Calma+ - Hayvin

Aplicación Android de bienestar emocional para empleados de PYMES y usuarios particulares. Reúne herramientas para manejar el estrés, acceso a orientación psicológica y un botón SOS que avisa a personas de confianza con tu ubicación.

> Calma+ es una herramienta de apoyo. No sustituye la atención clínica ni los servicios de emergencia.

## Funcionalidades

- **Registro e inicio de sesión** con dos perfiles: Empleado y Particular.
- **Recuperación de contraseña.**
- **Respiración guiada 4-7-8**, con un círculo animado y 4 ciclos.
- **Sonidos relajantes** (catálogo de Pixabay).
- **Contacto con el psicólogo** por WhatsApp.
- **Citas de orientación psicológica:**
  - Empleado con convenio activo: sin costo.
  - Particular: $50.000 COP, con pago por tarjeta (simulado).
- **Botón SOS:** al mantenerlo presionado 3 segundos, envía por WhatsApp un mensaje con un enlace de Google Maps a un máximo de 2 contactos de emergencia. También permite llamar a la línea 123.
- **Contactos de emergencia** configurables.
- **Control de brillo** de la pantalla.

## Perfiles

| Perfil | Registro | Citas |
|---|---|---|
| Empleado | Requiere el código de una empresa afiliada | Sin costo |
| Particular | Sin código | $50.000 COP |

Para probar el perfil Empleado, usa el código de ejemplo `ALTA-2048` (Textiles Altamira).

## Requisitos

- Android Studio (incluye el JDK necesario)
- Android SDK API 36 (`compileSdk 36`; la app funciona desde Android 7.0, `minSdk 24`)
- Un emulador o un teléfono Android con la depuración USB activada

## Cómo ejecutarla

1. Clona el repositorio.
2. En Android Studio, elige **File → Open** y abre la carpeta `CalmaFinal Septiembre2026` (la que contiene `settings.gradle.kts`).
3. Espera a que termine el **Gradle sync**.
4. Elige un dispositivo y pulsa **Run**.

Para el SOS, concede el permiso de ubicación cuando la app lo pida y ten WhatsApp instalado.

## Tecnologías

- Java (Android nativo)
- Room (base de datos local, autenticación)
- SharedPreferences en formato JSON (citas, historial y contactos SOS)
- Material Components

## Pruebas

- Se ejecutó una matriz de **10 casos manuales** (4 de navegación, 3 de validación y 3 funcionales) en dos iteraciones, sobre un dispositivo vivo V2206 con Android 14. Los 10 casos quedaron aprobados.
- Las pruebas unitarias se ejecutan con:

```
./gradlew testDebugUnitTest
```

## Limitaciones conocidas

- El pago con tarjeta es simulado: no procesa transacciones reales.
- Los códigos de empresa se validan dentro de la app, sin un servidor.
- Los datos viven solo en el teléfono: no hay respaldo en la nube ni cifrado del almacenamiento local.
- El SOS necesita WhatsApp, permiso de ubicación y señal GPS o de red.
