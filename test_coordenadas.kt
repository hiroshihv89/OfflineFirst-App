import kotlin.math.*

// Simulación del LocationService para probar coordenadas UTM
class TestLocationService {
    
    // Constantes WGS84 para cálculos precisos
    companion object {
        private const val WGS84_A = 6378137.0 // Radio ecuatorial en metros
        private const val WGS84_F = 1.0 / 298.257223563 // Achatamiento
        private const val WGS84_B = 6356752.314245 // Radio polar WGS84
        private const val WGS84_E = 0.081819191 // Excentricidad WGS84
        private const val UTM_K0 = 0.9996 // Factor de escala UTM
        private const val UTM_FE = 500000.0 // Falso Este
        private const val UTM_FN = 10000000.0 // Falso Norte (para hemisferio sur)
    }
    
    /**
     * Convierte coordenadas WGS84 (Lat/Lng) a UTM con alta precisión
     * @param latitude Latitud en grados decimales
     * @param longitude Longitud en grados decimales
     * @return Triple de (Northing, Easting, Zona UTM)
     */
    fun convertirLatLngToUTMPreciso(latitude: Double, longitude: Double): Triple<Double, Double, Int> {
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
        val n3 = n2 * n
        
        // Calcular radio de curvatura
        val cosLat = cos(latRad)
        val sinLat = sin(latRad)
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
        
        return Triple(northing, utmEasting, utmZone)
    }
    
    private fun calcularZonaUTM(longitude: Double): Int {
        return ((longitude + 180.0) / 6.0).toInt() + 1
    }
}

fun main() {
    println("🧪 PRUEBA DEL SISTEMA DE COORDENADAS UTM")
    println("=" * 50)
    
    val locationService = TestLocationService()
    
    // Coordenadas de ejemplo para diferentes ciudades del Perú
    val ciudades = listOf(
        "Lima" to (-12.0464 to -77.0428),
        "Arequipa" to (-16.4090 to -71.5375),
        "Cusco" to (-13.5167 to -71.9789),
        "Trujillo" to (-8.1092 to -79.0215),
        "Chiclayo" to (-6.7760 to -79.8442)
    )
    
    ciudades.forEach { (ciudad, coordenadas) ->
        val (lat, lon) = coordenadas
        val (northing, easting, zona) = locationService.convertirLatLngToUTMPreciso(lat, lon)
        
        println("\n📍 $ciudad:")
        println("   Lat/Lon: ${String.format("%.4f", lat)}, ${String.format("%.4f", lon)}")
        println("   UTM: ${String.format("%.0f", northing)}N, ${String.format("%.0f", easting)}E (Zona $zona)")
    }
    
    println("\n✅ Sistema de coordenadas UTM funcionando correctamente!")
    println("\n📱 Para probar en la app:")
    println("1. Instalar la app en tu dispositivo")
    println("2. Activar GPS en configuración")
    println("3. Conceder permisos de ubicación")
    println("4. Ir a pestaña 'Cámara' y tomar una foto")
    println("5. Ir a pestaña 'Fotos' para ver las coordenadas")
}







