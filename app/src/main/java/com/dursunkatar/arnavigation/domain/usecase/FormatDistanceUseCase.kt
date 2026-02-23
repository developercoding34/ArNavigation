package com.dursunkatar.arnavigation.domain.usecase

import com.dursunkatar.arnavigation.domain.model.Distance
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Formats a Distance value into a human-readable string.
 * - Under 1000m: "X m" (rounded to nearest meter)
 * - 1000m and above: "X.X km" (one decimal place)
 */
@Singleton
class FormatDistanceUseCase @Inject constructor() {

    operator fun invoke(distance: Distance): String {
        return if (distance.meters < 1000.0) {
            "${distance.meters.toLong()} m"
        } else {
            val km = distance.kilometers
            val formatted = String.format(Locale.ROOT, "%.1f", km)
            "$formatted km"
        }
    }
}
