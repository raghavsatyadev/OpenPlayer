// Google AI-Era Borealis emerald palette derived from the OpenPlayer logo, with glacier-cyan & gold accents.
// Pure OLED #000000 dark canvas and pure #FFFFFF light canvas with smoked/frost glass panels.

package io.github.raghavsatyadev.openplayer.ui.theme

import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.energyDarkColorScheme
import io.github.raghavsatyadev.appkit.energy.energyLightColorScheme

internal val BrandLightScheme =
    energyLightColorScheme(
        hue = EnergyHue.Emerald,
        secondary = EnergyHue.Aqua,
        tertiary = EnergyHue.Gold,
    )

internal val BrandDarkScheme =
    energyDarkColorScheme(
        hue = EnergyHue.Emerald,
        secondary = EnergyHue.Aqua,
        tertiary = EnergyHue.Gold,
    )
