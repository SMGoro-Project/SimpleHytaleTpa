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

import javax.annotation.Nonnull;
import java.util.Optional;
import java.util.UUID;

public class TpaDenyCommand extends AbstractPlayerCommand {

    private final OptionalArg<PlayerRef> senderPlayerArg = this.withOptionalArg(
            "player", "the player whose teleport request you want to deny", ArgTypes.PLAYER_REF
    );

    public TpaDenyCommand() {
        super("tpdeny", "Deny pending teleport request.");
    }


    @Override
    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        PlayerRef sender = this.senderPlayerArg.get(context);
        if (sender != null) {
            denyRequest(context, sender, playerRef);
        } else {
            denyFirstRequest(context, playerRef);
        }
    }

    private void denyRequest(CommandContext context, PlayerRef sender, PlayerRef target) {
        boolean result = false;
        for (TpaRequestType type : TpaRequestType.values()) {
            result |= type.getRepository().delete(sender.getUuid(), target.getUuid());
        }

        if (result) {
            context.sendMessage(Message.raw("Teleport request from %s has been denied.".formatted(sender.getUsername())));
        } else {
            context.sendMessage(Message.raw("You have no pending teleport request from %s.".formatted(sender.getUsername())));
        }
    }

    private void denyFirstRequest(CommandContext context, PlayerRef target) {
        for (TpaRequestType type : TpaRequestType.values()) {
            if (denyFirstRequest(type, target)) {
                context.sendMessage(Message.raw("The first pending teleport request has been denied."));
                return;
            }
        }

        context.sendMessage(Message.raw("You have no pending teleport requests."));
    }

    private boolean denyFirstRequest(TpaRequestType type, PlayerRef target) {
        Optional<UUID> senderOpt = type.getRepository().findFirstSenderByTargetId(target.getUuid());
        if (senderOpt.isEmpty()) {
            return false;
        }

        UUID senderId = senderOpt.get();
        type.getRepository().delete(senderId, target.getUuid());
        return true;
    }

}
