package org.ride2ride.ride2ridedispatch.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.ride2ride.ride2ridedispatch.parser.TripData
import timber.log.Timber

/**
 * RIDE2RIDE DISPATCH - THE LEDGER
 * Logic: Persistent SQLite storage for the 12-point manifest.
 * PROTOCOL: FULL FILE ONLY - LEAD ELECTRICIAN SPEC.
 */
class DispatchLedger(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "dispatch_ledger.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_TRIPS = "trips"

        // 12-Point Schema
        private const val COL_ID = "id"
        private const val COL_UUID = "uuid"
        private const val COL_TYPE = "type"
        private const val COL_CONTEXT = "context"
        private const val COL_FARE = "fare"
        private const val COL_RATING = "rating"
        private const val COL_SURGE = "surge"
        private const val COL_P_TIME = "pTime"
        private const val COL_P_DIST = "pDist"
        private const val COL_P_LOC = "pLoc"
        private const val COL_D_TIME = "dTime"
        private const val COL_D_DIST = "dDist"
        private const val COL_D_LOC = "dLoc"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE $TABLE_TRIPS ("
                + "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COL_UUID TEXT,"
                + "$COL_TYPE TEXT,"
                + "$COL_CONTEXT TEXT,"
                + "$COL_FARE TEXT,"
                + "$COL_RATING TEXT,"
                + "$COL_SURGE TEXT,"
                + "$COL_P_TIME TEXT,"
                + "$COL_P_DIST TEXT,"
                + "$COL_P_LOC TEXT,"
                + "$COL_D_TIME TEXT,"
                + "$COL_D_DIST TEXT,"
                + "$COL_D_LOC TEXT)")
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_TRIPS")
        onCreate(db)
    }

    /**
     * THE FIX: This function now accepts the 12-point 'TripData' object.
     * This will instantly stop the 'distance' and 'time' errors in your Service.
     */
    fun saveTripData(trip: TripData) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_UUID, trip.uuid)
            put(COL_TYPE, trip.type)
            put(COL_CONTEXT, trip.context)
            put(COL_FARE, trip.fare)
            put(COL_RATING, trip.rating)
            put(COL_SURGE, trip.surge)
            put(COL_P_TIME, trip.pTime)
            put(COL_P_DIST, trip.pDist)
            put(COL_P_LOC, trip.pLoc)
            put(COL_D_TIME, trip.dTime)
            put(COL_D_DIST, trip.dDist)
            put(COL_D_LOC, trip.dLoc)
        }

        val id = db.insert(TABLE_TRIPS, null, values)
        if (id != -1L) {
            Timber.d("Ledger Commit Successful: ${trip.uuid}")
        } else {
            Timber.e("Ledger Commit FAILED")
        }
        db.close()
    }
}