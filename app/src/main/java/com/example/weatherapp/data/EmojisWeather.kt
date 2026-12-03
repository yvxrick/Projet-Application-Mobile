package com.example.weatherapp.data

enum class WeatherEmojisDescription(
    val emoji: String,
    val description: String
) {
    // Météo
    ENSOLEILLE("☀️", "Ensoleillé"),
    PARTIELLEMENT_NUAGEUX("🌤️", "Partiellement nuageux"),
    NUAGEUX("☁️", "Nuageux"),
    PLUIE("🌧️", "Pluie"),
    FORTE_PLUIE("🌧️", "Forte pluie"),
    ORAGE("⛈️", "Orage"),
    NEIGE("❄️", "Neige"),
    FROID("☃\uFE0F", "Froid"),
    GEL("🧊", "Gel"),
    CHAUD("🔥", "Chaud"),
    NORMAL("☁\uFE0F", "Agréable"),
    VENTEUX("💨", "Venteux"),
    BROUILLARD("🌫️", "Brouillard"),
    ARC_EN_CIEL("🌈", "Arc-en-ciel"),

    // Conditions de l'eau
    EAU_CALME("🌊", "Eau calme"),
    VAGUES("🌊", "Vagues"),
    EAU_AGITEE("🌊", "Eau agitée"),
    INONDATION("🌊", "Inondation"),
    GOUTTE_EAU("💧", "Goutte d'eau"),
    OCEAN("🌊", "Océan"),
    PLAGE("🏖️", "Plage"),
    NATATION("🏊", "Natation"),
    PLONGEE("🤿", "Plongée"),

    INCONNU("❓", "Inconnu");

    override fun toString(): String = emoji
}