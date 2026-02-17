package com.example.bikerentalapp.data.repository

import com.example.bikerentalapp.data.model.Rental

object RentalRepository {

    var activeRental: Rental? = null
//    val rentalHistory = mutableListOf<Rental>()
val rentalHistory = mutableListOf(
    Rental(
        bikeId = "B001",
        startTime = System.currentTimeMillis() - 3600_000, // pre 1h
        endTime = System.currentTimeMillis() - 1800_000,   // pre 30min
        pricePerHour = 50.0,
        imageUri = "https://via.placeholder.com/150/0000FF/808080?text=B001"
    ),
    Rental(
        bikeId = "B002",
        startTime = System.currentTimeMillis() - 7200_000, // pre 2h
        endTime = System.currentTimeMillis() - 3600_000,   // pre 1h
        pricePerHour = 75.0,
        imageUri = "https://via.placeholder.com/150/FF0000/FFFFFF?text=B002"
    ),
    Rental(
        bikeId = "B003",
        startTime = System.currentTimeMillis() - 5400_000, // pre 1h30min
        endTime = System.currentTimeMillis() - 1800_000,   // pre 30min
        pricePerHour = 60.0,
        imageUri = "https://www.google.com/search?sca_esv=1fdb52a84a70d5f7&rlz=1C1GCEA_enRS963RS963&sxsrf=ANbL-n5I7FHOXN-fvwUOjfHGw775fk002g:1769974457003&udm=2&fbs=ADc_l-aYG5x8-d5ibnXMiddSQf3iPFI3XMezC0rbXzfktIPjQp1x2jIzBlATx_ViNv2Emll1H5inmb_NsIWqPMA3GqaFm3IIQrsoqwoytDomo9sf4axle0f7Jz8twgjhzPC0fZRuUL-2AFS0RHGdHr5oaaKH3Ivp-vqAvFEGyzM8RAgyr2nWoUY0u08r7O0MeuSaBM2HiGxWkfjr8w-lU78yF5V0Lmd2Soszn1y1ARC5lcQJTuWHyi0&q=bicycle&sa=X&ved=2ahUKEwj-s5XWhLmSAxXgRvEDHa4SEC0QtKgLegQIGBAB&biw=680&bih=711&dpr=1.25&aic=0#sv=CAMSVhoyKhBlLW5lWGp0RUVuVFFCemRNMg5uZVhqdEVFblRRQnpkTToOQXpmcEdxdUtBUlJCc00gBCocCgZtb3NhaWMSEGUtbmVYanRFRW5UUUJ6ZE0YADABGAcg4oLNvAkwAkoKCAEQAhgCIAIoAg"
    )
)

    fun startRental(rental: Rental) {
        activeRental = rental
    }

    fun endRental(rental: Rental) {
        activeRental?.let {
            it.endTime = System.currentTimeMillis()
            it.imageUri = rental.imageUri
            rentalHistory.add(it)
            activeRental = null
        }
    }
}
