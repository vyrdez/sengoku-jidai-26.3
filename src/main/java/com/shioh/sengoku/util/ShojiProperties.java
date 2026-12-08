package com.shioh.sengoku.util;

import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class ShojiProperties {
   public static final BooleanProperty HANDLE = BooleanProperty.create("handle");
   public static final IntegerProperty DAMAGED = IntegerProperty.create("damaged", 1, 3);
   public static final BooleanProperty AGED = BooleanProperty.create("aged");
}
