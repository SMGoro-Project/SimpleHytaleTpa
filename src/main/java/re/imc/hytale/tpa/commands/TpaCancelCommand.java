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

public class TpaCancelCommand extends AbstractPlayerCommand {

    private final OptionalArg<PlayerRef> senderPlayerArg = this.withOptionalArg(
            "player", "the player to cancel the teleport request to", ArgTypes.PLAYER_REF
    );

    public TpaCancelCommand() {
        super("tpacanel", "Cancel pending teleport requests.");
    }


    @Override
    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef sender, @Nonnull World world) {
        PlayerRef target = this.senderPlayerArg.get(context);
        if (target == null) {
            cancelAllRequests(context, sender);
        } else {
            cancelRequest(context, sender, target);
        }
    }

    private void cancelAllRequests(CommandContext context, PlayerRef sender) {
        boolean result = false;
        for (TpaRequestType type : TpaRequestType.values()) {
            result |= type.getRepository().deleteAllBySenderId(sender.getUuid());
        }

        if (result) {
            context.sendMessage(Message.raw("All your pending teleport requests have been cancelled."));
        } else {
            context.sendMessage(Message.raw("You have no pending teleport requests."));
        }
    }

    private void cancelRequest(CommandContext context, PlayerRef sender, PlayerRef target) {
        boolean result = false;
        for (TpaRequestType type : TpaRequestType.values()) {
            result |= type.getRepository().delete(sender.getUuid(), target.getUuid());
        }

        if (result) {
            context.sendMessage(Message.raw("Your teleport request to %s has been cancelled.".formatted(target.getUsername())));
        } else {
            context.sendMessage(Message.raw("You have no pending teleport request to %s.".formatted(target.getUsername())));
        }
    }
}
