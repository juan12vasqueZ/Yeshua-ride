# Transportes Yeshua — Android, pasajero

Aplicación Android que carga el servicio HTTPS de pasajeros en un WebView con acceso de ubicación previa autorización del usuario. La aplicación de conductor permanece separada.

- Paquete de Google Play (applicationId): com.transportesyeshua.app
- Namespace del código Java: com.transportesyeshua.pasajero
- Target SDK 36, mínimo 26.
- Gradle 8.13 / JDK 17.
- Compilación: `gradle :app:lintRelease :app:assembleDebug :app:bundleRelease` desde android/.
- GitHub Actions genera un APK de prueba y un AAB de release **sin firma**. No subir el APK de depuración a Google Play.
- Para producción, firmar el AAB con una clave de carga bajo control del titular de Play Console. Nunca publicar claves, contraseñas ni almacenes de claves en este repositorio.
- Antes de publicar: probar en Android real, completar ficha, política de privacidad, declaraciones de datos y pruebas que exija Play Console. El servicio requiere conexión a internet.
