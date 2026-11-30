# 🏠 HomeGuard – Smart Home Security System

**HomeGuard** es un sistema de seguridad doméstica inteligente que integra una aplicación móvil Android con un microcontrolador ESP32 y servicios Firebase, permitiendo supervisar el estado del sistema de alarma y gestionar sus funciones de manera remota.

El proyecto busca proporcionar una solución de monitoreo doméstico mediante comunicación en tiempo real, control remoto y notificaciones de alertas.

## 🎯 Objetivo del proyecto

Desarrollar un sistema de seguridad doméstica que permita monitorear eventos de detección, consultar el estado de la alarma y controlar remotamente sus funciones desde una aplicación Android.

## ✨ Funcionalidades

- **Autenticación:** inicio y cierre de sesión de usuarios mediante Firebase Authentication.
- **Panel de seguridad:** visualización del estado del sistema, distancia actual y rango de activación.
- **Control remoto:** habilitación y silenciamiento del buzzer.
- **Configuración:** modificación del rango de detección desde la aplicación.
- **Historial de alertas:** consulta de eventos registrados en Firebase Realtime Database.
- **Notificaciones push:** recepción de alertas mediante Firebase Cloud Messaging (FCM).
- **Comunicación IoT:** integración con ESP32 mediante Firebase Realtime Database.

## 🛠️ Tecnologías utilizadas

| Tecnología | Aplicación |
|---|---|
| Kotlin | Desarrollo Android |
| Android Studio | Entorno de desarrollo |
| XML | Diseño de interfaces |
| Firebase Authentication | Autenticación |
| Firebase Realtime Database | Comunicación y almacenamiento en tiempo real |
| Firebase Cloud Messaging | Notificaciones push |
| ESP32 | Controlador del sistema de seguridad |

## 🏗️ Arquitectura del sistema

El sistema utiliza Firebase como intermediario de comunicación entre la aplicación móvil y el microcontrolador ESP32.

```mermaid
flowchart TD
    A[Aplicación Android<br/>HomeGuard - Kotlin]
    B[Firebase Authentication]
    C[Firebase Realtime Database]
    D[Firebase Cloud Messaging]
    E[ESP32]
    F[Sensor de detección]
    G[Buzzer / Alarma]

    A <--> B
    A <--> C
    C <--> E
    D --> A
    E --> F
    E --> G
```

## 📱 Estructura del proyecto Android

```text
HomeGuard/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/cl/inacap/homeguard/
│           │   ├── MainActivity.kt
│           │   ├── PanelActivity.kt
│           │   ├── ConfiguracionActivity.kt
│           │   ├── HistorialActivity.kt
│           │   └── HomeGuardMessagingService.kt
│           │
│           ├── res/
│           │   ├── drawable/
│           │   ├── layout/
│           │   ├── mipmap/
│           │   ├── values/
│           │   └── xml/
│           │
│           └── AndroidManifest.xml
│
├── gradle/
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── gradlew
└── gradlew.bat
```

## ⚙️ Instalación y configuración

### Requisitos

- Android Studio.
- JDK compatible con la configuración Gradle del proyecto.
- Android SDK.
- Cuenta y proyecto configurado en Firebase.
- Microcontrolador ESP32 configurado para comunicarse con Firebase.

### Pasos de instalación

**1. Clonar el repositorio**

```bash
git clone https://github.com/DiegoMS979/HomeGuard.git
```

**2. Abrir el proyecto**

Abrir la carpeta `HomeGuard` desde Android Studio y esperar la sincronización de Gradle.

**3. Configurar Firebase**

- Registrar la aplicación Android en Firebase.
- Utilizar el identificador de paquete `cl.inacap.homeguard`.
- Descargar el archivo `google-services.json`.
- Colocar el archivo dentro de la carpeta `app/`.
- Configurar Authentication, Realtime Database y Cloud Messaging según los servicios utilizados por la aplicación.

**4. Ejecutar**

Conectar un dispositivo Android o iniciar un emulador y ejecutar el proyecto desde Android Studio.

## 🔐 Seguridad y configuración

Los archivos de configuración local y credenciales no se incluyen en el repositorio.

El archivo `google-services.json` está excluido mediante `.gitignore`.

Cada instalación debe incorporar su propia configuración Firebase y utilizar reglas de seguridad adecuadas para proteger los datos y las operaciones del sistema.

## 📌 Estado del proyecto

**Prototipo funcional desarrollado y probado en entorno Android.**

Se han implementado y probado las funcionalidades principales de la aplicación, incluyendo autenticación, monitoreo, control remoto, consulta de historial y recepción de notificaciones push.

El proyecto tiene fines académicos y demostrativos. No constituye un sistema de alarma certificado para instalaciones profesionales.

## 👨‍💻 Autor

**Diego M.**

Estudiante de Analista Programador – INACAP.

Desarrollo de aplicaciones móviles, integración de sistemas IoT y soluciones basadas en servicios cloud.

---

*Home
