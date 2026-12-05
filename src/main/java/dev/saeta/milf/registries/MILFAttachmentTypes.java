package dev.saeta.milf.registries;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.items.recall_concoction.RecallConcoctionAttachmentType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class MILFAttachmentTypes {

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MILostFavor.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<RecallConcoctionAttachmentType>> RECALL_CONCOCTION = ATTACHMENT_TYPES
            .register(RecallConcoctionAttachmentType.NAME, () -> RecallConcoctionAttachmentType.ATTACHMENT_TYPE);


    public static void register(IEventBus eventBus) {

        ATTACHMENT_TYPES.register(eventBus);
    }
}
