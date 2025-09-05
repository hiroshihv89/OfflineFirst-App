# 🔍 Cómo Ver los Datos de tu Aplicación OfflineFirst

## 📱 **Opción 1: Desde la Aplicación (Más Fácil)**

1. **Abre tu aplicación OfflineFirst**
2. **Ve a la pestaña "FOTOS"**
3. **Ahí verás todas las fotos que has tomado con:**
   - Código de la foto (ej: PUC L1-1)
   - Lote asociado
   - Tipo de foto (Fachada, Panorámica, etc.)
   - Fecha y hora de captura
   - Estado de sincronización

## 🖥️ **Opción 2: Android Studio Database Inspector**

### **Pasos:**
1. **Abre Android Studio**
2. **Conecta tu dispositivo/emulador**
3. **Ve a View → Tool Windows → App Inspection**
4. **Selecciona tu aplicación OfflineFirst**
5. **Ve a la pestaña "Database Inspector"**
6. **Ahí verás las tablas:**
   - `localidades`
   - `lotes`
   - `fotos`

### **Para ver los datos:**
- Haz clic en la tabla `fotos`
- Verás todas las fotos con sus metadatos
- Puedes hacer consultas SQL directamente

## 📁 **Opción 3: Archivos de la Aplicación**

### **Ubicación de las fotos:**
```
/storage/emulated/0/Android/data/pe.senati.offlinefirstapp2/files/
```

### **Ubicación de la base de datos:**
```
/data/data/pe.senati.offlinefirstapp2/databases/
```

## 🔧 **Opción 4: ADB (Línea de Comandos)**

### **Si tienes la app instalada:**
```bash
# Ver archivos de la app
adb shell "run-as pe.senati.offlinefirstapp2 ls -la /data/data/pe.senati.offlinefirstapp2/"

# Copiar base de datos al PC
adb shell "run-as pe.senati.offlinefirstapp2 cp /data/data/pe.senati.offlinefirstapp2/databases/app_database /sdcard/"
adb pull /sdcard/app_database ./database_backup.db
```

## 🌐 **Opción 5: Supabase Dashboard**

### **Para ver datos sincronizados:**
1. **Ve a tu panel de Supabase**
2. **Selecciona tu proyecto**
3. **Ve a "Table Editor"**
4. **Selecciona la tabla `fotos`**
5. **Verás todas las fotos sincronizadas**

### **Para ver archivos en Storage:**
1. **Ve a "Storage"**
2. **Selecciona el bucket `fotos`**
3. **Navega por las carpetas organizadas por localidad**

## 📊 **Estructura de Datos Esperada**

### **Tabla: fotos**
```sql
- codigo: "PUC L1-1"
- codigo_lote: "PUC L1"
- tipo: "FACHADA"
- ruta_archivo: "/storage/emulated/0/Android/data/pe.senati.offlinefirstapp2/files/20250115-143022.jpg"
- coordenada_utm_norte: 8654321.123
- coordenada_utm_este: 500123.456
- fecha_captura: 1705323422000
- hora_captura: "15/01/2025 14:30:22"
- sincronizado: true/false
```

### **Tabla: lotes**
```sql
- codigo: "PUC L1"
- codigo_localidad: "PUC"
- nombre: "Lote 1"
- numero_consecutivo: 1
- tipo_foto: 1
```

### **Tabla: localidades**
```sql
- codigo: "PUC"
- nombre: "Pucallpa"
- siglas: "PUC"
```

## 🚨 **Solución de Problemas**

### **Si no ves datos:**
1. **Verifica que la app esté instalada**
2. **Asegúrate de haber tomado fotos**
3. **Revisa los logs de la aplicación**
4. **Verifica permisos de almacenamiento**

### **Si no se sincronizan:**
1. **Verifica conexión a internet**
2. **Revisa las políticas de Supabase**
3. **Usa el botón "Sincronizar" manualmente**

## 📝 **Comandos Útiles**

### **Ver logs de la aplicación:**
```bash
adb logcat | grep "OfflineFirst"
```

### **Instalar la app si no está:**
```bash
# Desde la carpeta del proyecto
./gradlew installDebug
```

### **Verificar permisos:**
```bash
adb shell dumpsys package pe.senati.offlinefirstapp2 | grep permission
```

---

*Instrucciones para verificar datos de OfflineFirst*
*Estudiante: Hiroshihv89*
*Fecha: 2025*

