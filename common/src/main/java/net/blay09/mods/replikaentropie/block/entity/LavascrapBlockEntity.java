package net.blay09.mods.replikaentropie.block.entity;

import net.blay09.mods.balm.platform.fluid.BalmFluidTankProvider;
import net.blay09.mods.balm.platform.fluid.DefaultFluidTank;
import net.blay09.mods.balm.platform.fluid.FluidTank;
import net.blay09.mods.balm.platform.fluid.FluidVolume;
import net.blay09.mods.balm.world.BalmMenuProvider;
import net.blay09.mods.balm.world.DefaultContainer;
import net.blay09.mods.balm.world.SubContainer;
import net.blay09.mods.replikaentropie.menu.LavascrapMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class LavascrapBlockEntity extends AbstractScrapGeneratorBlockEntity implements BalmFluidTankProvider {

    public static final int CONTAINER_SIZE = 3;

    private final Container waterInputContainer = new SubContainer(backingContainer, 1, 2);
    private final Container lavaInputContainer = new SubContainer(backingContainer, 2, 3);

    private final DefaultFluidTank waterTank = new DefaultFluidTank(FluidVolume.buckets(3)) {
        @Override
        public boolean canFill(int slot, Fluid fluid) {
            return super.canFill(slot, fluid) && fluid == Fluids.WATER;
        }
    };
    private final DefaultFluidTank lavaTank = new DefaultFluidTank(FluidVolume.buckets(3)) {
        @Override
        public boolean canFill(int slot, Fluid fluid) {
            return super.canFill(slot, fluid) && fluid == Fluids.LAVA;
        }
    };
    private final CompositeFluidTank fluidTanks = new CompositeFluidTank(waterTank, lavaTank);

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case LavascrapMenu.DATA_PROCESSING_TICKS -> processingTicks;
                case LavascrapMenu.DATA_MAX_PROCESSING_TICKS -> PROCESSING_TICKS;
                case LavascrapMenu.DATA_WATER_TANK -> Math.toIntExact(waterTank.getAmountAs(0, FluidVolume.Unit.MILLIBUCKETS).amount());
                case LavascrapMenu.DATA_MAX_WATER_TANK -> Math.toIntExact(waterTank.getCapacityAs(0, FluidVolume.Unit.MILLIBUCKETS).amount());
                case LavascrapMenu.DATA_LAVA_TANK -> Math.toIntExact(lavaTank.getAmountAs(0, FluidVolume.Unit.MILLIBUCKETS).amount());
                case LavascrapMenu.DATA_MAX_LAVA_TANK -> Math.toIntExact(lavaTank.getCapacityAs(0, FluidVolume.Unit.MILLIBUCKETS).amount());
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return LavascrapMenu.DATA_COUNT;
        }
    };

    public LavascrapBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.lavascrap.value(), blockPos, blockState);
    }

    @Override
    protected DefaultContainer createBackingContainer() {
        return new DefaultContainer(CONTAINER_SIZE) {
            @Override
            public void setChanged() {
                LavascrapBlockEntity.this.setChanged();
            }

            @Override
            public boolean canPlaceItem(int index, ItemStack stack) {
                return switch (index) {
                    case 0 -> false;
                    case 1 -> stack.is(Items.WATER_BUCKET);
                    case 2 -> stack.is(Items.LAVA_BUCKET);
                    default -> true;
                };
            }

            @Override
            public boolean canTakeItem(Container target, int index, ItemStack stack) {
                return switch (index) {
                    case 0 -> true;
                    case 1, 2 -> stack.is(Items.BUCKET);
                    default -> false;
                };
            }
        };
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LavascrapBlockEntity blockEntity) {
        blockEntity.processBuckets();
        AbstractScrapGeneratorBlockEntity.serverTick(level, pos, state, blockEntity);
    }

    private void processBuckets() {
        final var waterBucket = waterInputContainer.getItem(0);
        if (waterBucket.is(Items.WATER_BUCKET) && waterTank.getAmountAsVolume(0).plus(FluidVolume.BUCKET).isAtMost(waterTank.getCapacityAsVolume(0))) {
            waterTank.fill(0, Fluids.WATER, FluidVolume.BUCKET, false);
            waterInputContainer.setItem(0, new ItemStack(Items.BUCKET));
            setChanged();
        }

        final var lavaBucket = lavaInputContainer.getItem(0);
        if (lavaBucket.is(Items.LAVA_BUCKET) && lavaTank.getAmountAsVolume(0).plus(FluidVolume.BUCKET).isAtMost(lavaTank.getCapacityAsVolume(0))) {
            lavaTank.fill(0, Fluids.LAVA, FluidVolume.BUCKET, false);
            lavaInputContainer.setItem(0, new ItemStack(Items.BUCKET));
            setChanged();
        }
    }

    @Override
    protected boolean isValidInput(ItemStack itemStack) {
        return itemStack.is(Items.OBSIDIAN);
    }

    @Override
    protected boolean hasInputResources() {
        return waterTank.getAmountAsVolume(0).isAtLeast(FluidVolume.BUCKET) && lavaTank.getAmountAsVolume(0).isAtLeast(FluidVolume.BUCKET);
    }

    @Override
    protected ItemStack consumeResourcesAndCreateInput() {
        waterTank.drain(0, Fluids.WATER, FluidVolume.BUCKET, false);
        lavaTank.drain(0, Fluids.LAVA, FluidVolume.BUCKET, false);
        return new ItemStack(Items.OBSIDIAN);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        input.child("WaterTank").ifPresent(waterTank::deserialize);
        input.child("LavaTank").ifPresent(lavaTank::deserialize);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        waterTank.serialize(output.child("WaterTank"));
        lavaTank.serialize(output.child("LavaTank"));
    }

    public BalmMenuProvider<Unit> getMenuProvider() {
        return new BalmMenuProvider<>() {
            @Override
            public Component getDisplayName() {
                return Component.translatable("container.replikaentropie.lavascrap");
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
                return new LavascrapMenu(containerId, inventory, backingContainer, dataAccess);
            }

            @Override
            public Unit getScreenOpeningData(ServerPlayer player) {
                return Unit.INSTANCE;
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, Unit> getScreenStreamCodec() {
                return Unit.STREAM_CODEC.cast();
            }
        };
    }

    @Override
    public @Nullable FluidTank getFluidTank() {
        return fluidTanks;
    }
}
