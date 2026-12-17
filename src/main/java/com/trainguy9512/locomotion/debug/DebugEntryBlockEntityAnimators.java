package com.trainguy9512.locomotion.debug;

import com.trainguy9512.locomotion.animation.animator.JointAnimatorDispatcher;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import static com.trainguy9512.locomotion.debug.LocomotionDebugScreenEntries.GROUP;

public class DebugEntryBlockEntityAnimators implements DebugScreenEntry {

    @Override
    public void display(DebugScreenDisplayer displayer, @Nullable Level level, @Nullable LevelChunk clientChunk, @Nullable LevelChunk serverChunk) {
        displayer.addToGroup(GROUP, "Block Entity Joint Animators currently evaluating:");
        JointAnimatorDispatcher.getInstance().getCurrentlyEvaluatingBlockEntityJointAnimators().forEach((blockPos, identifier) -> {
            displayer.addToGroup(GROUP, blockPos.toShortString() + ": " + identifier.toString());
        });
    }
}
