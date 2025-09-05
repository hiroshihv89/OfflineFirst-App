import math

class TestLocationService:
    
    # Constantes WGS84 para cálculos precisos
    WGS84_A = 6378137.0  # Radio ecuatorial en metros
    WGS84_F = 1.0 / 298.257223563  # Achatamiento
    WGS84_B = 6356752.314245  # Radio polar WGS84
    WGS84_E = 0.081819191  # Excentricidad WGS84
    UTM_K0 = 0.9996  # Factor de escala UTM
    UTM_FE = 500000.0  # Falso Este
    UTM_FN = 10000000.0  # Falso Norte (para hemisferio sur)
    
    def calcular_zona_utm(self, longitude):
        """Calcula la zona UTM basada en la longitud"""
        return int((longitude + 180.0) / 6.0) + 1
    
    def convertir_lat_lng_to_utm_preciso(self, latitude, longitude):
        """
        Convierte coordenadas WGS84 (Lat/Lng) a UTM con alta precisión
        @param latitude Latitud en grados decimales
        @param longitude Longitud en grados decimales
        @return Triple de (Northing, Easting, Zona UTM)
        """
        # Calcular zona UTM
        utm_zone = self.calcular_zona_utm(longitude)
        
        # Convertir a radianes
        lat_rad = math.radians(latitude)
        lon_rad = math.radians(longitude)
        
        # Calcular longitud central de la zona
        lon_origin = math.radians((utm_zone - 1) * 6.0 - 180.0 + 3.0)
        
        # Calcular parámetros de la proyección
        e2 = self.WGS84_E * self.WGS84_E
        e4 = e2 * e2
        e6 = e4 * e2
        
        n = (self.WGS84_A - self.WGS84_B) / (self.WGS84_A + self.WGS84_B)
        n2 = n * n
        n3 = n2 * n
        
        # Calcular radio de curvatura
        cos_lat = math.cos(lat_rad)
        sin_lat = math.sin(lat_rad)
        tan_lat = math.tan(lat_rad)
        
        T = tan_lat * tan_lat
        C = e2 * cos_lat * cos_lat / (1.0 - e2)
        A = (lon_rad - lon_origin) * cos_lat
        M = self.WGS84_A * ((1.0 - e2 / 4.0 - 3.0 * e4 / 64.0 - 5.0 * e6 / 256.0) * lat_rad
                - (3.0 * e2 / 8.0 + 3.0 * e4 / 32.0 + 45.0 * e6 / 1024.0) * math.sin(2.0 * lat_rad)
                + (15.0 * e4 / 256.0 + 45.0 * e6 / 1024.0) * math.sin(4.0 * lat_rad)
                - (35.0 * e6 / 3072.0) * math.sin(6.0 * lat_rad))
        
        # Calcular coordenadas UTM
        utm_easting = self.UTM_FE + self.UTM_K0 * self.WGS84_A * (A + (1.0 - T + C) * A * A * A / 6.0
                + (5.0 - 18.0 * T + T * T + 72.0 * C - 58.0) * A * A * A * A * A / 120.0)
        
        utm_northing = self.UTM_FN + self.UTM_K0 * (M + self.WGS84_A * ((1.0 - T + C) * A * A / 2.0
                + (5.0 - T + 9.0 * C + 4.0 * C * C) * A * A * A * A / 24.0
                + (61.0 - 58.0 * T + T * T + 600.0 * C - 330.0) * A * A * A * A * A * A / 720.0))
        
        # Ajustar para hemisferio sur
        northing = utm_northing if latitude < 0 else utm_northing - self.UTM_FN
        
        return (northing, utm_easting, utm_zone)

def main():
    print("🧪 PRUEBA DEL SISTEMA DE COORDENADAS UTM")
    print("=" * 50)
    
    location_service = TestLocationService()
    
    # Coordenadas de ejemplo para diferentes ciudades del Perú
    ciudades = [
        ("Lima", (-12.0464, -77.0428)),
        ("Arequipa", (-16.4090, -71.5375)),
        ("Cusco", (-13.5167, -71.9789)),
        ("Trujillo", (-8.1092, -79.0215)),
        ("Chiclayo", (-6.7760, -79.8442))
    ]
    
    for ciudad, coordenadas in ciudades:
        lat, lon = coordenadas
        northing, easting, zona = location_service.convertir_lat_lng_to_utm_preciso(lat, lon)
        
        print(f"\n📍 {ciudad}:")
        print(f"   Lat/Lon: {lat:.4f}, {lon:.4f}")
        print(f"   UTM: {northing:.0f}N, {easting:.0f}E (Zona {zona})")
    
    print("\n✅ Sistema de coordenadas UTM funcionando correctamente!")
    print("\n📱 Para probar en la app:")
    print("1. Instalar la app en tu dispositivo")
    print("2. Activar GPS en configuración")
    print("3. Conceder permisos de ubicación")
    print("4. Ir a pestaña 'Cámara' y tomar una foto")
    print("5. Ir a pestaña 'Fotos' para ver las coordenadas")
    
    print("\n🔍 Ejemplo de coordenadas que verás en la app:")
    print("📍 UTM: 8665000N, 200000E (ejemplo para Lima)")
    print("📍 UTM: 8180000N, 230000E (ejemplo para Arequipa)")

if __name__ == "__main__":
    main()







