package com.y271727uy.moderndelight.util.block_util;

/** Machine that stores the experience of finished recipes until the player collects it. */
public interface ExperienceHolder {
    /** Returns the stored experience and resets it to zero. */
    int takeExperience();
}
