# 📱 OfflineFirst - Documentación de Desarrollo

## 🎯 **Descripción del Proyecto**

**OfflineFirst** es una aplicación Android desarrollada para SENATI - Ciclo 5 - Desarrollo de Apps Móviles. La aplicación permite la captura rápida de fotos de lotes con códigos automáticos y gestión de localidades, implementando un enfoque **offline-first** con sincronización automática.

---

## 🏗️ **Arquitectura del Sistema**

### **Patrón MVVM (Model-View-ViewModel)**
La aplicación sigue el patrón de arquitectura MVVM de Android:

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│       UI        │    │   ViewModel     │    │   Repository    │
│   (Compose)     │◄──►│   (Business     │◄──►│   (Data Access) │
│                 │    │    Logic)       │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                                       │
                                                       ▼
                                              ┌─────────────────┐
                                              │   Room DB       │
                                              │   Supabase      │
                                              └─────────────────┘
```

### **Componentes Principales:**

1. **UI Layer (Jetpack Compose)**
   - Pantallas principales
   - Componentes reutilizables
   - Gestión de estado de UI

2. **ViewModel Layer**
   - Lógica de negocio
   - Gestión de estado
   - Comunicación con Repository

3. **Repository Layer**
   - Acceso unificado a datos
   - Sincronización local/remota
   - Generación de códigos

4. **Data Layer**
   - Room Database (local)
   - Supabase (remoto)

---

## 🗄️ **Base de Datos**

### **Estructura Local (Room Database)**

#### **Tabla: localidades**
```sql
- codigo (String, Primary Key)
- nombre (String)
- siglas (String)
- fecha_creacion (Long)
- sincronizado (Boolean)
```

#### **Tabla: lotes**
```sql
- codigo (String, Primary Key)
- codigo_localidad (String, Foreign Key)
- nombre (String)
- numero_consecutivo (Int)
- tipo_foto (Int)
- coordenada_utm_norte (Double)
- coordenada_utm_este (Double)
- fecha_creacion (Long)
- sincronizado (Boolean)
```

#### **Tabla: fotos**
```sql
- codigo (String, Primary Key)
- codigo_lote (String, Foreign Key)
- tipo (TipoFoto Enum)
- ruta_archivo (String)
- coordenada_utm_norte (Double)
- coordenada_utm_este (Double)
- fecha_captura (Long)
- hora_captura (String)
- sincronizado (Boolean)
```

### **Base de Datos Remota (Supabase)**
- **PostgreSQL** para metadatos
- **Storage** para archivos de fotos
- **Sincronización automática** cuando hay conexión

---

## 🔧 **Tecnologías Utilizadas**

### **Frontend**
- **Jetpack Compose** - UI moderna y declarativa
- **Material Design 3** - Diseño consistente
- **CameraX** - Captura de fotos
- **Coil** - Carga de imágenes

### **Backend Local**
- **Room Database** - Base de datos local
- **Kotlin Coroutines** - Programación asíncrona
- **Flow** - Streams reactivos

### **Backend Remoto**
- **Supabase** - Backend-as-a-Service
- **PostgreSQL** - Base de datos relacional
- **Storage** - Almacenamiento de archivos

### **Servicios**
- **Location Services** - GPS y coordenadas UTM
- **File Provider** - Gestión de archivos

---

## 📱 **Funcionalidades Principales**

### **1. Gestión de Localidades**
- Agregar localidades con departamento, provincia y distrito
- Generación automática de siglas
- Validación de códigos únicos

### **2. Gestión de Lotes**
- Creación automática de lotes
- Asociación con localidades
- Numeración consecutiva automática

### **3. Captura de Fotos**
- **CameraX** para captura de alta calidad
- **Códigos automáticos** basados en lote y tipo
- **Coordenadas GPS** convertidas a UTM
- **Metadatos completos** (fecha, hora, ubicación)

### **4. Sincronización Offline-First**
- **Almacenamiento local** inmediato
- **Sincronización automática** cuando hay conexión
- **Cola de sincronización** para fotos pendientes
- **Botón manual** de sincronización

### **5. Organización de Archivos**
```
Storage Supabase:
└── localidades/
    └── {siglas_localidad}/
        ├── fachada/
        ├── panoramica/
        └── panoramica_localidad/
```

---

## 🔄 **Flujo de Datos**

### **Captura de Foto:**
```
1. Usuario toma foto → CameraX
2. Se genera código automático → Repository
3. Se obtienen coordenadas GPS → LocationService
4. Se convierte a UTM → LocationService
5. Se guarda localmente → Room Database
6. Se intenta sincronizar → Supabase
7. Se marca como sincronizada → Room Database
```

### **Sincronización:**
```
1. Se detectan fotos pendientes → Repository
2. Se verifica conexión → SupabaseService
3. Se sube archivo → Supabase Storage
4. Se insertan metadatos → Supabase PostgreSQL
5. Se actualiza estado local → Room Database
```

---

## 📊 **Generación de Códigos**

### **Códigos de Lotes:**
```
Formato: {siglas_localidad} L{numero_consecutivo}
Ejemplo: PUC L1, PUC L2, PUC L3
```

### **Códigos de Fotos:**
```
Formato: {siglas_localidad} L{numero_lote}-{tipo}
Tipos:
- 1 = Fachada
- 2 = Panorámica
- 3 = Panorámica de Localidad

Ejemplos:
- PUC L1-1 = Lote 1, Foto Fachada
- PUC L1-2 = Lote 1, Foto Panorámica
- PUC L2-1 = Lote 2, Foto Fachada
```

---

## 🛠️ **Implementación Técnica**

### **ViewModel (MainViewModel)**
```kotlin
class MainViewModel(
    private val repository: PriconsaRepository,
    private val locationService: LocationService,
    private val cameraService: CameraService
) : ViewModel()
```

**Responsabilidades:**
- Gestión del estado de UI
- Lógica de negocio
- Comunicación con servicios
- Manejo de errores

### **Repository (PriconsaRepository)**
```kotlin
class PriconsaRepository(
    private val localidadDao: LocalidadDao,
    private val loteDao: LoteDao,
    private val fotoDao: FotoDao,
    private val supabaseService: SupabaseService
)
```

**Responsabilidades:**
- Acceso unificado a datos
- Sincronización local/remota
- Generación de códigos
- Validaciones

### **SupabaseService**
```kotlin
class SupabaseService(private val context: Context)
```

**Responsabilidades:**
- Subida de archivos a Storage
- Inserción de metadatos en PostgreSQL
- Verificación de conexión
- Manejo de errores de red

---

## 📁 **Estructura de Archivos**

```
app/src/main/java/pe/senati/offlinefirstapp2/
├── data/
│   ├── entity/          # Entidades Room
│   ├── dao/             # Data Access Objects
│   ├── repository/      # Repositorio principal
│   └── AppDatabase.kt   # Configuración Room
├── service/
│   ├── SupabaseService.kt    # Sincronización remota
│   ├── LocationService.kt    # GPS y UTM
│   └── CameraService.kt      # Captura de fotos
├── ui/
│   ├── screen/          # Pantallas Compose
│   ├── viewmodel/       # ViewModels
│   └── theme/           # Temas y estilos
└── MainActivity.kt      # Actividad principal
```

---

## 🔐 **Permisos Requeridos**

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

---

## 🎯 **Características Destacadas**

### **1. Offline-First**
- Funciona completamente sin conexión
- Sincronización automática cuando hay internet
- No se pierden datos por problemas de red

### **2. Códigos Automáticos**
- Generación inteligente de códigos únicos
- Evita duplicados automáticamente
- Formato consistente y legible

### **3. Coordenadas UTM**
- Conversión automática GPS → UTM
- Precisión para levantamientos topográficos
- Compatible con sistemas CAD

### **4. Organización Inteligente**
- Estructura de carpetas por localidad
- Separación por tipo de foto
- Fácil navegación y búsqueda

### **5. UI Intuitiva**
- Diseño Material Design 3
- Navegación simple y rápida
- Feedback visual inmediato

---

## 🚀 **Proceso de Desarrollo**

### **Fase 1: Configuración Inicial**
- Configuración del proyecto Android
- Implementación de Room Database
- Creación de entidades y DAOs

### **Fase 2: Funcionalidad Local**
- Implementación de CameraX
- Gestión de archivos locales
- Generación de códigos automáticos

### **Fase 3: Integración Remota**
- Configuración de Supabase
- Implementación de sincronización
- Manejo de errores de red

### **Fase 4: Optimización**
- Limpieza de código
- Documentación
- Testing y depuración

---

## 📈 **Ventajas del Enfoque Offline-First**

1. **Confiabilidad**: Funciona en cualquier condición de red
2. **Velocidad**: Respuesta inmediata sin esperar servidor
3. **Eficiencia**: Sincronización solo cuando es necesario
4. **Experiencia de Usuario**: Sin interrupciones por problemas de red
5. **Escalabilidad**: Fácil agregar más funcionalidades

---

## 🔮 **Posibles Mejoras Futuras**

1. **Autenticación de usuarios**
2. **Sincronización en tiempo real**
3. **Compresión de imágenes**
4. **Backup automático**
5. **Analytics y reportes**
6. **Modo oscuro**
7. **Soporte para múltiples idiomas**

---

## 📝 **Conclusión**

**OfflineFirst** demuestra una implementación robusta de arquitectura MVVM con enfoque offline-first, utilizando tecnologías modernas de Android como Jetpack Compose, Room Database y Supabase. La aplicación es escalable, mantenible y proporciona una excelente experiencia de usuario tanto online como offline.

**Tecnologías Clave:**
- **Frontend**: Jetpack Compose, Material Design 3
- **Backend Local**: Room Database, Kotlin Coroutines
- **Backend Remoto**: Supabase (PostgreSQL + Storage)
- **Arquitectura**: MVVM con Repository Pattern
- **Enfoque**: Offline-First con sincronización automática

---

*Desarrollado para SENATI - Ciclo 5 - Desarrollo de Apps Móviles*
*Estudiante: Hiroshihv89*
*Fecha: 2025*

