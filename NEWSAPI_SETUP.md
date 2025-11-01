# Jetnews - Integración con NewsAPI

Este proyecto ahora incluye integración con **NewsAPI** para obtener noticias reales, usando **Room** para almacenamiento local y **WorkManager** con **CoroutineWorker** para sincronización en background.

## 🚀 Configuración

### 1. Obtener API Key de NewsAPI

1. Visita [NewsAPI.org](https://newsapi.org/)
2. Haz clic en "Get API Key" o "Register"
3. Completa el formulario de registro (es gratis)
4. Copia tu API key

### 2. Configurar la API Key en el Proyecto

Abre el archivo:
```
app/src/main/java/com/example/jetnews/data/network/NewsApiService.kt
```

En la línea **78**, reemplaza `"YOUR_API_KEY_HERE"` con tu API key real:

```kotlin
const val API_KEY = "TU_API_KEY_AQUI"
```

⚠️ **IMPORTANTE**: No hagas commit de tu API key en el repositorio. Para producción, usa:
- Variables de entorno
- BuildConfig
- Secrets Gradle Plugin

### 3. Ejecutar la Aplicación

1. **Sincroniza Gradle** en Android Studio
2. **Ejecuta la app** en un dispositivo o emulador
3. **Espera unos segundos** - El Worker sincronizará automáticamente

## 📱 Funcionalidades Implementadas

### ✅ **Room Database**
- Almacena artículos localmente en SQLite
- Entidad `ArticleEntity` con todos los campos de NewsAPI
- DAO con queries reactivas usando `Flow`
- Soporte offline-first

**Archivos clave:**
- `app/src/main/java/com/example/jetnews/data/database/ArticleEntity.kt`
- `app/src/main/java/com/example/jetnews/data/database/ArticleDao.kt`
- `app/src/main/java/com/example/jetnews/data/database/JetnewsDatabase.kt`

### ✅ **Retrofit + Moshi**
- Consume NewsAPI REST API
- Parsing JSON automático con Moshi
- Interceptor para logging de requests
- Manejo de errores HTTP

**Archivos clave:**
- `app/src/main/java/com/example/jetnews/data/network/NewsApiService.kt`
- `app/src/main/java/com/example/jetnews/data/network/NewsApiModels.kt`

### ✅ **CoroutineWorker**
- Sincroniza artículos cada 3 horas
- Solo ejecuta con conexión de red
- Solo ejecuta cuando batería no está baja
- Maneja errores y retry logic
- Notifica cuando hay artículos nuevos
- Actualiza widget automáticamente

**Archivos clave:**
- `app/src/main/java/com/example/jetnews/workers/SyncNewsWorker.kt`
- `app/src/main/java/com/example/jetnews/workers/WorkerUtils.kt`

### ✅ **Repository Pattern**
- `RoomPostsRepository` implementa `PostsRepository`
- Expone Flow reactivos desde Room
- Maneja favoritos persistidos en la BD
- Transforma `ArticleEntity` → `Post` (modelo de dominio)

**Archivos clave:**
- `app/src/main/java/com/example/jetnews/data/posts/impl/RoomPostsRepository.kt`

## 🏗️ Arquitectura

```
┌──────────────┐
│  UI (Compose)│
└──────┬───────┘
       │
┌──────▼──────────┐         ┌─────────────┐
│  ViewModel      │◄────────┤ PostsRepo   │
└─────────────────┘         └──────┬──────┘
                                   │
                    ┌──────────────┼──────────────┐
                    │              │              │
              ┌─────▼─────┐  ┌────▼────┐  ┌──────▼──────┐
              │ Room DAO  │  │ Retrofit│  │ WorkManager │
              └─────┬─────┘  └────┬────┘  └──────┬──────┘
                    │             │              │
              ┌─────▼──────┐ ┌───▼──────┐  ┌────▼────────┐
              │  SQLite DB │ │ NewsAPI  │  │ Background  │
              └────────────┘ └──────────┘  │   Sync      │
                                           └─────────────┘
```

## 🧪 Conceptos Practicados

### **Coroutines**
- `suspend fun` para operaciones asíncronas
- `withContext(Dispatchers.IO)` para cambio de contexto
- `Flow` para streams reactivos
- `.map()`, `.collectAsState()` para transformaciones

### **Room**
- `@Entity`, `@Dao`, `@Database` annotations
- `Flow<List<T>>` para queries reactivas
- `OnConflictStrategy.REPLACE` para upserts
- Relaciones y queries personalizadas

### **Retrofit**
- `@GET`, `@Query` annotations
- `suspend fun` para llamadas asíncronas
- `MoshiConverterFactory` para JSON parsing
- `HttpLoggingInterceptor` para debugging

### **WorkManager**
- `CoroutineWorker` para trabajo con coroutines
- `PeriodicWorkRequest` para tareas repetitivas
- `Constraints` para condiciones de ejecución
- `Result.success()`, `Result.retry()`, `Result.failure()`

## 📊 Flujo de Datos

### **Primera Carga (Sin Datos Locales)**
1. App se inicia
2. UI muestra pantalla vacía
3. Worker se ejecuta automáticamente
4. Fetches de NewsAPI
5. Guarda en Room
6. Room notifica cambio vía Flow
7. UI se actualiza automáticamente

### **Cargas Posteriores (Con Datos Locales)**
1. App se inicia
2. Room devuelve datos cached inmediatamente
3. UI muestra artículos al instante (offline-first)
4. Worker sincroniza en background cada 3 horas
5. Si hay nuevos artículos, muestra notificación
6. UI se actualiza reactivamente cuando cambia la BD

## 🔧 Personalización

### Cambiar Intervalo de Sincronización
En `WorkerUtils.kt:29`:
```kotlin
private const val SYNC_INTERVAL_HOURS = 3L  // Cambia a tu preferencia
```

### Cambiar Categoría de Noticias
En `SyncNewsWorker.kt:84`:
```kotlin
val response = newsApiService.getTopHeadlines(
    category = "technology",  // Opciones: business, sports, health, etc.
    country = "us",           // Código ISO del país
    pageSize = 20,
    apiKey = NewsApiService.API_KEY
)
```

### Categorías Disponibles
- `technology` - Tecnología
- `business` - Negocios
- `sports` - Deportes
- `health` - Salud
- `science` - Ciencia
- `entertainment` - Entretenimiento

## 🎯 Testing Manual

### 1. **Trigger Manual Sync**
- Abre la app
- Ve a **Settings** (en el drawer)
- Presiona el botón **"Sync Now"**
- Observa los logs en Logcat con el tag `SyncNewsWorker`

### 2. **Ver Notificaciones**
- Ejecuta una sincronización manual
- Observa la notificación cuando haya nuevos artículos
- Toca la notificación para abrir la app

### 3. **Offline Mode**
- Activa modo avión
- Abre la app
- Deberías ver los artículos guardados localmente
- La sincronización fallará (esperado)

### 4. **Database Inspector** (Android Studio)
- View > Tool Windows > App Inspection
- Selecciona la pestaña "Database Inspector"
- Explora la tabla `articles`
- Ejecuta queries SQL personalizadas

## 📝 Logs Importantes

Para ver los logs del Worker:
```
adb logcat -s SyncNewsWorker
```

Ejemplo de output exitoso:
```
D/SyncNewsWorker: Starting news sync work...
D/SyncNewsWorker: Fetching articles from NewsAPI...
D/SyncNewsWorker: API responded with 20 articles
D/SyncNewsWorker: Saving 20 articles to database...
D/SyncNewsWorker: Found 20 new articles
D/SyncNewsWorker: Updating widget...
D/SyncNewsWorker: Sync completed successfully
```

## ⚠️ Troubleshooting

### Error: "Invalid API key"
- Verifica que copiaste correctamente la API key
- Asegúrate de que está activa en NewsAPI.org
- Prueba la key en el [playground de NewsAPI](https://newsapi.org/docs/get-started)

### Error: "Rate limit exceeded"
- NewsAPI free tier: 100 requests/día
- Reduce la frecuencia de sincronización
- Espera 24 horas para reset

### No aparecen artículos
- Revisa Logcat para errores
- Verifica conexión a internet
- Usa Database Inspector para ver si se guardaron
- Ejecuta sincronización manual desde Settings

### Worker no se ejecuta
- Verifica que los constraints se cumplan (red + batería)
- Revisa Work Manager Inspector en Android Studio
- Ejecuta: `adb shell dumpsys jobscheduler | grep jetnews`

## 🎓 Próximos Pasos (Ejercicios)

1. **Añadir búsqueda de artículos** usando el endpoint `/everything`
2. **Implementar paginación** para cargar más artículos
3. **Añadir filtros por categoría** en la UI
4. **Cachear imágenes** usando Coil
5. **Añadir tests unitarios** para el Worker
6. **Implementar retry exponencial** para errores de red
7. **Añadir analytics** para trackear sincronizaciones

## 📚 Recursos

- [NewsAPI Docs](https://newsapi.org/docs)
- [Room Documentation](https://developer.android.com/training/data-storage/room)
- [Retrofit Documentation](https://square.github.io/retrofit/)
- [WorkManager Guide](https://developer.android.com/topic/libraries/architecture/workmanager)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

---

**¡Felicidades!** 🎉 Ahora tienes una app completa con:
- ✅ API REST real
- ✅ Base de datos local
- ✅ Sincronización en background
- ✅ Offline-first architecture
- ✅ Notificaciones
- ✅ Workers + Coroutines
