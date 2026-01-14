package re.imc.hytale.tpa.utils;

import com.hypixel.hytale.builtin.teleport.components.TeleportHistory;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.NameMatching;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.Collection;
import java.util.UUID;

public class PlayerUtil {


    private static final Message MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_IN_WORLD = Message.translation("server.commands.errors.playerNotInWorld");
    private static final Message MESSAGE_COMMANDS_ERRORS_TARGET_NOT_IN_WORLD = Message.translation("server.commands.errors.targetNotInWorld");
    private static final Message MESSAGE_COMMANDS_TELEPORT_TELEPORTED_OTHER_TO_PLAYER = Message.translation("server.commands.teleport.teleportedOtherToPlayer");

    public static PlayerRef getPlayer(UUID uuid) {
        if (uuid == null) {
            return null;
        }

        for (World world : Universe.get().getWorlds().values()) {
            for (PlayerRef ref : world.getPlayerRefs()) {
                if (!ref.getUuid().equals(uuid)) continue;
                return ref;
            }
        }

        return null;
    }

    public static void teleport(CommandContext context, PlayerRef playerToTpRef, PlayerRef targetPlayerRef) {
        Ref<EntityStore> sourceRef = playerToTpRef.getReference();
        if (sourceRef == null || !sourceRef.isValid()) {
            context.sendMessage(MESSAGE_COMMANDS_ERRORS_PLAYER_NOT_IN_WORLD);
            return;
        }
        Ref<EntityStore> targetRef = targetPlayerRef.getReference();
        if (targetRef == null || !targetRef.isValid()) {
            context.sendMessage(MESSAGE_COMMANDS_ERRORS_TARGET_NOT_IN_WORLD);
            return;
        }
        Store<EntityStore> sourceStore = sourceRef.getStore();
        World sourceWorld = sourceStore.getExternalData().getWorld();
        Store<EntityStore> targetStore = targetRef.getStore();
        World targetWorld = targetStore.getExternalData().getWorld();
        sourceWorld.execute(
                () -> {
                    TransformComponent transformComponent = sourceStore.getComponent(sourceRef, TransformComponent.getComponentType());

                    assert transformComponent != null;

                    HeadRotation headRotationComponent = sourceStore.getComponent(sourceRef, HeadRotation.getComponentType());

                    assert headRotationComponent != null;

                    Vector3d pos = transformComponent.getPosition().clone();
                    Vector3f rotation = headRotationComponent.getRotation().clone();
                    targetWorld.execute(
                            () -> {
                                TransformComponent targetTransformComponent = targetStore.getComponent(targetRef, TransformComponent.getComponentType());

                                assert targetTransformComponent != null;

                                HeadRotation targetHeadRotationComponent = targetStore.getComponent(targetRef, HeadRotation.getComponentType());

                                assert targetHeadRotationComponent != null;

                                Vector3d targetPosition = targetTransformComponent.getPosition().clone();
                                Vector3f targetRotation = targetTransformComponent.getRotation().clone();
                                Vector3f targetHeadRotation = targetHeadRotationComponent.getRotation().clone();
                                sourceWorld.execute(
                                        () -> {
                                            Teleport teleport = new Teleport(targetWorld, targetPosition, targetRotation)
                                                    .withHeadRotation(targetHeadRotation)
                                                    .withResetRoll();
                                            sourceStore.addComponent(sourceRef, Teleport.getComponentType(), teleport);
                                            PlayerRef sourcePlayerRefComponent = sourceStore.getComponent(sourceRef, PlayerRef.getComponentType());

                                            assert sourcePlayerRefComponent != null;

                                            PlayerRef targetPlayerRefComponent = targetStore.getComponent(targetRef, PlayerRef.getComponentType());

                                            assert targetPlayerRefComponent != null;

                                            context.sendMessage(
                                                    MESSAGE_COMMANDS_TELEPORT_TELEPORTED_OTHER_TO_PLAYER.param("targetName", sourcePlayerRefComponent.getUsername())
                                                            .param("toName", targetPlayerRefComponent.getUsername())
                                            );
                                            sourceStore.ensureAndGetComponent(sourceRef, TeleportHistory.getComponentType())
                                                    .append(
                                                            sourceWorld,
                                                            pos,
                                                            rotation,
                                                            "Teleport to " + targetPlayerRefComponent.getUsername() + " by " + context.sender().getDisplayName()
                                                    );
                                        }
                                );
                            }
                    );
                }
        );


    }


}
