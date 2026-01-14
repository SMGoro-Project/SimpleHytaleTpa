package re.imc.hytale.tpa.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import re.imc.hytale.tpa.utils.PlayerUtil;

import javax.annotation.Nonnull;
import java.util.Optional;
import java.util.UUID;

public class TpaAcceptCommand extends AbstractPlayerCommand {

    private final OptionalArg<PlayerRef> senderPlayerArg = this.withOptionalArg(
            "player", "the player whose teleport request to accept", ArgTypes.PLAYER_REF
    );

    public TpaAcceptCommand() {
        super("tpaccept", "Accept a teleport request from another player.");
    }

    @Override
    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef target, @Nonnull World world) {
        PlayerRef sender = this.senderPlayerArg.get(context);

        if (sender == null) {
            for (TpaRequestType type : TpaRequestType.values()) {
                if (acceptFirstRequest(type, context, target)) return;
            }

            context.sendMessage(Message.raw("You have no pending teleport requests."));
            return;
        }

        for (TpaRequestType type : TpaRequestType.values()) {
            Optional<?> result = type.getRepository().find(sender.getUuid(), target.getUuid());
            if (result.isPresent()) {
                doTeleport(type, context, sender, target);
                return;
            }
        }

        context.sendMessage(Message.raw("You have no pending teleport request from %s.".formatted(sender.getUsername())));
    }

    private boolean acceptFirstRequest(TpaRequestType type, CommandContext context, PlayerRef target) {
        Optional<UUID> senderOpt = type.getRepository().findFirstSenderByTargetId(target.getUuid());
        if (senderOpt.isEmpty()) {
            return false;
        }

        UUID senderId = senderOpt.get();
        type.getRepository().delete(senderId, target.getUuid());
        PlayerRef sender = PlayerUtil.getPlayer(senderId);
        doTeleport(type, context, sender, target);
        return true;
    }

    private void doTeleport(TpaRequestType type, CommandContext context, PlayerRef sender, PlayerRef target) {
        if (sender == null || !sender.isValid()) {
            context.sendMessage(Message.raw("The player who sent the teleport request is no longer online."));
            return;
        }

        type.getRepository().delete(sender.getUuid(), target.getUuid());
        context.sendMessage(Message.raw("Teleport request from %s has been accepted.".formatted(sender.getUsername())));
        sender.sendMessage(Message.raw("%s has accepted your teleport request.".formatted(target.getUsername())));
        switch (type) {
            case TPA -> PlayerUtil.teleport(context, sender, target);
            case TPAHERE -> PlayerUtil.teleport(context, target, sender);
            default -> context.sendMessage(Message.raw("Unknown teleport request type."));
        }
    }


}
