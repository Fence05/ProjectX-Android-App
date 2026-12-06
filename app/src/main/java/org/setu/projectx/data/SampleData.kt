package org.setu.projectx.data

import org.setu.projectx.models.TechStore

object SampleStores {
    val all = listOf(
        TechStore(name = "PixelPoint", city = "Dublin", priceLevel = 2, latitude = 53.350, longitude = -6.260),
        TechStore(name = "FixIt Fast", city = "Cork", priceLevel = 1, latitude = 51.897, longitude = -8.470),
        TechStore(name = "Circuit Hub", city = "Galway", priceLevel = 3, latitude = 53.270, longitude = -9.057),
        TechStore(name = "ByteBench", city = "Waterford", priceLevel = 1, latitude = 52.259, longitude = -7.110),
        TechStore(name = "NovaTech", city = "Dublin", priceLevel = 3, latitude = 53.343, longitude = -6.267),
        TechStore(name = "ScreenSavers", city = "Limerick", priceLevel = 2, latitude = 52.668, longitude = -8.627),
        TechStore(name = "GigaMart", city = "Cork", priceLevel = 2, latitude = 51.903, longitude = -8.468),
        TechStore(name = "Chip & Dip", city = "Kilkenny", priceLevel = 1, latitude = 52.654, longitude = -7.245),
        TechStore(name = "Voltage Vault", city = "Galway", priceLevel = 2, latitude = 53.274, longitude = -9.049),
        TechStore(name = "RepairHaus", city = "Dublin", priceLevel = 2, latitude = 53.349, longitude = -6.243)
    )
}