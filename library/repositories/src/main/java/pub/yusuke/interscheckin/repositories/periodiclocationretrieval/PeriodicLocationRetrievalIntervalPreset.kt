package pub.yusuke.interscheckin.repositories.periodiclocationretrieval

enum class PeriodicLocationRetrievalIntervalPreset(val intervalSeconds: Long) {
    High(10),
    Medium(15),
    Low(30),
}
