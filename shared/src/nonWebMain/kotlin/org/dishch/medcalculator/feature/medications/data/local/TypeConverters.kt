package org.dishch.medcalculator.feature.medications.data.local

import androidx.room.TypeConverter
import org.dishch.medcalculator.feature.medications.domain.model.DosageUnit
import org.dishch.medcalculator.feature.medications.domain.model.Route

class RouteTypeConverter {

    @TypeConverter
    fun fromRoute(route: Route): String = route.name

    @TypeConverter
    fun toRoute(value: String): Route = Route.valueOf(value)
}

class UnitTypeConverter {

    @TypeConverter
    fun fromUnit(dosageUnit: DosageUnit): String = dosageUnit.name

    @TypeConverter
    fun toUnit(value: String): DosageUnit = DosageUnit.valueOf(value)
}
