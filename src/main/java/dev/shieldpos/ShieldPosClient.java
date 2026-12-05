package dev.shieldpos;

import com.mojang.brigadier.arguments.FloatArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class ShieldPosClient implements ClientModInitializer {
    private static boolean openNextTick = false;

    @Override
    public void onInitializeClient() {
        ShieldConfig.load();

        // opening a screen straight from a command gets eaten by the chat screen closing,
        // so open it on the next client tick
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (openNextTick) { openNextTick = false; mc.setScreen(new ShieldPosScreen()); }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("shieldpos")
                .executes(c -> { openNextTick = true; return 1; })
                .then(ClientCommandManager.literal("reset").executes(c -> {
                    ShieldConfig.INSTANCE.reset(); ShieldConfig.save();
                    c.getSource().sendFeedback(Component.literal("Shield position reset")); return 1; }))
                .then(ClientCommandManager.literal("set")
                    .then(axis("x")).then(axis("y")).then(axis("z"))
                    .then(axis("rotx")).then(axis("roty")).then(axis("rotz")).then(axis("scale")))));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource> axis(String name) {
        return ClientCommandManager.literal(name).then(ClientCommandManager.argument("value", FloatArgumentType.floatArg())
            .executes(c -> {
                float v = FloatArgumentType.getFloat(c, "value");
                ShieldConfig s = ShieldConfig.INSTANCE;
                switch (name) {
                    case "x" -> s.x = v; case "y" -> s.y = v; case "z" -> s.z = v;
                    case "rotx" -> s.rotX = v; case "roty" -> s.rotY = v; case "rotz" -> s.rotZ = v;
                    case "scale" -> s.scale = v;
                }
                ShieldConfig.save();
                c.getSource().sendFeedback(Component.literal("shield " + name + " = " + v));
                return 1;
            }));
    }
}
