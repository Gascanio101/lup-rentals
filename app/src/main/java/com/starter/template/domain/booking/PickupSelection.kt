package com.starter.template.domain.booking

import com.starter.template.domain.model.PickupPoint

/** Store pins shown on the Formentera map. Hotel delivery is a separate action. */
object PickupSelection {
    val storePoints: List<PickupPoint> = listOf(
        PickupPoint.LA_SAVINA,
        PickupPoint.ES_PUJOLS,
        PickupPoint.MIGJORN,
        PickupPoint.ES_CALO,
    )

    fun isStore(point: PickupPoint): Boolean = point in storePoints

    fun isHotelDelivery(point: PickupPoint): Boolean = point == PickupPoint.HOTEL_DELIVERY

    fun selectStore(point: PickupPoint): PickupPoint {
        require(isStore(point)) { "Hotel delivery is not a map pin" }
        return point
    }

    fun selectHotelDelivery(): PickupPoint = PickupPoint.HOTEL_DELIVERY
}
