package re.imc.hytale.tpa.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

public class TpaHereCommand extends AbstractPlayerCommand {

    private final RequiredArg<PlayerRef> targetPlayerArg = this.withRequiredArg(
            "player", "the player to send the teleport request to", ArgTypes.PLAYER_REF
    );

    public TpaHereCommand() {
        super("tpahere", "Send a teleport request to another player to come to you.");
    }


    @Override
    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        PlayerRef target = this.targetPlayerArg.get(context);
        boolean save = TpaRequestType.TPAHERE.getRepository().save(playerRef.getUuid(), target.getUuid(), 60);
        if (!save) {
            context.sendMessage(Message.raw("You already have a pending teleport request to %s.".formatted(target.getUsername())));
            return;
        }

        context.sendMessage(Message.raw("Teleport request sent to %s.".formatted(target.getUsername())));
        context.sendMessage(Message.raw("Request will expire in 60 seconds."));
        context.sendMessage(Message.raw("Use /tpacancel to cancel your all request."));

        target.sendMessage(Message.raw("%s has requested you to teleport to them.".formatted(playerRef.getUsername())));
        target.sendMessage(Message.raw("Type /tpaccept to accept the request or /tpdeny to deny it."));


    }
}
