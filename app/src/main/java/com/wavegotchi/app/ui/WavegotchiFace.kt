package com.wavegotchi.app.ui

data class WavegotchiFace(
    val kaomoji: String,
    val mood: String,
)

object WavegotchiFaces {
    val Debugging = WavegotchiFace("(#__#)", "debugging")
    val Broken = WavegotchiFace("(☓‿‿☓)", "broken")

    val ScanningA = WavegotchiFace("( ⚆⚆)", "scanning")
    val ScanningB = WavegotchiFace("(☉☉ )", "scanning")
    val ObservingA = WavegotchiFace("( ◕‿◕)", "observing")
    val ObservingB = WavegotchiFace("(◕‿◕ )", "observing")
    val Saving = WavegotchiFace("(✜‿‿✜)", "smart")

    val Awakening = WavegotchiFace("(≖‿‿≖)", "awakening")
    val Normal = WavegotchiFace("(◕‿‿◕)", "awake / normal")
    val Happy = WavegotchiFace("(•‿‿•)", "happy")
    val Motivated = WavegotchiFace("(☼‿‿☼)", "motivated")
    val Excited = WavegotchiFace("(ᵔ◡◡ᵔ)", "excited")
    val Friendly = WavegotchiFace("(♥‿‿♥)", "friendly")
    val Grateful = WavegotchiFace("(^‿‿^)", "grateful")

    val Bored = WavegotchiFace("(-__-)", "bored")
    val Demotivated = WavegotchiFace("(≖__≖)", "demotivated")
    val Sad = WavegotchiFace("(╥☁╥ )", "sad")
    val Lonely = WavegotchiFace("(ب__ب)", "lonely")
    val Sleeping = WavegotchiFace("(⇀‿‿↼)", "sleeping")
}
