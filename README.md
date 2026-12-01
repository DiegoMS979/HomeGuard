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

## Integración IoT con ESP32

HomeGuard es un sistema de seguridad doméstica que integra una aplicación Android desarrollada en Kotlin con un microcontrolador ESP32, un sensor ultrasónico HC-SR04 y Firebase Realtime Database.

El sistema permite detectar objetos dentro de un rango configurable, activar una alarma sonora y controlar su funcionamiento desde la aplicación móvil.

### Componentes utilizados

- ESP32 DOIT DevKit V1.
- Sensor ultrasónico HC-SR04.
- Buzzer.
- LED indicador.
- Protoboard y cables de conexión.
- Aplicación Android desarrollada con Kotlin.
- Firebase Authentication y Realtime Database.

### Funcionalidades implementadas

- Inicio de sesión mediante Firebase Authentication.
- Monitoreo de la distancia detectada por el sensor HC-SR04.
- Activación automática de la alarma al detectar proximidad.
- Activación y desactivación remota del sonido del buzzer.
- Configuración del rango de detección desde Android.
- Comunicación bidireccional entre ESP32 y Android mediante Firebase.
- Registro automático de detecciones con fecha, hora y distancia.
- Consulta del historial de alertas desde la aplicación.
- Reconexión automática del ESP32 después de una interrupción de Wi-Fi.
- Monitor serial para supervisar el funcionamiento del microcontrolador.

### Funcionamiento del sistema

1. El sensor HC-SR04 mide la distancia de los objetos cercanos.
2. El ESP32 compara la distancia obtenida con el rango configurado.
3. Si detecta un objeto dentro del rango, activa el LED y la alarma sonora, siempre que el buzzer no esté silenciado.
4. El ESP32 envía la información a Firebase Realtime Database.
5. HomeGuard muestra el estado actualizado del sistema.
6. Cada nueva activación genera un registro en el historial.
7. Desde Android se puede silenciar o habilitar el buzzer y modificar el rango de detección.

### Pruebas realizadas

El sistema fue probado utilizando un ESP32 físico conectado a un sensor HC-SR04, LED y buzzer.

Se verificó:

- Activación de la alarma con un objeto a 54 cm, utilizando un rango de 100 cm.
- Desactivación de la alarma al alejar el objeto.
- Silenciamiento y habilitación del buzzer desde Android.
- Registro de las activaciones en Firebase.
- Visualización del historial desde HomeGuard.
- Recuperación automática de la comunicación Wi-Fi sin necesidad de presionar RESET.

### Código del ESP32

El archivo `Home_Guard_IoT.zip` contiene el proyecto incorporado para la integración del microcontrolador.

### Tecnologías

**Android:** Kotlin y Android Studio.

**IoT:** ESP32, Arduino IDE y HC-SR04.

**Servicios en la nube:** Firebase Authentication, Firebase Realtime Database y Firebase Cloud Messaging.

### Estado del proyecto

Prototipo funcional validado con hardware físico. Se encuentran pendientes las mejoras de gestión de roles, permisos diferenciados y notificaciones automáticas ante nuevas detecciones.

## 👨‍💻 Autor

**Diego M.**

Estudiante de Analista Programador – INACAP.

Desarrollo de aplicaciones móviles, integración de sistemas IoT y soluciones basadas en servicios cloud.

---

*Home
