package com.repforge.app.domain.model

/**
 * Pure Push-Up Challenge catalog: ONLY Standard Push-up.
 */
object ExerciseCatalog {

    const val STANDARD_ID = "standard_pushup"

    val standardPushUp = Exercise(
        id = STANDARD_ID,
        name = "Push-up",
        shortName = "Push-up",
        difficulty = 2,
        primaryMuscles = listOf(MuscleGroup.CHEST, MuscleGroup.TRICEPS),
        secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.CORE),
        description = "The only movement in RepForge: strict bodyweight push-ups, built from your current max to 100 consecutive reps.",
        steps = listOf(
            "Start in a high plank with hands under your shoulders and feet together.",
            "Brace your core and squeeze your glutes so your body forms one straight line.",
            "Lower your chest smoothly toward the floor with elbows angled ~45 degrees.",
            "Press straight back up through your palms to full arm lockout."
        ),
        commonMistakes = listOf(
            "Half-reps that skip full depth or full lockout.",
            "Elbows flaring wide to 90 degrees.",
            "Hips sagging or piking upward when fatigued."
        ),
        defaultSetTarget = 12,
        defaultSets = 3,
        defaultRestSeconds = 60,
        xpPerUnit = 2
    )

    val all: List<Exercise> = listOf(standardPushUp)

    fun getById(id: String): Exercise = standardPushUp
}
