package io.github.mykytovych.furryworld.registry;

import io.github.mykytovych.furryworld.FurryWorld;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.Util;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, FurryWorld.MOD_ID);

    /** The fox that travels with a player. When the player takes another one, the previous fox sees it here and goes home. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<UUID>> COMPANION = TYPES.register("companion",
            () -> AttachmentType.builder(() -> Util.NIL_UUID).serialize(UUIDUtil.CODEC.fieldOf("fox")).copyOnDeath().build());

    private ModAttachments() {
    }
}
