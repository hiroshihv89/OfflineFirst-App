package pe.senati.offlinefirstapp2.service

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import kotlin.math.*
import android.util.Log

class LocationService(private val context: Context) {
    
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    
    // Constantes WGS84 para cálculos precisos
    companion object {
        private const val WGS84_A = 6378137.0 // Radio ecuatorial en metros
        private const val WGS84_F = 1.0 / 298.257223563 // Achatamiento
        private const val WGS84_B = 6356752.314245 // Radio polar WGS84 (calculado)
        private const val WGS84_E = 0.081819191 // Excentricidad WGS84 (calculada)
        private const val UTM_K0 = 0.9996 // Factor de escala UTM
        private const val UTM_FE = 500000.0 // Falso Este
        private const val UTM_FN = 10000000.0 // Falso Norte (para hemisferio sur)
    }
    
    @SuppressLint("MissingPermission")
    suspend fun obtenerUbicacionActual(): Location? {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == 
            PackageManager.PERMISSION_GRANTED) {
            
            try {
                // Intentar obtener ubicación GPS más reciente
                var location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                
                if (location != null) {
                    return location
                }
                
                // Si no hay GPS, intentar red
                location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                
                if (location != null) {
                    return location
                }
                
                return null
                
            } catch (e: Exception) {
                return null
            }
        } else {
            return null
        }
    }
    
    /**
     * Convierte coordenadas WGS84 (Lat/Lng) a UTM
     * @param latitude Latitud en grados decimales
     * @param longitude Longitud en grados decimales
     * @return Pair de (Northing, Easting)
     */
    fun convertirLatLngToUTM(latitude: Double, longitude: Double): Pair<Double, Double> {
        return try {
            // Calcular zona UTM
            val utmZone = calcularZonaUTM(longitude)
            
            // Convertir a radianes
            val latRad = Math.toRadians(latitude)
            val lonRad = Math.toRadians(longitude)
            
            // Calcular longitud central de la zona
            val lonOrigin = Math.toRadians((utmZone - 1) * 6.0 - 180.0 + 3.0)
            
            // Calcular parámetros de la proyección
            val e2 = WGS84_E * WGS84_E
            val e4 = e2 * e2
            val e6 = e4 * e2
            
            val n = (WGS84_A - WGS84_B) / (WGS84_A + WGS84_B)
            val n2 = n * n
            
            // Calcular radio de curvatura
            val cosLat = cos(latRad)
            val tanLat = tan(latRad)
            
            val T = tanLat * tanLat
            val C = e2 * cosLat * cosLat / (1.0 - e2)
            val A = (lonRad - lonOrigin) * cosLat
            val M = WGS84_A * ((1.0 - e2 / 4.0 - 3.0 * e4 / 64.0 - 5.0 * e6 / 256.0) * latRad
                    - (3.0 * e2 / 8.0 + 3.0 * e4 / 32.0 + 45.0 * e6 / 1024.0) * sin(2.0 * latRad)
                    + (15.0 * e4 / 256.0 + 45.0 * e6 / 1024.0) * sin(4.0 * latRad)
                    - (35.0 * e6 / 3072.0) * sin(6.0 * latRad))
            
            // Calcular coordenadas UTM
            val utmEasting = UTM_FE + UTM_K0 * WGS84_A * (A + (1.0 - T + C) * A * A * A / 6.0
                    + (5.0 - 18.0 * T + T * T + 72.0 * C - 58.0) * A * A * A * A * A / 120.0)
            
            val utmNorthing = UTM_FN + UTM_K0 * (M + WGS84_A * ((1.0 - T + C) * A * A / 2.0
                    + (5.0 - T + 9.0 * C + 4.0 * C * C) * A * A * A * A / 24.0
                    + (61.0 - 58.0 * T + T * T + 600.0 * C - 330.0) * A * A * A * A * A * A / 720.0))
            
            // Ajustar para hemisferio sur
            val northing = if (latitude < 0) utmNorthing else utmNorthing - UTM_FN
            
            Log.d("LocationService", "UTM calculado: Northing=$northing, Easting=$utmEasting")
            Pair(northing, utmEasting)
        } catch (e: Exception) {
            Log.e("LocationService", "Error en conversión UTM: ${e.message}")
            // Devolver coordenadas por defecto en lugar de null
            Pair(0.0, 0.0)
        }
    }
    
    /**
     * Convierte coordenadas UTM a WGS84 (Lat/Lng) con alta precisión
     * @param northing Coordenada UTM Norte
     * @param easting Coordenada UTM Este
     * @param zone Zona UTM
     * @return Pair de (Latitud, Longitud) en grados decimales
     */
    fun convertirUTMToLatLngPreciso(northing: Double, easting: Double, zone: Int): Pair<Double, Double> {
        // Ajustar para hemisferio sur
        val utmNorthing = if (northing < 0) northing + UTM_FN else northing
        
        // Calcular longitud central de la zona
        val lonOrigin = (zone - 1) * 6.0 - 180.0 + 3.0
        
        // Calcular parámetros
        val e2 = WGS84_E * WGS84_E
        val e4 = e2 * e2
        val e6 = e4 * e2
        
        val n = (WGS84_A - WGS84_B) / (WGS84_A + WGS84_B)
        val n2 = n * n
        val n3 = n2 * n
        
        // Calcular latitud
        val mu = utmNorthing / (WGS84_A * UTM_K0)
        val e1 = (1.0 - sqrt(1.0 - e2)) / (1.0 + sqrt(1.0 - e2))
        
        val lat1 = mu + (3.0 * e1 / 2.0 - 27.0 * e1 * e1 * e1 / 32.0) * sin(2.0 * mu) +
                (21.0 * e1 * e1 / 16.0 - 55.0 * e1 * e1 * e1 * e1 / 32.0) * sin(4.0 * mu) +
                (151.0 * e1 * e1 * e1 / 96.0) * sin(6.0 * mu)
        
        val e1sq = e1 * e1
        val cosLat1 = cos(lat1)
        val sinLat1 = sin(lat1)
        val tanLat1 = tan(lat1)
        
        val T1 = tanLat1 * tanLat1
        val C1 = e2 * cosLat1 * cosLat1 / (1.0 - e2)
        val R1 = WGS84_A * (1.0 - e2) / (1.0 - e2 * sinLat1 * sinLat1).pow(1.5)
        val N1 = WGS84_A / sqrt(1.0 - e2 * sinLat1 * sinLat1)
        
        val D = (easting - UTM_FE) / (N1 * UTM_K0)
        
        val lat = lat1 - (N1 * tanLat1 / R1) * (D * D / 2.0 - (5.0 + 3.0 * T1 + 10.0 * C1 - 4.0 * C1 * C1 - 9.0) * D * D * D * D / 24.0
                + (61.0 + 90.0 * T1 + 298.0 * C1 + 45.0 * T1 * T1 - 252.0 - 3.0 * C1 * C1) * D * D * D * D * D * D / 720.0)
        
        val lon = lonOrigin + (D - (1.0 + 2.0 * T1 + C1) * D * D * D / 6.0
                + (5.0 - 2.0 * C1 + 28.0 * T1 - 3.0 * C1 * C1 + 8.0 + 24.0 * T1 * T1) * D * D * D * D * D / 120.0) / cosLat1
        
        return Pair(Math.toDegrees(lat), Math.toDegrees(lon))
    }
    
    /**
     * Calcula la zona UTM basada en la longitud
     */
    private fun calcularZonaUTM(longitude: Double): Int {
        return ((longitude + 180.0) / 6.0).toInt() + 1
    }
    
    /**
     * Valida la precisión de las coordenadas GPS
     * @param location Ubicación GPS
     * @return true si las coordenadas son precisas
     */
    fun validarPrecisionGPS(location: Location?): Boolean {
        if (location == null) return false
        
        // Verificar que la precisión sea menor a 10 metros
        if (location.hasAccuracy() && location.accuracy > 10.0) {
            return false
        }
        
        // Verificar que la ubicación no sea muy antigua (menos de 5 minutos)
        val maxAge = 5 * 60 * 1000L // 5 minutos en milisegundos
        if (System.currentTimeMillis() - location.time > maxAge) {
            return false
        }
        
        return true
    }
    
    /**
     * Obtiene información detallada de la ubicación
     */
    fun obtenerInfoUbicacion(location: Location?): String {
        if (location == null) return "Ubicación no disponible"
        
        val precision = if (location.hasAccuracy()) "${location.accuracy.toInt()}m" else "Desconocida"
        val edad = (System.currentTimeMillis() - location.time) / 1000 // segundos
        
        return "Lat: ${String.format("%.6f", location.latitude)}\n" +
               "Lng: ${String.format("%.6f", location.longitude)}\n" +
               "Precisión: $precision\n" +
               "Edad: ${edad}s"
    }
    
    // Métodos legacy para compatibilidad
    fun convertirUTMToLatLng(northing: Double, easting: Double, zone: Int): Pair<Double, Double> {
        return convertirUTMToLatLngPreciso(northing, easting, zone)
    }
}
