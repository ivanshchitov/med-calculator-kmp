package org.dishch.medcalculator.feature.medications.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import org.dishch.medcalculator.feature.medications.domain.model.DosageRegimen
import org.dishch.medcalculator.feature.medications.domain.model.DosageUnit
import org.dishch.medcalculator.feature.medications.domain.model.Route

@Entity(
    tableName = "dosage_regimens",
    foreignKeys = [
        ForeignKey(
            entity = MedicationEntity::class,
            parentColumns = ["id"],
            childColumns = ["medication_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["medication_id"])]
)
data class DosageRegimenEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "medication_id") val medicationId: String,
    @ColumnInfo(name = "route") val route: Route,
    @ColumnInfo(name = "from_months") val fromMonths: Int,
    @ColumnInfo(name = "to_months") val toMonths: Int,
    @ColumnInfo(name = "from_kg") val fromKg: Double?,
    @ColumnInfo(name = "to_kg") val toKg: Double?,
    @ColumnInfo(name = "dose_min") val doseMin: Double?,
    @ColumnInfo(name = "dose_max") val doseMax: Double?,
    @ColumnInfo(name = "unit") val dosageUnit: DosageUnit,
    @ColumnInfo(name = "max_dose_mg") val maxDoseMg: Double?,
    @ColumnInfo(name = "note") val note: String?
)

fun DosageRegimenEntity.toDomain(): DosageRegimen =
    DosageRegimen(
        id = id,
        fromMonths = fromMonths,
        toMonths = toMonths,
        fromKg = fromKg,
        toKg = toKg,
        minDose = doseMin,
        maxDose = doseMax,
        maxDoseMg = maxDoseMg,
        route = route,
        dosageUnit = dosageUnit,
        medicationId = medicationId,
    )