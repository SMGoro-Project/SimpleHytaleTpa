package re.imc.hytale.tpa;

import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import re.imc.hytale.tpa.commands.TpaAcceptCommand;
import re.imc.hytale.tpa.commands.TpaCancelCommand;
import re.imc.hytale.tpa.commands.TpaCommand;
import re.imc.hytale.tpa.commands.TpaDenyCommand;
import re.imc.hytale.tpa.commands.TpaHereCommand;

import javax.annotation.Nonnull;

public final class SimpleHytaleTpa extends JavaPlugin {

    public SimpleHytaleTpa(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {

        CommandManager.get().register(new TpaCommand());
        CommandManager.get().register(new TpaHereCommand());
        CommandManager.get().register(new TpaDenyCommand());
        CommandManager.get().register(new TpaAcceptCommand());
        CommandManager.get().register(new TpaCancelCommand());

    }
}

