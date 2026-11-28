package dev.frigidus.temperature.punishment;


import dev.frigidus.config.PunishmentConfig;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;


import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;



public final class AttributePunishmentHandler {

    private AttributePunishmentHandler() {
    }

    public static void apply(
            ServerPlayerEntity player,
            PunishmentState state,
            PunishmentConfig.Stage stage
    ) {
        Map<UUID, DesiredModifier> desired = new HashMap<>();

        if (stage != null && stage.enabled) {
            for (PunishmentConfig.AttributeRule rule
                    : stage.attributes) {

                if (!rule.enabled || rule.amount == 0.0) {
                    continue;
                }

                Identifier attributeId =
                        Identifier.tryParse(rule.attribute);

                if (attributeId == null) {
                    continue;
                }

                EntityAttribute attribute = Registries.ATTRIBUTE
                        .getOrEmpty(attributeId)
                        .orElse(null);

                if (attribute == null) {
                    continue;
                }

                EntityAttributeInstance instance =
                        player.getAttributeInstance(attribute);

                if (instance == null) {
                    continue;
                }

                UUID modifierId = createModifierId(
                        stage.id,
                        rule.id,
                        attributeId
                );

                EntityAttributeModifier modifier =
                        new EntityAttributeModifier(
                                modifierId,
                                "frigidus:" + stage.id + "/" + rule.id,
                                rule.amount,
                                convertOperation(rule.operation)
                        );

                desired.put(
                        modifierId,
                        new DesiredModifier(attribute, modifier)
                );
            }
        }

        for (Map.Entry<UUID, EntityAttribute> entry
                : state.getAppliedAttributes().entrySet()) {

            DesiredModifier wanted = desired.get(entry.getKey());

            if (wanted == null
                    || wanted.attribute() != entry.getValue()) {

                removeModifier(
                        player,
                        entry.getValue(),
                        entry.getKey()
                );

                state.untrackAttribute(entry.getKey());
            }
        }

        for (Map.Entry<UUID, DesiredModifier> entry
                : desired.entrySet()) {

            UUID modifierId = entry.getKey();
            DesiredModifier wanted = entry.getValue();

            EntityAttributeInstance instance =
                    player.getAttributeInstance(wanted.attribute());

            if (instance == null) {
                continue;
            }

            EntityAttributeModifier existing =
                    instance.getModifier(modifierId);

            if (existing != null) {
                if (!existing.getName().equals(
                        wanted.modifier().getName())) {
                    state.untrackAttribute(modifierId);
                    continue;
                }

                if (Double.compare(
                        existing.getValue(),
                        wanted.modifier().getValue()
                ) == 0
                        && existing.getOperation()
                        == wanted.modifier().getOperation()) {

                    state.trackAttribute(
                            modifierId,
                            wanted.attribute()
                    );

                    continue;
                }

                instance.removeModifier(modifierId);
            }

            instance.addTemporaryModifier(wanted.modifier());

            state.trackAttribute(
                    modifierId,
                    wanted.attribute()
            );
        }
    }

    public static void clear(
            ServerPlayerEntity player,
            PunishmentState state
    ) {
        for (Map.Entry<UUID, EntityAttribute> entry
                : state.getAppliedAttributes().entrySet()) {

            removeModifier(
                    player,
                    entry.getValue(),
                    entry.getKey()
            );
        }

        state.clearTrackedAttributes();
    }

    private static void removeModifier(
            ServerPlayerEntity player,
            EntityAttribute attribute,
            UUID modifierId
    ) {
        EntityAttributeInstance instance =
                player.getAttributeInstance(attribute);

        if (instance == null) {
            return;
        }

        EntityAttributeModifier existing =
                instance.getModifier(modifierId);

        if (existing != null
                && existing.getName().startsWith("frigidus:")) {
            instance.removeModifier(modifierId);
        }
    }

    private static UUID createModifierId(
            String stageId,
            String ruleId,
            Identifier attributeId
    ) {
        String key = "frigidus:punishment:"
                + stageId.length() + ":" + stageId
                + ":" + ruleId.length() + ":" + ruleId
                + ":" + attributeId;

        return UUID.nameUUIDFromBytes(
                key.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static EntityAttributeModifier.Operation convertOperation(
            PunishmentConfig.AttributeOperation operation
    ) {
        return switch (operation) {
            case ADDITION ->
                    EntityAttributeModifier.Operation.ADDITION;

            case MULTIPLY_BASE ->
                    EntityAttributeModifier.Operation.MULTIPLY_BASE;

            case MULTIPLY_TOTAL ->
                    EntityAttributeModifier.Operation.MULTIPLY_TOTAL;
        };
    }

    private record DesiredModifier(
            EntityAttribute attribute,
            EntityAttributeModifier modifier
    ) {
    }
}
