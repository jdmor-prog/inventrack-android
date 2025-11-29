# InvenTrack Android App

Aplicación móvil nativa de Android para el sistema de gestión de inventario InvenTrack, desarrollada en Kotlin con Jetpack Compose.

## 📱 Características

- ✅ Autenticación JWT
- ✅ Acceso anónimo para ver productos
- ✅ Gestión de productos (CRUD)
- ✅ Gestión de almacenes
- ✅ Registro de movimientos de stock (entradas/salidas)
- ✅ Indicadores visuales de stock bajo
- ✅ Interfaz moderna con Material Design 3

## 🛠️ Tecnologías

- **Lenguaje**: Kotlin
- **UI**: Jetpack Compose
- **Arquitectura**: MVVM
- **Networking**: Retrofit + OkHttp
- **Async**: Kotlin Coroutines + Flow
- **Navegación**: Navigation Compose
- **Mínimo SDK**: Android 7.0 (API 24)

## 📋 Requisitos Previos

1. **Android Studio** (última versión estable)
2. **JDK 11** o superior
3. **Backend InvenTrack** corriendo (FastAPI)

## 🚀 Configuración

### 1. Clonar el Proyecto

```bash
cd InvenTrackAndroid
```

### 2. Configurar URL del Backend

Edita `app/src/main/java/com/inventrack/utils/Constants.kt`:

```kotlin
const val BASE_URL = "http://10.0.2.2:8000/" // Para emulador
// const val BASE_URL = "http://192.168.1.100:8000/" // Para dispositivo físico
// const val BASE_URL = "https://tu-backend.onrender.com/" // Para producción
```

**Opciones de URL:**
- **Emulador Android**: `http://10.0.2.2:8000/` (apunta a localhost de tu PC)
- **Dispositivo físico**: `http://TU_IP_LOCAL:8000/` (encuentra tu IP con `ipconfig` o `ifconfig`)
- **Producción**: URL de tu backend desplegado en Render/Railway/etc.

### 3. Sincronizar Gradle

Abre el proyecto en Android Studio y espera a que Gradle sincronice las dependencias.

### 4. Ejecutar la App

1. Conecta un dispositivo físico o inicia un emulador
2. Haz clic en **Run** (▶️) en Android Studio
3. Selecciona tu dispositivo/emulador

## 🔐 Credenciales de Prueba

```
Email: admin@inventrack.com
Contraseña: 123456
```

O haz clic en **"Continuar como Invitado"** para acceso anónimo.

## 📂 Estructura del Proyecto

```
app/src/main/java/com/inventrack/
├── data/
│   ├── api/           # Retrofit API service
│   ├── models/        # Data classes
│   └── repository/    # Repository pattern
├── ui/
│   ├── login/         # Pantalla de login
│   ├── products/      # Pantalla de productos
│   ├── warehouses/    # Pantalla de almacenes (TODO)
│   ├── movements/     # Pantalla de movimientos (TODO)
│   ├── profile/       # Pantalla de perfil (TODO)
│   ├── theme/         # Tema Material 3
│   └── MainActivity.kt
└── utils/             # Utilidades (TokenManager, Constants, etc.)
```

## 🎨 Capturas de Pantalla

*(Agregar capturas cuando la app esté completa)*

## 🐛 Solución de Problemas

### Error: "Failed to connect to /10.0.2.2:8000"

**Causa**: El backend no está corriendo o la URL es incorrecta.

**Solución**:
1. Verifica que el backend esté corriendo: `uvicorn app.main:app --reload`
2. Si usas dispositivo físico, cambia la URL a tu IP local
3. Asegúrate de que el firewall permita conexiones al puerto 8000

### Error: "Cleartext HTTP traffic not permitted"

**Causa**: Android bloquea HTTP por defecto (solo permite HTTPS).

**Solución**: Ya está configurado en `AndroidManifest.xml`:
```xml
android:usesCleartextTraffic="true"
```

### Error de autenticación

**Causa**: Token JWT inválido o expirado.

**Solución**: Cierra sesión y vuelve a iniciar sesión.

## 📝 Próximas Funcionalidades

- [ ] Pantalla de Almacenes completa
- [ ] Pantalla de Movimientos completa
- [ ] Pantalla de Perfil completa
- [ ] Formularios para crear/editar productos
- [ ] Escaneo de códigos de barras
- [ ] Notificaciones push para stock bajo
- [ ] Modo offline con caché local
- [ ] Exportar inventario a CSV

## 🤝 Contribuir

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto es parte del sistema InvenTrack.

## 📧 Contacto

Para soporte o preguntas, contacta al equipo de desarrollo.
