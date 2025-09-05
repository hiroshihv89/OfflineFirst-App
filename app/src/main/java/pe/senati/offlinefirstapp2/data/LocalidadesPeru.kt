package pe.senati.offlinefirstapp2.data

// Estructura jerárquica de localidades de Perú
data class Distrito(
    val nombre: String,
    val siglas: String
)

data class Provincia(
    val nombre: String,
    val distritos: List<Distrito>
)

data class Departamento(
    val nombre: String,
    val provincias: List<Provincia>
)

val LocalidadesPeru = listOf(
    Departamento("AMAZONAS", listOf(
        Provincia("Chachapoyas", listOf(
            Distrito("Chachapoyas", "CHAC")
        )),
        Provincia("Bagua", listOf(
            Distrito("Bagua", "BAGU")
        )),
        Provincia("Bongará", listOf(
            Distrito("Bongará", "BONG")
        )),
        Provincia("Condorcanqui", listOf(
            Distrito("Condorcanqui", "COND")
        )),
        Provincia("Luya", listOf(
            Distrito("Luya", "LUYA")
        )),
        Provincia("Rodríguez de Mendoza", listOf(
            Distrito("Rodríguez de Mendoza", "RDM")
        )),
        Provincia("Utcubamba", listOf(
            Distrito("Utcubamba", "UTCU")
        ))
    )),
    Departamento("ANCASH", listOf(
        Provincia("Huaraz", listOf(
            Distrito("Huaraz", "HUAR")
        )),
        Provincia("Aija", listOf(
            Distrito("Aija", "AIJA")
        )),
        Provincia("Antonio Raymondi", listOf(
            Distrito("Antonio Raymondi", "ANRA")
        )),
        Provincia("Asunción", listOf(
            Distrito("Asunción", "ASUN")
        )),
        Provincia("Bolognesi", listOf(
            Distrito("Bolognesi", "BOLO")
        )),
        Provincia("Carhuaz", listOf(
            Distrito("Carhuaz", "CARH")
        )),
        Provincia("Carlos F. Fitzcarrald", listOf(
            Distrito("Carlos F. Fitzcarrald", "CFF")
        )),
        Provincia("Casma", listOf(
            Distrito("Casma", "CASM")
        )),
        Provincia("Corongo", listOf(
            Distrito("Corongo", "CORO")
        )),
        Provincia("Huari", listOf(
            Distrito("Huari", "HUAR")
        )),
        Provincia("Huarmey", listOf(
            Distrito("Huarmey", "HUAR")
        )),
        Provincia("Huaylas", listOf(
            Distrito("Huaylas", "HUAY")
        )),
        Provincia("Mariscal Luzuriaga", listOf(
            Distrito("Mariscal Luzuriaga", "MALU")
        )),
        Provincia("Ocros", listOf(
            Distrito("Ocros", "OCRO")
        )),
        Provincia("Pallasca", listOf(
            Distrito("Pallasca", "PALL")
        )),
        Provincia("Pomabamba", listOf(
            Distrito("Pomabamba", "POMA")
        )),
        Provincia("Recuay", listOf(
            Distrito("Recuay", "RECU")
        )),
        Provincia("Santa", listOf(
            Distrito("Santa", "SANT")
        )),
        Provincia("Sihuas", listOf(
            Distrito("Sihuas", "SIHU")
        )),
        Provincia("Yungay", listOf(
            Distrito("Yungay", "YUNG")
        ))
    )),
    Departamento("APURÍMAC", listOf(
        Provincia("Abancay", listOf(
            Distrito("Abancay", "ABAN")
        )),
        Provincia("Antabamba", listOf(
            Distrito("Antabamba", "ANTA")
        )),
        Provincia("Aymaraes", listOf(
            Distrito("Aymaraes", "AYMA")
        )),
        Provincia("Cotabambas", listOf(
            Distrito("Cotabambas", "COTA")
        )),
        Provincia("Grau", listOf(
            Distrito("Grau", "GRAU")
        )),
        Provincia("Chincheros", listOf(
            Distrito("Chincheros", "CHIN")
        )),
        Provincia("Andahuaylas", listOf(
            Distrito("Andahuaylas", "ANDA")
        ))
    )),
    Departamento("AREQUIPA", listOf(
        Provincia("Arequipa", listOf(
            Distrito("Arequipa", "AREQ")
        )),
        Provincia("Camaná", listOf(
            Distrito("Camaná", "CAMA")
        )),
        Provincia("Caravelí", listOf(
            Distrito("Caravelí", "CARA")
        )),
        Provincia("Castilla", listOf(
            Distrito("Castilla", "CAST")
        )),
        Provincia("Caylloma", listOf(
            Distrito("Caylloma", "CAYL")
        )),
        Provincia("Condesuyos", listOf(
            Distrito("Condesuyos", "COND")
        )),
        Provincia("Islay", listOf(
            Distrito("Islay", "ISLA")
        )),
        Provincia("La Unión", listOf(
            Distrito("La Unión", "LAUN")
        ))
    )),
    Departamento("AYACUCHO", listOf(
        Provincia("Cangallo", listOf(
            Distrito("Cangallo", "CANG")
        )),
        Provincia("Huanta", listOf(
            Distrito("Huanta", "HUAN")
        )),
        Provincia("Huamanga", listOf(
            Distrito("Huamanga", "HUAM")
        )),
        Provincia("Huanca Sancos", listOf(
            Distrito("Huanca Sancos", "HUSA")
        )),
        Provincia("La Mar", listOf(
            Distrito("La Mar", "LAMA")
        )),
        Provincia("Lucanas", listOf(
            Distrito("Lucanas", "LUCA")
        )),
        Provincia("Parinacochas", listOf(
            Distrito("Parinacochas", "PARI")
        )),
        Provincia("Páucar del Sara Sara", listOf(
            Distrito("Páucar del Sara Sara", "PDSS")
        )),
        Provincia("Sucre", listOf(
            Distrito("Sucre", "SUCR")
        )),
        Provincia("Víctor Fajardo", listOf(
            Distrito("Víctor Fajardo", "VÍFA")
        )),
        Provincia("Vilcashuamán", listOf(
            Distrito("Vilcashuamán", "VILC")
        ))
    )),
    Departamento("CAJAMARCA", listOf(
        Provincia("Cajamarca", listOf(
            Distrito("Cajamarca", "CAJA")
        )),
        Provincia("Cajabamba", listOf(
            Distrito("Cajabamba", "CAJA")
        )),
        Provincia("Celendín", listOf(
            Distrito("Celendín", "CELE")
        )),
        Provincia("Chota", listOf(
            Distrito("Chota", "CHOT")
        )),
        Provincia("Contumazá", listOf(
            Distrito("Contumazá", "CONT")
        )),
        Provincia("Cutervo", listOf(
            Distrito("Cutervo", "CUTE")
        )),
        Provincia("Hualgayoc", listOf(
            Distrito("Hualgayoc", "HUAL")
        )),
        Provincia("Jaén", listOf(
            Distrito("Jaén", "JAÉN")
        )),
        Provincia("San Ignacio", listOf(
            Distrito("San Ignacio", "SAIG")
        )),
        Provincia("San Marcos", listOf(
            Distrito("San Marcos", "SAMA")
        )),
        Provincia("San Miguel", listOf(
            Distrito("San Miguel", "SAMI")
        )),
        Provincia("San Pablo", listOf(
            Distrito("San Pablo", "SAPA")
        )),
        Provincia("Santa Cruz", listOf(
            Distrito("Santa Cruz", "SACR")
        ))
    )),
    Departamento("CALLAO", listOf(
        Provincia("Callao", listOf(
            Distrito("Callao", "CALL")
        ))
    )),
    Departamento("CUSCO", listOf(
        Provincia("Cuzco", listOf(
            Distrito("Cuzco", "CUZC")
        )),
        Provincia("Acomayo", listOf(
            Distrito("Acomayo", "ACOM")
        )),
        Provincia("Anta", listOf(
            Distrito("Anta", "ANTA")
        )),
        Provincia("Calca", listOf(
            Distrito("Calca", "CALC")
        )),
        Provincia("Canas", listOf(
            Distrito("Canas", "CANA")
        )),
        Provincia("Canchis", listOf(
            Distrito("Canchis", "CANC")
        )),
        Provincia("Chumbivilcas", listOf(
            Distrito("Chumbivilcas", "CHUM")
        )),
        Provincia("Espinar", listOf(
            Distrito("Espinar", "ESPI")
        )),
        Provincia("La Convención", listOf(
            Distrito("La Convención", "LACO")
        )),
        Provincia("Paruro", listOf(
            Distrito("Paruro", "PARU")
        )),
        Provincia("Paucartambo", listOf(
            Distrito("Paucartambo", "PAUC")
        )),
        Provincia("Quispicanchi", listOf(
            Distrito("Quispicanchi", "QUIS")
        )),
        Provincia("Urubamba", listOf(
            Distrito("Urubamba", "URUB")
        ))
    )),
    Departamento("HUANCAVELICA", listOf(
        Provincia("Huancavelica", listOf(
            Distrito("Huancavelica", "HUAN")
        )),
        Provincia("Acobamba", listOf(
            Distrito("Acobamba", "ACOB")
        )),
        Provincia("Angaraes", listOf(
            Distrito("Angaraes", "ANGA")
        )),
        Provincia("Castrovirreyna", listOf(
            Distrito("Castrovirreyna", "CAST")
        )),
        Provincia("Churcampa", listOf(
            Distrito("Churcampa", "CHUR")
        )),
        Provincia("Huaytará", listOf(
            Distrito("Huaytará", "HUAY")
        )),
        Provincia("Tayacaja", listOf(
            Distrito("Tayacaja", "TAYA")
        ))
    )),
    Departamento("HUÁNUCO", listOf(
        Provincia("Huánuco", listOf(
            Distrito("Huánuco", "HUÁN")
        )),
        Provincia("Ambo", listOf(
            Distrito("Ambo", "AMBO")
        )),
        Provincia("Dos de Mayo", listOf(
            Distrito("Dos de Mayo", "DDM")
        )),
        Provincia("Huacaybamba", listOf(
            Distrito("Huacaybamba", "HUAC")
        )),
        Provincia("Huamalíes", listOf(
            Distrito("Huamalíes", "HUAM")
        )),
        Provincia("Leoncio Prado", listOf(
            Distrito("Leoncio Prado", "LEPR")
        )),
        Provincia("Marañón", listOf(
            Distrito("Marañón", "MARA")
        )),
        Provincia("Pachitea", listOf(
            Distrito("Pachitea", "PACH")
        )),
        Provincia("Puerto Inca", listOf(
            Distrito("Puerto Inca", "PUIN")
        )),
        Provincia("Lauricocha", listOf(
            Distrito("Lauricocha", "LAUR")
        )),
        Provincia("Yarowilca", listOf(
            Distrito("Yarowilca", "YARO")
        ))
    )),
    Departamento("ICA", listOf(
        Provincia("Ica", listOf(
            Distrito("Ica", "ICA")
        )),
        Provincia("Chincha", listOf(
            Distrito("Chincha", "CHIN")
        )),
        Provincia("Nazca", listOf(
            Distrito("Nazca", "NAZC")
        )),
        Provincia("Palpa", listOf(
            Distrito("Palpa", "PALP")
        )),
        Provincia("Pisco", listOf(
            Distrito("Pisco", "PISC")
        ))
    )),
    Departamento("JUNÍN", listOf(
        Provincia("Chanchamayo", listOf(
            Distrito("Chanchamayo", "CHAN")
        )),
        Provincia("Chupaca", listOf(
            Distrito("Chupaca", "CHUP")
        )),
        Provincia("Concepción", listOf(
            Distrito("Concepción", "CONC")
        )),
        Provincia("Huancayo", listOf(
            Distrito("Huancayo", "HUAN")
        )),
        Provincia("Jauja", listOf(
            Distrito("Jauja", "JAUJ")
        )),
        Provincia("Junín", listOf(
            Distrito("Junín", "JUNÍ")
        )),
        Provincia("Satipo", listOf(
            Distrito("Satipo", "SATI")
        )),
        Provincia("Tarma", listOf(
            Distrito("Tarma", "TARM")
        )),
        Provincia("Yauli", listOf(
            Distrito("Yauli", "YAUL")
        ))
    )),
    Departamento("LA LIBERTAD", listOf(
        Provincia("Trujillo", listOf(
            Distrito("Trujillo", "TRUJ")
        )),
        Provincia("Ascope", listOf(
            Distrito("Ascope", "ASCO")
        )),
        Provincia("Bolívar", listOf(
            Distrito("Bolívar", "BOLÍ")
        )),
        Provincia("Chepén", listOf(
            Distrito("Chepén", "CHEP")
        )),
        Provincia("Julcán", listOf(
            Distrito("Julcán", "JULC")
        )),
        Provincia("Otuzco", listOf(
            Distrito("Otuzco", "OTUZ")
        )),
        Provincia("Gran Chimú", listOf(
            Distrito("Gran Chimú", "GRCH")
        )),
        Provincia("Pacasmayo", listOf(
            Distrito("Pacasmayo", "PACA")
        )),
        Provincia("Pataz", listOf(
            Distrito("Pataz", "PATA")
        )),
        Provincia("Sánchez Carrión", listOf(
            Distrito("Sánchez Carrión", "SÁCA")
        )),
        Provincia("Santiago de Chuco", listOf(
            Distrito("Santiago de Chuco", "SDC")
        )),
        Provincia("Virú", listOf(
            Distrito("Virú", "VIRÚ")
        ))
    )),
    Departamento("LAMBAYEQUE", listOf(
        Provincia("Chiclayo", listOf(
            Distrito("Chiclayo", "CHIC")
        )),
        Provincia("Ferreñafe", listOf(
            Distrito("Ferreñafe", "FERR")
        )),
        Provincia("Lambayeque", listOf(
            Distrito("Lambayeque", "LAMB")
        ))
    )),
    Departamento("LIMA", listOf(
        Provincia("Barranca", listOf(
            Distrito("Barranca", "BARR")
        )),
        Provincia("Cajatambo", listOf(
            Distrito("Cajatambo", "CAJA")
        )),
        Provincia("Canta", listOf(
            Distrito("Canta", "CANT")
        )),
        Provincia("Cañete", listOf(
            Distrito("Cañete", "CAÑE")
        )),
        Provincia("Huaral", listOf(
            Distrito("Huaral", "HUAR")
        )),
        Provincia("Huarochirí", listOf(
            Distrito("Huarochirí", "HUAR")
        )),
        Provincia("Huaura", listOf(
            Distrito("Huaura", "HUAU")
        )),
        Provincia("Lima", listOf(
            Distrito("Lima", "LIMA")
        )),
        Provincia("Oyón", listOf(
            Distrito("Oyón", "OYÓN")
        )),
        Provincia("Yauyos", listOf(
            Distrito("Yauyos", "YAUY")
        ))
    )),
    Departamento("LORETO", listOf(
        Provincia("Maynas", listOf(
            Distrito("Maynas", "MAYN")
        )),
        Provincia("Putumayo", listOf(
            Distrito("Putumayo", "PUTU")
        )),
        Provincia("Alto Amazonas", listOf(
            Distrito("Alto Amazonas", "ALAM")
        )),
        Provincia("Loreto", listOf(
            Distrito("Loreto", "LORE")
        )),
        Provincia("Mariscal Ramón Castilla", listOf(
            Distrito("Mariscal Ramón Castilla", "MRC")
        )),
        Provincia("Requena", listOf(
            Distrito("Requena", "REQU")
        )),
        Provincia("Ucayali", listOf(
            Distrito("Ucayali", "UCAY")
        )),
        Provincia("Datem del Marañón", listOf(
            Distrito("Datem del Marañón", "DDM")
        ))
    )),
    Departamento("MADRE DE DIOS", listOf(
        Provincia("Tambopata", listOf(
            Distrito("Tambopata", "TAMB")
        )),
        Provincia("Manu", listOf(
            Distrito("Manu", "MANU")
        )),
        Provincia("Tahuamanu", listOf(
            Distrito("Tahuamanu", "TAHU")
        ))
    )),
    Departamento("MOQUEGUA", listOf(
        Provincia("Mariscal Nieto", listOf(
            Distrito("Mariscal Nieto", "MANI")
        )),
        Provincia("General Sánchez Cerro", listOf(
            Distrito("General Sánchez Cerro", "GSC")
        )),
        Provincia("Ilo", listOf(
            Distrito("Ilo", "ILO")
        ))
    )),
    Departamento("PASCO", listOf(
        Provincia("Pasco", listOf(
            Distrito("Pasco", "PASC")
        )),
        Provincia("Oxapampa", listOf(
            Distrito("Oxapampa", "OXAP")
        )),
        Provincia("Daniel A. Carrión", listOf(
            Distrito("Daniel A. Carrión", "DAC")
        ))
    )),
    Departamento("PIURA", listOf(
        Provincia("Ayabaca", listOf(
            Distrito("Ayabaca", "AYAB")
        )),
        Provincia("Huancabamba", listOf(
            Distrito("Huancabamba", "HUAN")
        )),
        Provincia("Morropón", listOf(
            Distrito("Morropón", "MORR")
        )),
        Provincia("Piura", listOf(
            Distrito("Piura", "PIUR")
        )),
        Provincia("Sechura", listOf(
            Distrito("Sechura", "SECH")
        )),
        Provincia("Sullana", listOf(
            Distrito("Sullana", "SULL")
        )),
        Provincia("Paita", listOf(
            Distrito("Paita", "PAIT")
        )),
        Provincia("Talara", listOf(
            Distrito("Talara", "TALA")
        ))
    )),
    Departamento("PUNO", listOf(
        Provincia("San Román", listOf(
            Distrito("San Román", "SARO")
        )),
        Provincia("Puno", listOf(
            Distrito("Puno", "PUNO")
        )),
        Provincia("Azángaro", listOf(
            Distrito("Azángaro", "AZÁN")
        )),
        Provincia("Chucuito", listOf(
            Distrito("Chucuito", "CHUC")
        )),
        Provincia("El Collao", listOf(
            Distrito("El Collao", "ELCO")
        )),
        Provincia("Melgar", listOf(
            Distrito("Melgar", "MELG")
        )),
        Provincia("Carabaya", listOf(
            Distrito("Carabaya", "CARA")
        )),
        Provincia("Huancané", listOf(
            Distrito("Huancané", "HUAN")
        )),
        Provincia("Sandia", listOf(
            Distrito("Sandia", "SAND")
        )),
        Provincia("San Antonio de Putina", listOf(
            Distrito("San Antonio de Putina", "SADP")
        )),
        Provincia("Lampa", listOf(
            Distrito("Lampa", "LAMP")
        )),
        Provincia("Yunguyo", listOf(
            Distrito("Yunguyo", "YUNG")
        )),
        Provincia("Moho", listOf(
            Distrito("Moho", "MOHO")
        ))
    )),
    Departamento("SAN MARTÍN", listOf(
        Provincia("Bellavista", listOf(
            Distrito("Bellavista", "BELL")
        )),
        Provincia("El Dorado", listOf(
            Distrito("El Dorado", "ELDO")
        )),
        Provincia("Huallaga", listOf(
            Distrito("Huallaga", "HUAL")
        )),
        Provincia("Lamas", listOf(
            Distrito("Lamas", "LAMA")
        )),
        Provincia("Mariscal Cáceres", listOf(
            Distrito("Mariscal Cáceres", "MACÁ")
        )),
        Provincia("Moyobamba", listOf(
            Distrito("Moyobamba", "MOYO")
        )),
        Provincia("Picota", listOf(
            Distrito("Picota", "PICO")
        )),
        Provincia("Rioja", listOf(
            Distrito("Rioja", "RIOJ")
        )),
        Provincia("San Martín", listOf(
            Distrito("San Martín", "SAMA")
        )),
        Provincia("Tocache", listOf(
            Distrito("Tocache", "TOCA")
        ))
    )),
    Departamento("TACNA", listOf(
        Provincia("Tacna", listOf(
            Distrito("Tacna", "TACN")
        )),
        Provincia("Candarave", listOf(
            Distrito("Candarave", "CAND")
        )),
        Provincia("Jorge Basadre", listOf(
            Distrito("Jorge Basadre", "JOBA")
        )),
        Provincia("Tarata", listOf(
            Distrito("Tarata", "TARA")
        ))
    )),
    Departamento("TUMBES", listOf(
        Provincia("Tumbes", listOf(
            Distrito("Tumbes", "TUMB")
        )),
        Provincia("Zarumilla", listOf(
            Distrito("Zarumilla", "ZARU")
        )),
        Provincia("Contralmirante Villar", listOf(
            Distrito("Contralmirante Villar", "COVI")
        ))
    )),
    Departamento("UCAYALI", listOf(
        Provincia("Coronel Portillo", listOf(
            Distrito("Coronel Portillo", "COPO")
        )),
        Provincia("Atalaya", listOf(
            Distrito("Atalaya", "ATAL")
        )),
        Provincia("Padre Abad", listOf(
            Distrito("Padre Abad", "PAAB")
        )),
        Provincia("Purús", listOf(
            Distrito("Purús", "PURÚ")
        ))
    ))
)
