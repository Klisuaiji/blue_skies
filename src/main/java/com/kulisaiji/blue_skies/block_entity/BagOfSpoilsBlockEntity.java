package com.kulisaiji.blue_skies.block_entity;

import com.kulisaiji.blue_skies.client.gui.menu.BagOfSpoilsMenu;
import com.kulisaiji.blue_skies.registries.SkiesBlockEntityTypes;
import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import com.kulisaiji.blue_skies.registries.SkiesSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Container behind the bag of spoils block; it opens like a chest and unpacks its loot table on
 * first use.
 */
public class BagOfSpoilsBlockEntity extends RandomizableContainerBlockEntity {
  private NonNullList<ItemStack> bagContents = NonNullList.withSize(5, ItemStack.EMPTY);
  private int numPlayersUsing;

  public BagOfSpoilsBlockEntity(BlockPos pos, BlockState state) {
    super(SkiesBlockEntityTypes.BAG_OF_SPOILS, pos, state);
  }

  public void loadAdditional(CompoundTag nbt, HolderLookup.Provider p) {
    super.loadAdditional(nbt, p);
    this.loadFromNbt(nbt, p);
  }

  public void saveAdditional(CompoundTag compound, HolderLookup.Provider p) {
    this.saveToNbt(compound, p);
  }

  public void loadFromNbt(CompoundTag compound) {
    this.loadFromNbt(compound, this.registryAccess());
  }

  private void loadFromNbt(CompoundTag compound, HolderLookup.Provider p) {
    this.bagContents = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
    if (!this.tryLoadLootTable(compound) && compound.contains("Items", 9)) {
      ContainerHelper.loadAllItems(compound, this.bagContents, p);
    }
  }

  /**
   * Adds the {@code id} a {@code minecraft:block_entity_data} component needs. The component is
   * decoded as typed block entity data, so a bare {@code Items} list is not a valid payload and
   * makes the whole item stack unserialisable.
   */
  public static boolean ensureBlockEntityId(CompoundTag compound) {
    if (compound.contains("id")) {
      return false;
    }

    compound.putString(
        "id",
        BuiltInRegistries.BLOCK_ENTITY_TYPE
            .getKey(SkiesBlockEntityTypes.BAG_OF_SPOILS)
            .toString());
    return true;
  }

  public CompoundTag saveToNbt(CompoundTag compound) {
    return this.saveToNbt(compound, this.registryAccess());
  }

  private CompoundTag saveToNbt(CompoundTag compound, HolderLookup.Provider p) {
    if (!this.trySaveLootTable(compound)) {
      ContainerHelper.saveAllItems(compound, this.bagContents, false, p);
    }

    // A CompoundTag stored in minecraft:block_entity_data is decoded as a typed block entity, so
    // it must carry the id field. Without it the stack cannot be serialised at all and saving the
    // player crashes the server ("Missing id for entity in: {Items:[...]}").
    ensureBlockEntityId(compound);
    return compound;
  }

  private HolderLookup.Provider registryAccess() {
    return this.level != null ? this.level.registryAccess() : RegistryAccess.EMPTY;
  }

  public int getContainerSize() {
    return this.bagContents.size();
  }

  protected NonNullList<ItemStack> getItems() {
    return this.bagContents;
  }

  protected void setItems(NonNullList<ItemStack> itemsIn) {
    this.bagContents = itemsIn;
  }

  protected Component getDefaultName() {
    return Component.translatable(SkiesBlocks.bag_of_spoils.getDescriptionId());
  }

  protected AbstractContainerMenu createMenu(int id, Inventory player) {
    return new BagOfSpoilsMenu(id, player, this);
  }

  public void startOpen(Player player) {
    if (!player.isSpectator()) {
      // RandomizableContainerBlockEntity never unpacks its loot table on its own; without this
      // the bag opens completely empty even though it carries a loot table.
      this.unpackLootTable(player);
      if (this.numPlayersUsing < 0) {
        this.numPlayersUsing = 0;
      }

      this.numPlayersUsing++;
      this.scheduleTick();
      this.level.playSound(
          (Player) null,
          this.worldPosition.getX() + 0.5,
          this.worldPosition.getY() + 0.5,
          this.worldPosition.getZ() + 0.5,
          SkiesSounds.ITEM_BAG_OPEN,
          SoundSource.BLOCKS,
          0.5F,
          this.level.random.nextFloat() * 0.1F + 1.0F);
    }
  }

  private void scheduleTick() {
    this.level.scheduleTick(this.getBlockPos(), this.getBlockState().getBlock(), 5);
  }

  public void bagTick() {
    this.numPlayersUsing = ChestBlockEntity.getOpenCount(this.level, this.worldPosition);
    if (this.numPlayersUsing > 0) {
      this.scheduleTick();
    } else {
      BlockState blockstate = this.getBlockState();
      if (!blockstate.is(SkiesBlocks.bag_of_spoils)) {
        this.setRemoved();
        return;
      }
    }
  }

  public void stopOpen(Player player) {
    if (!player.isSpectator()) {
      this.numPlayersUsing--;
    }
  }
}
