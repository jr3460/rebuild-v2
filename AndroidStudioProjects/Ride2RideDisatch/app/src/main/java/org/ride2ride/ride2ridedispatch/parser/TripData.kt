package org.ride2ride.ride2ridedispatch.parser

import java.util.UUID

/**
 * RIDE2RIDE DISPATCH - THE 12-POINT MANIFEST
 * Logic: Full audit trail for rideshare trip encapsulation.
 * PROTOCOL: WARNINGS ARE ERRORS - LEAD ELECTRICIAN SPEC.
 */
data class TripData(
    val uuid: String = UUID.randomUUID().toString(), // Unique Identifier for Ledger/Sync
    val type: String,      // UberX, Uber Black, Premier, etc.
    val context: String,   // Reserve, Share, Hourly, etc.
    val fare: String,      // The Dollar Amount
    val rating: String,    // Rider Rating
    val surge: String,     // Surge Multiplier/Amount
    val pTime: String,     // Time to Pickup
    val pDist: String,     // Distance to Pickup
    val pLoc: String,      // Pickup Location/Address
    val dTime: String,     // Trip Duration (Dropoff Time)
    val dDist: String,     // Trip Distance (Dropoff Distance)
    val dLoc: String       // Dropoff Location/Address
)