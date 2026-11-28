package dev.frigidus.temperature.punishment;

import net.minecraft.entity.attribute.EntityAttribute;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PunishmentState {

    private String activeStageId;

    private final Map<UUID, EntityAttribute> appliedAttributes =
            new HashMap<>();

    private final Map<String, Long> lastDamageTicks =
            new HashMap<>();

    private long lastEffectRefreshTick = -1L;

    public String getActiveStageId() {
        return activeStageId;
    }

    public boolean hasActiveStage() {
        return activeStageId != null;
    }

    public void setActiveStageId(String stageId) {
        if (stageId == null
                ? activeStageId == null
                : stageId.equals(activeStageId)) {
            return;
        }

        activeStageId = stageId;
        lastDamageTicks.clear();
        lastEffectRefreshTick = -1L;
    }

    public Map<UUID, EntityAttribute> getAppliedAttributes() {
        return Map.copyOf(appliedAttributes);
    }

    public void trackAttribute(
            UUID modifierId,
            EntityAttribute attribute
    ) {
        appliedAttributes.put(modifierId, attribute);
    }

    public void untrackAttribute(UUID modifierId) {
        appliedAttributes.remove(modifierId);
    }

    public void clearTrackedAttributes() {
        appliedAttributes.clear();
    }

    public long getLastEffectRefreshTick() {
        return lastEffectRefreshTick;
    }

    public void setLastEffectRefreshTick(long tick) {
        lastEffectRefreshTick = tick;
    }

    public boolean shouldRefreshEffects(
            long currentTick,
            int intervalTicks
    ) {
        return lastEffectRefreshTick < 0L
                || currentTick - lastEffectRefreshTick
                >= intervalTicks;
    }

    public long getLastDamageTick(String ruleId) {
        return lastDamageTicks.getOrDefault(ruleId, -1L);
    }

    public void setLastDamageTick(
            String ruleId,
            long tick
    ) {
        lastDamageTicks.put(ruleId, tick);
    }

    public void removeDamageTimer(String ruleId) {
        lastDamageTicks.remove(ruleId);
    }

    public void clearDamageTimers() {
        lastDamageTicks.clear();
    }

    public void reset() {
        activeStageId = null;
        appliedAttributes.clear();
        lastDamageTicks.clear();
        lastEffectRefreshTick = -1L;
    }
}
