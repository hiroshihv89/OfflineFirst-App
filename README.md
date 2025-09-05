# 📱 OfflineFirst - App de Captura Rápida

## 🎯 **Descripción**
Aplicación Android para captura rápida de fotos de lotes con códigos automáticos y gestión de localidades.

## ✨ **Características Principales**

### 📋 **Pestaña DATOS**
- **Títulos clickeables** para ver listas separadas
- **Botones rápidos** para agregar localidades y lotes
- **Lista de Localidades** - Click para ver todas
- **Lista de Lotes** - Click para ver todos
- **Lista de Fotos** - Click para ver y abrir fotos
- **Navegación intuitiva** entre pantallas

### 📸 **Pestaña CÁMARA**
- **Captura rápida** con códigos automáticos
- **Selección de lote guardado** del dropdown
- **Selección de tipo de foto** (Fachada/Panorámica/Panorámica Localidad)
- **Código visible** en pantalla durante captura
- **Generación automática** de códigos
- **Progresión automática** al siguiente lote
- **Sin crashes** - Manejo robusto de errores

## 🚀 **Cómo Usar**

### 1. **Agregar Localidad**
1. Ve a pestaña "📋 DATOS"
2. Toca "➕ Localidad"
3. Selecciona **Departamento** → **Provincia** → **Distrito**
4. Las **siglas se generan automáticamente** (primeras 3 letras del distrito)
5. Toca "Agregar"

### 2. **Agregar Lote**
1. Ve a pestaña "📋 DATOS"
2. Toca "➕ Lote"
3. Selecciona la **localidad previamente guardada**
4. Toca "Agregar"
5. **Nota:** El tipo de foto se selecciona en la pestaña CÁMARA

### 3. **Ver Datos**
1. Ve a pestaña "📋 DATOS"
2. **Toca "🏘️ LOCALIDADES"** para ver lista de localidades
3. **Toca "📦 LOTES"** para ver lista de lotes
4. **Toca "📸 FOTOS"** para ver lista de fotos
5. **Toca cualquier foto** para abrirla en pantalla completa

### 4. **Tomar Fotos**
1. Ve a pestaña "📸 CÁMARA"
2. Selecciona **lote guardado** del dropdown
3. Selecciona **tipo de foto** (Fachada/Panorámica/Panorámica Localidad)
4. El **código se genera automáticamente**
5. Toca "📸 TOMAR FOTO"
6. Toma la foto
7. **Automáticamente avanza** al siguiente código
8. **Foto se guarda** automáticamente en la base de datos

## 📊 **Códigos Automáticos**

### **Formato de Códigos:**
- **Lotes:** `{siglas_localidad}-L{numero}-{tipo_foto}`
- **Fotos:** `{codigo_lote}-{timestamp}`

### **Tipos de Foto:**
- **1** = Fachada
- **2** = Panorámica
- **3** = Panorámica de Localidad

### **Ejemplos:**
- `PUC-L1-1` = Lote 1 de Pucallpa, Foto Fachada
- `PUC-L1-2` = Lote 1 de Pucallpa, Foto Panorámica
- `PUC-L2-1` = Lote 2 de Pucallpa, Foto Fachada

## 🔧 **Tecnologías**
- **Android Jetpack Compose**
- **Room Database**
- **CameraX**
- **Kotlin Coroutines**
- **MVVM Architecture**

## 📱 **Permisos Requeridos**
- **Cámara** - Para tomar fotos
- **Ubicación** - Para coordenadas GPS
- **Almacenamiento** - Para guardar fotos

## 🎯 **Objetivo**
Hacer la captura de fotos **lo más práctica posible** con:
- ✅ Mínimos clics
- ✅ Códigos automáticos
- ✅ Progresión automática
- ✅ Interfaz simple y rápida

##  **Integrantes**
GRUPO5 - Diseño y desarrollo de Apps Móviles

- JEAN CESAR ROBLES CASTRO
- EFRÉN HIROSHI HERNANDEZ VICENTE 
- JHORDAN MICHAEL CLEMENTE RAMOS
- DAVID ANTONIO ESPINOZA SAAVEDRA
- HULK KING LUPACA AGUILAR

##  **Instructor**
ALDO OMAR MORALES CARLOS


