package net.blay09.mods.replikaentropie.menu;

import net.blay09.mods.replikaentropie.core.nonogram.NonogramClueProvider;
import net.blay09.mods.replikaentropie.core.nonogram.NonogramState;
import net.blay09.mods.replikaentropie.core.research.ResearchManagers;
import net.blay09.mods.replikaentropie.core.research.ResearchState;
import net.blay09.mods.replikaentropie.registry.Research;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Inventory;

public class NonogramResearchMenu extends NonogramMenu {

    private final Holder.Reference<Research> research;

    public NonogramResearchMenu(int containerId, Inventory inventory, NonogramClueProvider clues, NonogramState nonogramState, Holder.Reference<Research> research) {
        super(containerId, inventory, clues, nonogramState);
        this.research = research;
    }

    @Override
    public void mark(int column, int row, int mark) {
        super.mark(column, row, mark);
        ResearchManagers.updateNonogram(playerInventory.player, research.key().identifier(), nonogramState);
    }

    @Override
    public void markCompleted() {
        super.markCompleted();
        ResearchManagers.updateResearch(playerInventory.player, research, ResearchState.UNLOCKED);
    }
}
