package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class GuideStepTest {

    @Test
    fun guideNeedsNameAndGenderFirst() {
        assertNotNull(GuideStep.You.missing(ProfileDraft()))
        assertNotNull(GuideStep.You.missing(ProfileDraft(displayName = "Anna")))
        assertNull(GuideStep.You.missing(ProfileDraft(displayName = "Anna", gender = Gender.Woman)))
        assertNull(GuideStep.Place.missing(ProfileDraft()))
    }
}
