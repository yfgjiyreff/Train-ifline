package com.example.tramoffline.data

data class TramStation(
    val id: String,
    val line: String,
    val order: Int,
    val name: String,
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    val hasCoordinates: Boolean get() = latitude != null && longitude != null
}

data class TramLine(
    val id: String,
    val titleArabic: String,
    val startName: String,
    val endName: String,
    val stations: List<TramStation>
)

/**
 * Offline network catalogue. Station order/names are based on the published T1-T4 line lists.
 * Coordinates are included only where a station page supplied a published coordinate pair.
 * Missing values are intentionally null; do not fill them with guessed/interpolated GPS points.
 */
object StationDatabase {
    private fun s(line: String, order: Int, name: String, lat: Double? = null, lon: Double? = null) =
        TramStation("${line}_${order + 1}", line, order, name, lat, lon)

    val lines: List<TramLine> = listOf(
        TramLine("T1", "الخط الأول", "Lissasfa", "Sidi Moumen", listOf(
            s("T1", 0, "Lissasfa", 33.5350, -7.6701),
            s("T1", 1, "Al Laymoun", 33.5401, -7.6664),
            s("T1", 2, "Facultés", 33.5459, -7.6572),
            s("T1", 3, "Gare de Casa-Sud", 33.5420, -7.6506),
            s("T1", 4, "Zénith", 33.5408, -7.6428),
            s("T1", 5, "Technopark"),
            s("T1", 6, "Panoramique"),
            s("T1", 7, "Gare de l'Oasis", 33.5542, -7.6312),
            s("T1", 8, "Mekka", 33.5578, -7.6298),
            s("T1", 9, "Bachkou", 33.5652, -7.6268),
            s("T1", 10, "Abdelmoumen"),
            s("T1", 11, "Faculté de Médecine", 33.5749, -7.6258),
            s("T1", 12, "Les Hôpitaux", 33.5800, -7.6248),
            s("T1", 13, "Avenue Hassan II", 33.5841, -7.6231),
            s("T1", 14, "Place Mohammed V", 33.5896, -7.6200),
            s("T1", 15, "Place des Nations-Unies", 33.5951, -7.6181),
            s("T1", 16, "Marché Central", 33.5946, -7.6126),
            s("T1", 17, "Mohammed Diouri", 33.5937, -7.6078),
            s("T1", 18, "La Résistance", 33.5935, -7.6032),
            s("T1", 19, "Place Al Yassir", 33.5929, -7.5969),
            s("T1", 20, "Gare de Casa-Voyageurs", 33.5903, -7.5920),
            s("T1", 21, "Bahmad"),
            s("T1", 22, "Anciens Abattoirs", 33.5910, -7.5786),
            s("T1", 23, "Grande Ceinture", 33.5904, -7.5738),
            s("T1", 24, "Ali Yata", 33.5915, -7.5700),
            s("T1", 25, "Achouhada", 33.5885, -7.5677),
            s("T1", 26, "Hay Mohammadi", 33.5856, -7.5668),
            s("T1", 27, "Ibn Tachfine", 33.5808, -7.5634),
            s("T1", 28, "Hay Raja", 33.5767, -7.5485),
            s("T1", 29, "Forces Auxiliaires", 33.5747, -7.5395),
            s("T1", 30, "Okba Ibnou Nafia", 33.5729, -7.5326),
            s("T1", 31, "Attacharouk", 33.5724, -7.5242),
            s("T1", 32, "Hôpital Sidi Moumen", 33.5766, -7.5177),
            s("T1", 33, "Mohammed Zefzaf", 33.5823, -7.5087),
            s("T1", 34, "Nassim", 33.5849, -7.5047),
            s("T1", 35, "Sidi Moumen", 33.5870, -7.5015)
        )),
        TramLine("T2", "الخط الثاني", "Aïn Diab", "Sidi Bernoussi", listOf(
            s("T2", 0, "Aïn Diab"),
            s("T2", 1, "Littoral"),
            s("T2", 2, "Hay Hassani", 33.5766, -7.6730),
            s("T2", 3, "Sidi Abderrahmane", 33.5720, -7.6694),
            s("T2", 4, "Cité de l'Air", 33.5682, -7.6642),
            s("T2", 5, "Abdellah Ben Cherif"),
            s("T2", 6, "Place Financière"),
            s("T2", 7, "Anfa Park"),
            s("T2", 8, "Anfa Clubs", 33.5613, -7.6530),
            s("T2", 9, "Beauséjour", 33.5643, -7.6479),
            s("T2", 10, "Ghandi"),
            s("T2", 11, "Riviera"),
            s("T2", 12, "Derb Ghalef"),
            s("T2", 13, "Anoual"),
            s("T2", 14, "L'Hermitage"),
            s("T2", 15, "2 Mars"),
            s("T2", 16, "El Fida"),
            s("T2", 17, "Place Sraghna"),
            s("T2", 18, "Derb Sultan"),
            s("T2", 19, "Hay El Farah"),
            s("T2", 20, "Derb Milan"),
            s("T2", 21, "Cimetière Achouhada"),
            s("T2", 22, "Hay Adil"),
            s("T2", 23, "Mdakra"),
            s("T2", 24, "Kissariat Hay Mohammadi"),
            s("T2", 25, "Carrières Centrales"),
            s("T2", 26, "Dar Lamane"),
            s("T2", 27, "Al Wifaq"),
            s("T2", 28, "Al Aman"),
            s("T2", 29, "Préfecture d'Aïn Sebaâ"),
            s("T2", 30, "Gare d'Aïn Sebaâ"),
            s("T2", 31, "Abou Dhar Al Ghifari"),
            s("T2", 32, "Sidi Bernoussi", 33.6101, -7.5098)
        )),
        TramLine("T3", "الخط الثالث", "Gare Casa-Port", "Hay Al Wahda", listOf(
            s("T3", 0, "Gare Casa-Port", 33.5983, -7.6120),
            s("T3", 1, "Mohammed Smiha"),
            s("T3", 2, "Place de la Victoire"),
            s("T3", 3, "Mohammed Zerktouni"),
            s("T3", 4, "Habous"),
            s("T3", 5, "Garage Allal"),
            s("T3", 6, "Derb Tolba"),
            s("T3", 7, "Derb Chorfa"),
            s("T3", 8, "Abou Chouaïb Doukkali"),
            s("T3", 9, "Afriquia"),
            s("T3", 10, "Dar Attouzani"),
            s("T3", 11, "Boulevard Mohammed VI"),
            s("T3", 12, "6 Novembre"),
            s("T3", 13, "Abdessalam Ennaciri"),
            s("T3", 14, "Jardin Alesco"),
            s("T3", 15, "Hay Lalla Meriem"),
            s("T3", 16, "Idriss El Allam – El Harti"),
            s("T3", 17, "Abdelkader Essahraoui"),
            s("T3", 18, "10 Mars"),
            s("T3", 19, "Hay Al Wahda", 33.5447, -7.5489)
        )),
        TramLine("T4", "الخط الرابع", "Parc de la Ligue Arabe", "Mohammed Erradi", listOf(
            s("T4", 0, "Parc de la Ligue Arabe", 33.5881, -7.6221),
            s("T4", 1, "Mers Sultan"),
            s("T4", 2, "Jaber Ibn Hayane"),
            s("T4", 3, "La Gironde"),
            s("T4", 4, "Ifni"),
            s("T4", 5, "Aïn Borja"),
            s("T4", 6, "Gare Ouled Ziane"),
            s("T4", 7, "Hay Tissir"),
            s("T4", 8, "Jardin Chtaïba"),
            s("T4", 9, "Boulevard du Nil"),
            s("T4", 10, "Hay Assalama"),
            s("T4", 11, "Mohammed Bouziane"),
            s("T4", 12, "Idriss El Allam – El Harti"),
            s("T4", 13, "Hay El Falah"),
            s("T4", 14, "Faculté Ben M'Sick"),
            s("T4", 15, "Mohammed Joudar"),
            s("T4", 16, "Moulay Rachid"),
            s("T4", 17, "Zone Industrielle", 33.5704, -7.5248),
            s("T4", 18, "Mohammed Erradi", 33.5692, -7.5182)
        ))
    )

    val allStations: List<TramStation> = lines.flatMap { it.stations }
    val geoLocatedStations: List<TramStation> = allStations.filter { it.hasCoordinates }
    fun line(id: String): TramLine? = lines.firstOrNull { it.id == id }
}
