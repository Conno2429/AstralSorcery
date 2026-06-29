/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.util.block;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import hellfirepvp.astralsorcery.common.util.data.ByteBufUtils;
import hellfirepvp.astralsorcery.common.util.data.JsonHelper;
import hellfirepvp.astralsorcery.common.util.item.ItemUtils;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nonnull;
import java.util.function.Predicate;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: BlockMatchInformation
 * Created by HellFirePvP
 * Date: 13.10.2019 / 10:07
 */
public class BlockMatchInformation implements Predicate<BlockState> {

    private ItemStack display;

    private BlockState matchState;
    private boolean matchExact;

    private TagKey<Block> matchTag;
    private ResourceLocation matchTagKey;

    public BlockMatchInformation(TagKey<Block> matchTag) {
        // PORT (1.20.1): do NOT resolve the display stack here. Block tags are not yet populated during
        // recipe deserialization, so createDisplayStack() would return EMPTY and the old eager path threw
        // ("unable to create valid itemstack from block tag ..."), failing the whole recipe (e.g.
        // iron_starmetal on forge:ores/iron). The display is resolved lazily in getDisplayStack().
        this.matchTag = matchTag;
        this.matchTagKey = matchTag.location();
        this.display = ItemStack.EMPTY;
    }

    public BlockMatchInformation(TagKey<Block> matchTag, ItemStack display) {
        // No throw on empty display: a tag's display may not be resolvable yet (tags load after recipe
        // parse) and getDisplayStack() resolves it lazily. Throwing here broke recipe load + network sync.
        this.matchTag = matchTag;
        this.matchTagKey = matchTag.location();
        this.display = display;
    }

    public BlockMatchInformation(BlockState matchState, boolean matchExact) {
        this(matchState, ItemUtils.createBlockStack(matchState), matchExact);
    }

    public BlockMatchInformation(BlockState matchState, ItemStack display, boolean matchExact) {
        this.matchState = matchState;
        this.display = display;
        this.matchExact = matchExact;

        if (this.display.isEmpty()) {
            throw new IllegalArgumentException("No display ItemStack passed, and " + ForgeRegistries.BLOCKS.getKey(matchState.getBlock()) + " has no associated ItemBlock!");
        }
    }

    private static ItemStack createDisplayStack(TagKey<Block> blockTag) {
        for (Block block : ForgeRegistries.BLOCKS.tags().getTag(blockTag)) {
            ItemStack blockStack = ItemUtils.createBlockStack(block.defaultBlockState());
            if (!blockStack.isEmpty()) {
                return blockStack;
            }
        }
        return ItemStack.EMPTY;
    }

    public boolean isValid() {
        if (this.matchState != null && this.matchState.getBlock() instanceof AirBlock) {
            return false;
        }
        return true;
    }

    @Nonnull
    public ItemStack getDisplayStack() {
        // Lazily resolve a tag's display stack now that block tags are loaded (see the tag constructor).
        if (this.display.isEmpty() && this.matchTag != null) {
            this.display = createDisplayStack(this.matchTag);
        }
        return this.display.copy();
    }

    @Override
    public boolean test(BlockState state) {
        if (this.matchState != null) {
            return this.matchExact ? BlockUtils.matchStateExact(state, this.matchState) : state.getBlock().equals(this.matchState.getBlock());
        }
        if (this.matchTag != null) {
            return state.is(this.matchTag);
        }
        return false;
    }

    public static BlockMatchInformation read(JsonObject object) {
        if (object.has("block")) {
            BlockState state = BlockStateHelper.deserializeObject(object);
            boolean fullyDefined = !BlockStateHelper.isMissingStateInformation(object);
            ItemStack display = new ItemStack(state.getBlock());
            if (object.has("display")) {
                display = JsonHelper.getItemStack(object, "display");
            }
            return new BlockMatchInformation(state, display, fullyDefined);
        } else if (object.has("tag")) {
            TagKey<Block> blockTag = BlockTags.create(new ResourceLocation(object.get("tag").getAsString()));
            if (object.has("display")) {
                ItemStack display = JsonHelper.getItemStack(object, "display");
                return new BlockMatchInformation(blockTag, display);
            }
            return new BlockMatchInformation(blockTag);
        }
        throw new JsonSyntaxException("Neither block nor tag defined for block transmutation match information!");
    }

    public JsonObject serializeJson() {
        JsonObject out = new JsonObject();
        if (this.matchState != null) {
            BlockStateHelper.serializeObject(out, this.matchState, this.matchExact);
            out.add("display", JsonHelper.serializeItemStack(this.getDisplayStack()));
        } else if (this.matchTag != null) {
            out.add("tag", new JsonPrimitive(this.matchTagKey.toString()));
        }
        return out;
    }

    public static BlockMatchInformation read(FriendlyByteBuf buf) {
        int type = buf.readInt();
        ItemStack display = ByteBufUtils.readItemStack(buf);
        switch (type) {
            case 0:
                BlockState state = ByteBufUtils.readBlockState(buf);
                boolean exactMatch = buf.readBoolean();
                return new BlockMatchInformation(state, display, exactMatch);
            case 1:
                String tagName = ByteBufUtils.readString(buf);
                TagKey<Block> blockTag = BlockTags.create(new ResourceLocation(tagName));
                return new BlockMatchInformation(blockTag, display);
        }
        throw new IllegalArgumentException("Unknown block transmutation match type: " + type);
    }

    public void serialize(FriendlyByteBuf buf) {
        int type = this.matchState != null ? 0 /*state*/ : 1 /*type*/;
        buf.writeInt(type);
        ByteBufUtils.writeItemStack(buf, this.getDisplayStack());

        switch (type) {
            case 0:
                ByteBufUtils.writeBlockState(buf, this.matchState);
                buf.writeBoolean(this.matchExact);
                break;
            case 1:
                ByteBufUtils.writeString(buf, this.matchTagKey.toString());
                break;
        }
    }
}
