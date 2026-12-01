package org.dishch.medcalculator.feature.medications.domain.model

import kotlinx.serialization.Serializable

enum class Route { IV, IM, SC }
enum class DosageUnit { MG, MG_PER_KG }

@Serializable
data class DosageRegimen(
    val id: Long,
    val fromMonths: Int,
    val toMonths: Int,
    val fromKg: Double?,
    val toKg: Double?,
    val minDose: Double?,
    val maxDose: Double?,
    val maxDoseMg: Double?,
    val route: Route,
    val dosageUnit: DosageUnit,
    val medicationId: String
)

fun DosageRegimen.isWeightRangeValid(): Boolean = isFromKgValid() && isToKgValid()
fun DosageRegimen.isFromKgValid(): Boolean = fromKg != null
fun DosageRegimen.isToKgValid(): Boolean = toKg != null
