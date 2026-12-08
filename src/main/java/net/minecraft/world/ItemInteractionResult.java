package net.minecraft.world;

public class ItemInteractionResult {
    public static final InteractionResult PASS_TO_DEFAULT_BLOCK_INTERACTION = InteractionResult.TRY_WITH_EMPTY_HAND;
    public static final InteractionResult SUCCESS = InteractionResult.SUCCESS;
    public static final InteractionResult CONSUME = InteractionResult.CONSUME;
    public static final InteractionResult FAIL = InteractionResult.FAIL;

    public static InteractionResult sidedSuccess(boolean isClient) {
        return InteractionResult.SUCCESS;
    }
}
