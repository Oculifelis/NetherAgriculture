package ru.netherdon.netheragriculture.checks;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod("netheragriculture_rules")
public final class ForgeRuleChecks {
    public ForgeRuleChecks() {
        NeoForge.EVENT_BUS.addListener(this::started);
    }

    private void started(ServerStartedEvent event) {
        RuleChecks.run(event.getServer(), false);
    }
}
